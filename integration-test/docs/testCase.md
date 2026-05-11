# Test Cases - API REST Productos

## Información General

**Base URL**

```
http://localhost:9191
```

**Content-Type requerido**

```
application/json
```

---

# 1. Crear Producto

## TC-001 Crear producto válido

**Endpoint**

```
POST /products
```

**Descripción**  
Verificar que se pueda crear un producto con datos válidos.

**Request Body**

```json
{
  "name": "Producto Test",
  "quantity": 10,
  "price": 100.50,
  "provider": {
    "id": 1
  }
}
```

**Pasos**

1. Enviar request POST a `/products`
2. Enviar JSON con datos válidos

**Resultado esperado**

- Status Code: `201 Created`
- Se retorna el producto creado
- El producto contiene `id` generado automáticamente

---

## TC-002 Crear producto con datos faltantes

**Endpoint**

```
POST /products
```

**Descripción**  
Verificar que el sistema rechace un producto con campos obligatorios faltantes.

**Request Body**

```json
{
  "quantity": 5,
  "price": 20
}
```

**Pasos**

1. Enviar request POST a `/products`
2. Enviar JSON sin el campo `name`

**Resultado esperado**

- Status Code: `400 Bad Request`
- Mensaje de error indicando datos inválidos

---

# 2. Obtener Todos los Productos

## TC-003 Obtener lista de productos

**Endpoint**

```
GET /products
```

**Descripción**  
Verificar que el sistema retorne la lista completa de productos.

**Pasos**

1. Enviar request GET a `/products`

**Resultado esperado**

- Status Code: `200 OK`
- Se retorna un array de productos

**Ejemplo esperado**

```json
[
  {
    "id": 1,
    "name": "Producto 1",
    "quantity": 5,
    "price": 50.00
  }
]
```

---

# 3. Obtener Producto por ID

## TC-004 Obtener producto existente

**Endpoint**

```
GET /products/{id}
```

**Descripción**  
Verificar que se pueda obtener un producto existente mediante su ID.

**Pasos**

1. Enviar request GET `/products/1`

**Resultado esperado**

- Status Code: `200 OK`
- Retorna el producto solicitado

---

## TC-005 Obtener producto inexistente

**Endpoint**

```
GET /products/{id}
```

**Descripción**  
Verificar que el sistema responda correctamente cuando el producto no existe.

**Pasos**

1. Enviar request GET `/products/9999`

**Resultado esperado**

- Status Code: `404 Not Found`
- Mensaje indicando que el producto no existe

---

# 4. Actualizar Producto

## TC-006 Actualizar producto existente

**Endpoint**

```
PUT /products/update/{id}
```

**Descripción**  
Verificar que un producto existente se actualice correctamente.

**Request Body**

```json
{
  "name": "Producto Actualizado Test",
  "quantity": 20,
  "price": 200
}
```

**Pasos**

1. Enviar request PUT `/products/update/1`
2. Enviar JSON con datos actualizados

**Resultado esperado**

- Status Code: `200 OK`
- El producto se actualiza correctamente
- La respuesta contiene los nuevos valores

---

## TC-007 Actualizar producto inexistente

**Endpoint**

```
PUT /products/update/{id}
```

**Pasos**

1. Enviar request PUT `/products/update/9999`

**Resultado esperado**

- Status Code: `404 Not Found`
- Mensaje indicando que el producto no existe

---

# 5. Eliminar Producto

## TC-008 Eliminar producto existente

**Endpoint**

```
DELETE /products/{id}
```

**Descripción**  
Verificar que un producto se elimine correctamente del sistema.

**Pasos**

1. Enviar request DELETE `/products/1`

**Resultado esperado**

- Status Code: `200 OK`
- Respuesta esperada:

```
"product removed !! 1"
```

---

## TC-009 Eliminar producto inexistente

**Endpoint**

```
DELETE /products/{id}
```

**Pasos**

1. Enviar request DELETE `/products/9999`

**Resultado esperado**

- Status Code: `404 Not Found`
- Mensaje indicando que el producto no existe

---

# Casos de Prueba Adicionales Recomendados

## TC-010 Crear producto con precio negativo

**Descripción**

Verificar que el sistema no permita crear productos con precios negativos.

**Request Body**

```json
{
  "name": "Producto Error",
  "quantity": 5,
  "price": -10
}
```

**Resultado esperado**

- Status Code: `400 Bad Request`

---

## TC-011 Crear producto con cantidad negativa

**Descripción**

Verificar que el sistema no permita cantidades negativas.

**Request Body**

```json
{
  "name": "Producto Error",
  "quantity": -5,
  "price": 50
}
```

**Resultado esperado**

- Status Code: `400 Bad Request`

---

## TC-012 JSON mal formado

**Descripción**

Verificar que el sistema maneje correctamente un JSON mal formado.

**Request Ejemplo**

```json
{
  "name": "Producto Test",
  "quantity": 5,
  "price": 
}
```

**Resultado esperado**

- Status Code: `400 Bad Request`

---

# Cobertura de Testing

| Endpoint | Método | Casos de prueba |
|--------|--------|----------------|
| /products | POST | TC-001, TC-002 |
| /products | GET | TC-003 |
| /products/{id} | GET | TC-004, TC-005 |
| /products/update/{id} | PUT | TC-006, TC-007 |
| /products/{id} | DELETE | TC-008, TC-009 |

---

# Herramientas sugeridas para ejecutar los tests

- Postman
- curl
- JUnit
- RestAssured
- Insomnia

---

# Notas

- Todos los requests deben incluir el header:

```
Content-Type: application/json
```

- Los IDs de los productos son generados automáticamente por la base de datos.
- Las relaciones con `Provider` y `Sales` son opcionales dependiendo de la operación.