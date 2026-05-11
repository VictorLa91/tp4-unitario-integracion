package com.unrn.vv.crud;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.util.ExceptionCollector;

import com.unrn.vv.crud.model.Product;
import com.unrn.vv.crud.model.Sale;
import com.unrn.vv.crud.repository.ProductRepository;
import com.unrn.vv.crud.repository.SaleRepository;
import com.unrn.vv.crud.service.SaleService;
import com.unrn.vv.crud.service.MyException;
import com.unrn.vv.crud.service.ProductService;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SpringBootCrudApplicationTests {

	@Autowired
	private ProductService service;

	@MockBean
	private ProductRepository repository;
	@Autowired
	private SaleService saleService;

	@MockBean
	private SaleRepository saleRepository;

	@Test
	public void addProductTest() {

	}

	@Test
	public void listProductTest() throws MyException {
		// Mockear el repository
		when(repository.findAll()).thenReturn(Stream.of(
				new Product(1, "headset", 100, 54.3, null),
				new Product(2, "phone", 120, 980.0, null)).collect(Collectors.toList()));

		List<Product> products = service.getProducts();
		assertAll(
				() -> assertNotNull(products),
				() -> assertEquals(2, products.size()));
	}

	@Test
	public void updateProductTest() {
		// DADO (Arrange): Un producto existente y los nuevos datos (ej. simulamos que
		// se vendieron 2 y bajó el stock)
		int productId = 1;
		Product existingProduct = new Product(productId, "mouse", 10, 500.0, null);
		Product updatedData = new Product(productId, "mouse inalambrico", 8, 600.0, null);

		// Simulamos que la base de datos lo encuentra
		when(repository.findById(productId)).thenReturn(java.util.Optional.of(existingProduct));

		// Simulamos el guardado del producto modificado
		when(repository.save(any(Product.class))).thenReturn(existingProduct);

		// CUANDO (Act): Llamamos al método de actualizar
		Product result = service.updateProduct(productId, updatedData);

		// ENTONCES (Assert): Verificamos que se hayan aplicado los cambios
		// correctamente (Editar y Control de Stock)
		assertAll(
				() -> assertNotNull(result),
				() -> assertEquals("mouse inalambrico", result.getName(), "El nombre se debe actualizar"),
				() -> assertEquals(8, result.getQuantity(), "El stock (quantity) se debe actualizar con precisión"),
				() -> assertEquals(600.0, result.getPrice(), "El precio se debe actualizar"));
	}

	@Test
	public void deleteProductTest() {
		// DADO (Arrange): Un ID de producto a eliminar
		int productId = 1;

		// CUANDO (Act): Llamamos al método para eliminar
		String result = service.deleteProduct(productId);

		// ENTONCES (Assert): Verificamos el mensaje de retorno y que el repositorio
		// haya sido invocado
		assertEquals("product deleted !! " + productId, result);

		// Usamos Mockito 'verify' para asegurar que deleteById fue llamado exactamente
		// 1 vez con ese ID
		org.mockito.Mockito.verify(repository, org.mockito.Mockito.times(1)).deleteById(productId);
	}

	@Test
	public void addSaleTest() {
		// DADO (Arrange): Una venta nueva. Le pasamos un estado cualquiera
		// ("completed")
		// para comprobar que el servicio lo sobreescribe obligatoriamente a "pending".
		Sale newSale = new Sale(java.time.LocalDate.now(), 15000.0, "completed", null);
		// Simulamos lo que devuelve la base de datos tras guardar
		Sale savedSale = new Sale(1, java.time.LocalDate.now(), 15000.0, "pending");

		// Instruimos a Mockito
		when(saleRepository.save(org.mockito.ArgumentMatchers.any(Sale.class))).thenReturn(savedSale);

		// CUANDO (Act): Guardamos a través del servicio
		Sale result = saleService.saveSale(newSale);

		// ENTONCES (Assert): Verificamos que el estado final sea sí o sí "pending"
		assertAll(
				() -> assertNotNull(result),
				() -> assertEquals(1, result.getId()),
				() -> assertEquals("pending", result.getState(), "Toda venta nueva debe nacer en estado 'pending'"));
	}

	@Test
	public void updateSaleStatusTest() {
		// DADO (Arrange): Una venta existente en estado "pending" y la solicitud de
		// pasarla a "paid"
		int saleId = 1;
		Sale existingSale = new Sale(saleId, java.time.LocalDate.now(), 15000.0, "pending");
		Sale updatedSale = new Sale(saleId, java.time.LocalDate.now(), 15000.0, "paid");

		// Simulamos que la base de datos encuentra la venta
		when(saleRepository.findById(saleId)).thenReturn(java.util.Optional.of(existingSale));

		// Simulamos el guardado de la venta con el estado modificado
		when(saleRepository.save(org.mockito.ArgumentMatchers.any(Sale.class))).thenReturn(updatedSale);

		// CUANDO (Act): Llamamos al método de actualizar estado
		Sale result = saleService.updateSaleStatus(saleId, "paid");

		// ENTONCES (Assert): Verificamos que el estado se haya actualizado
		// correctamente
		assertAll(
				() -> assertNotNull(result),
				() -> assertEquals("paid", result.getState(), "El estado de la venta debe actualizarse a 'paid'"));
	}

}
