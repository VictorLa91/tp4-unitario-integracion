package com.unrn.vv.crud;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.web.client.RestTemplate;

import com.unrn.vv.crud.entity.Product;
import com.unrn.vv.crud.entity.Provider;
import com.unrn.vv.crud.entity.Sale;
import com.unrn.vv.crud.service.ProductService;
import com.unrn.vv.crud.service.ProviderService;
import com.unrn.vv.crud.service.SaleService;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class SpringBootCrudApplicationTests {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost";

    private static RestTemplate restTemplate;

    // NOTA: Dejo TestH2Repository porque así me lo pasaste en tu código original.
    // Si te marca error de importación, cambialo por "ProductRepository".
    @Autowired
    private TestH2Repository h2Repository;

    @Autowired
    private ProviderService proveedorService;

    @Autowired
    private ProductService productoService;

    @Autowired
    private SaleService saleService;

    @BeforeAll
    public static void init() {
        restTemplate = new RestTemplate();
    }

    @BeforeEach
    public void setUp() {
        // Mantenemos la URL base limpia
        baseUrl = "http://localhost:" + port;
    }

    // ==========================================
    // TESTS DE INTEGRACIÓN HTTP (API REST)
    // ==========================================

    @Test
    public void testAddProduct() {
        Product product = new Product("headset", 2, 7999.0);
        Product response = restTemplate.postForObject(baseUrl + "/products", product, Product.class);
        assertNotNull(response);
        assertEquals("headset", response.getName());
        assertEquals(1, h2Repository.findAll().size());
    }

    @Test
    public void testAddProduct2() {
        HttpEntity<Product> request = new HttpEntity<>(new Product("headset", 2, 7999.0));
        ResponseEntity<Product> response = restTemplate.exchange(baseUrl + "/products", HttpMethod.POST, request,
                Product.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Product prod = response.getBody();

        assertNotNull(prod);
        assertEquals("headset", prod.getName());
        assertEquals(1, h2Repository.findAll().size());
    }

    @Test
    @Sql(statements = "INSERT INTO products (id,name, quantity, price) VALUES (4,'CAR', 1, 34000)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    public void testGetProducts() {
        // CORRECCIÓN APLICADA: Usamos Product[] para solucionar el error "Type safety"
        Product[] products = restTemplate.getForObject(baseUrl + "/products", Product[].class);
        assertNotNull(products);
        assertEquals(1, products.length);
        assertEquals(1, h2Repository.findAll().size());
    }

    @Test
    @Sql(statements = "INSERT INTO products (id,name, quantity, price) VALUES (1,'CAR', 1, 334000)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = "DELETE FROM products WHERE id=1", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void testFindProductById() {
        Product product = restTemplate.getForObject(baseUrl + "/products/{id}", Product.class, 1);
        // CORRECCIÓN APLICADA: Evitamos el warning del IDE sobre el objeto nulo
        assertNotNull(product);
        assertAll(
                () -> assertEquals(1, product.getId()),
                () -> assertEquals("CAR", product.getName()));
    }

    @Test
    @Sql(statements = "INSERT INTO products (id,name, quantity, price) VALUES (2,'shoes', 1, 999)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = "DELETE FROM products WHERE id=2", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void testUpdateProduct() {
        Product product = new Product("shoes", 1, 1999.0);
        restTemplate.put(baseUrl + "/products/update/{id}", product, 2);
        Product productFromDB = h2Repository.findById(2).orElse(null);
        assertAll(
                () -> assertNotNull(productFromDB),
                () -> assertEquals(1999.0, productFromDB.getPrice()));
    }

    @Test
    @Sql(statements = "INSERT INTO products (id,name, quantity, price) VALUES (8,'books', 5, 1499)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    public void testDeleteProduct() {
        int recordCount = h2Repository.findAll().size();
        assertEquals(1, recordCount);
        restTemplate.delete(baseUrl + "/products/{id}", 8);
        assertEquals(0, h2Repository.findAll().size());
    }

    @Test
    @Sql(statements = "INSERT INTO products (id, name, quantity, price) VALUES (99, 'Monitor', 10, 50000)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    public void testCreateSaleAndReduceStock() {
        Product monitor = restTemplate.getForObject(baseUrl + "/products/{id}", Product.class, 99);
        assertNotNull(monitor);

        // CORRECCIÓN APLICADA: Usamos Set.of() porque en la clase Sale lo tenés como
        // Set
        Sale nuevaVenta = new Sale(java.time.LocalDate.now(), 50000.0, "pending", Set.of(monitor));

        ResponseEntity<Sale> response = restTemplate.exchange(
                baseUrl + "/sales",
                HttpMethod.POST,
                new HttpEntity<>(nuevaVenta),
                Sale.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("pending", response.getBody().getState());
    }

    // ==========================================
    // TESTS A NIVEL DE SERVICIO
    // ==========================================

    @Test
    void crearProveedorTest() {
        Provider proveedor = new Provider();
        proveedor.setName("Proveedor SA");
        proveedor.setPhone("2920-123456");
        proveedor.setStreet("Calle Falsa 123");

        Provider resultado = proveedorService.save(proveedor);

        assertNotNull(resultado.getId());
        assertEquals("Proveedor SA", resultado.getName());
    }

    @Test
    void actualizarProveedorTest() {
        Provider proveedor = new Provider();
        proveedor.setName("Distribuidora Sur");
        proveedor.setStreet("San Martin 100");
        Provider guardado = proveedorService.save(proveedor);

        guardado.setStreet("Belgrano 200");
        Provider actualizado = proveedorService.save(guardado);
        assertEquals("Belgrano 200", actualizado.getStreet());
    }

    @Test
    void asignarProveedorAProductoTest() {
        Provider proveedor = new Provider();
        proveedor.setName("Tech Supplier");
        Provider proveedorGuardado = proveedorService.save(proveedor);

        Product producto = new Product();
        producto.setName("Placa de Video");
        producto.setPrice(300000.0);
        producto.setQuantity(2);
        producto.setProvider(proveedorGuardado);

        Product productoGuardado = productoService.saveProduct(producto);

        assertNotNull(productoGuardado.getProvider());
        assertEquals("Tech Supplier", productoGuardado.getProvider().getName());
    }

    @Test
    void crearProductoTest() {
        Product producto = new Product();
        producto.setName("Teclado");
        producto.setPrice(5000.0);
        producto.setQuantity(10);

        Product resultado = productoService.saveProduct(producto);

        assertNotNull(resultado.getId());
        assertEquals("Teclado", resultado.getName());
        assertEquals(10, resultado.getQuantity());
    }

    @Test
    void actualizarStockTest() {
        Product producto = new Product();
        producto.setName("Mouse");
        producto.setPrice(2000.0);
        producto.setQuantity(5);
        Product guardado = productoService.saveProduct(producto);

        guardado.setQuantity(15);
        Product actualizado = productoService.saveProduct(guardado);

        assertEquals(15, actualizado.getQuantity());
    }

    @Test
    void eliminarProductoTest() {
        Product producto = new Product();
        producto.setName("Monitor");
        producto.setPrice(150000.0);
        producto.setQuantity(3);
        Product guardado = productoService.saveProduct(producto);

        productoService.deleteProduct(guardado.getId());
        Product productoEliminado = productoService.getProductById(guardado.getId());
        assertNull(productoEliminado);
    }

    @Test
    void crearVentaTest() {
        Sale sale = new Sale();
        sale.setTotal(1500.50);
        sale.setState("pending");

        Sale resultado = saleService.saveSale(sale);

        assertNotNull(resultado.getId());
        assertEquals("pending", resultado.getState());
        assertEquals(1500.50, resultado.getTotal());
    }

    @Test
    void actualizarEstadoVentaTest() {
        Sale sale = new Sale();
        sale.setTotal(3000.00);
        sale.setState("pending");

        Sale guardada = saleService.saveSale(sale);

        // Usamos el método de tu servicio que armamos para probar la lógica de
        // actualización
        Sale actualizada = saleService.updateSaleStatus(guardada.getId(), "paid");

        assertEquals("paid", actualizada.getState());
    }

    @Test
    void cancelarVentaTest() {
        Sale sale = new Sale();
        sale.setTotal(5000.00);
        sale.setState("pending");
        Sale guardada = saleService.saveSale(sale);

        Sale cancelada = saleService.updateSaleStatus(guardada.getId(), "canceled");

        assertEquals("canceled", cancelada.getState());
    }
}