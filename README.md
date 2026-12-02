# Storage API Management - Backend Principal

Este proyecto constituye el núcleo de la lógica de negocio (Backend) para la plataforma de gestión de almacenes e inventarios. Está diseñado como una API REST monolítica de alto rendimiento utilizando **Spring Boot** y **Java**, conectada a una base de datos no relacional **MongoDB** y protegida con **Spring Security + JWT** para ofrecer autenticación sin estado (*stateless*) y máxima flexibilidad en el almacenamiento de datos de catálogo.

La API sirve de puente directo y seguro para la aplicación móvil nativa desarrollada en **Android Studio**.

---

## 🛠️ Stack Tecnológico Utilizado

-   **Lenguaje:** Java 17 (LTS)
-   **Framework Principal:** Spring Boot 4.1.0
-   **Seguridad:** Spring Security + JSON Web Tokens (`jjwt` 0.12.6) + `BCryptPasswordEncoder`
-   **Base de Datos:** MongoDB (`bd_final_project` / Instancia Local / Compass)
-   **Gestor de Dependencias:** Maven (vía `maven-wrapper`)
-   **Persistencia:** Spring Data MongoDB
-   **Reducción de Boilerplate:** Lombok

---

## 📐 Arquitectura del Sistema

El backend sigue un patrón de arquitectura limpia en capas, garantizando el desacoplamiento de código y facilitando el mantenimiento:

1.  **Capa de Controladores (`.controller`):** Expone los endpoints REST (`CategoryController`, `ProductController`, `UserController`) y gestiona las peticiones HTTP de entrada/salida y códigos de estado mediante `ResponseEntity`.
2.  **Capa de Transferencia de Datos (`.dto`):** Objetos planos (DTOs: `CategoryCreateDTO`, `CategoryUpdateDTO`, `ProductCreateDTO`, `ProductUpdateDTO`, `UserCreateDTO`, `UserLoginDTO`, `UserResponseDTO`) encargados de recibir y devolver información del cliente móvil sin exponer directamente las entidades de la base de datos.
3.  **Capa de Servicios (`.service`):** Donde reside la lógica de negocio (`CategoriesService`, `ProductsService`, `UsersService`), validaciones de existencia y propiedad, codificación/verificación de contraseñas y emisión de tokens JWT.
4.  **Capa de Acceso a Datos (`.repository`):** Interfaces que extienden de `MongoRepository` (`CategoryRepo`, `ProductRepo`, `UserRepo`) para interactuar con la base de datos de manera automatizada.
5.  **Capa de Seguridad (`.security`):** Componentes de seguridad y autenticación (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`).
6.  **Capa de Entidades (`.entity`):** Modelos de dominio mapeados a colecciones documentales de MongoDB (`categories`, `products`, `users`).

---

## 💡 Decisiones Críticas de Diseño y Funcionalidades Clave

Durante el desarrollo se implementaron cambios arquitectónicos vitales para corregir errores de tipado, asegurar las credenciales y optimizar la integración con la app móvil:

### 1. El Atributo Estrella: Formularios Variables y Catálogo Dinámico
A diferencia de las bases de datos relacionales (como MySQL) donde los atributos de los productos son fijos, en este proyecto se implementó un sistema de **Atributos Dinámicos** aprovechando la naturaleza esquema-libre (*schemaless*) de MongoDB.
-   Se corrigieron y definieron los tipos de datos en los DTOs de producto (`ProductCreateDTO` y `ProductUpdateDTO`), manejando `proAmount` como `Integer` y `proPrice` como `Double` para permitir operaciones aritméticas fiables.
-   Se integró un campo del tipo `Map<String, Object> dynamicAttributes` tanto en los DTOs como en la entidad `Product`. Esto permite que, si un producto pertenece a la categoría "Ropa", Android pueda enviar atributos como `talla` o `color`. Si pertenece a "Comida", puede enviar `fechaCaducidad` o `marca`. La API procesa el mapa y MongoDB lo persiste dinámicamente sin alterar la estructura del backend.
-   En `ProductsService`, al crear un producto se valida que la categoría exista (`findByIdCategory`), y al actualizarlo se comprueba que el `idUser` del DTO coincida con el propietario del producto.

### 2. Autenticación JWT, Contraseñas Hasheadas y Sincronización de Persistencia
-   En `UsersService`, las contraseñas se cifran con `passwordEncoder.encode(...)` al registrar usuarios y se verifican con `passwordEncoder.matches(...)` al iniciar sesión.
-   Tanto en el registro como en el login, `JwtService.generationToken(...)` genera un token JWT firmado (con `subject` igual a `userEmail` y claim `idUser`) y lo devuelve dentro de `UserResponseDTO`.
-   `SecurityConfig` establece una política de sesión `STATELESS`, deshabilita CSRF, deja públicos `POST /users` y `POST /users/login`, exige autenticación en el resto de endpoints y registra `JwtAuthenticationFilter` antes de `UsernamePasswordAuthenticationFilter` para validar `Authorization: Bearer <token>`.
-   Se mantiene un mapeo simétrico en la capa de persistencia (por ejemplo, `Optional<User> findByUserEmail(String userEmail)` en `UserRepo` alineado con `userEmail` en `User`) para evitar errores de resolución de propiedades en Spring Data.

### 3. Seguridad de Enrutamiento, CORS y Consumo Móvil
-   Para permitir que el emulador o dispositivos físicos de Android Studio consuman la API sin ser bloqueados por políticas de seguridad de origen cruzado, se habilitó CORS en `SecurityConfig` (`cors(Customizer.withDefaults())`) y se anotó `@CrossOrigin(origins = "*")` en los controladores.
-   Asimismo, los métodos de autenticación (`/users/login`) utilizan **`POST`** para encapsular las credenciales de acceso dentro del cuerpo de la petición HTTP (`@RequestBody`) en lugar de enviarlas en la URL.

---

## ⚙️ Configuración (`application.properties`)

```properties
spring.application.name=api-management
server.port=8080
spring.mongodb.uri=mongodb://localhost:27017/bd_final_project
jwt.secret=TU_CLAVE_SECRETA_EN_BASE64
jwt.expiration=86400000
```

---

## 🛣️ Catálogo de Endpoints (Manual de Pruebas en Postman/Insomnia)

Todas las rutas locales escuchan por defecto en el puerto `8080`. Para pruebas desde el emulador de Android Studio, sustituir `localhost` por la IP puente `10.0.2.2`.

Para las rutas protegidas por JWT (`/category` y `/products`), incluye en la cabecera:
`Authorization: Bearer <token>`

### 👤 Módulo de Usuarios (`/users`) — Público

-   **Registrar un nuevo usuario**
    -   **Método:** `POST`
    -   **Ruta:** `http://localhost:8080/users`
    -   **Body (JSON):**
        ```json
        {
          "userName": "Ricardo",
          "userEmail": "ricardo@example.com",
          "userPassword": "miPasswordSeguro123"
        }
        ```
    -   **Respuesta:** `201 CREATED` con `UserResponseDTO` (incluye `token`), o `409 CONFLICT` si el correo ya está registrado.

-   **Inicio de sesión (Login)**
    -   **Método:** `POST`
    -   **Ruta:** `http://localhost:8080/users/login`
    -   **Body (JSON):**
        ```json
        {
          "userEmail": "ricardo@example.com",
          "userPassword": "miPasswordSeguro123"
        }
        ```
    -   **Respuesta:** `200 OK` con `UserResponseDTO` (incluye `token`), o `401 UNAUTHORIZED` si falla la autenticación.

### 🗂️ Módulo de Categorías (`/category`) — Requiere JWT

-   **Listar categorías por usuario**
    -   **Método:** `GET`
    -   **Ruta:** `http://localhost:8080/category/user/{idUser}`

-   **Obtener una categoría por su ID único**
    -   **Método:** `GET`
    -   **Ruta:** `http://localhost:8080/category/{id}`

-   **Crear una nueva categoría**
    -   **Método:** `POST`
    -   **Ruta:** `http://localhost:8080/category`
    -   **Body (JSON):**
        ```json
        {
          "catName": "Comida",
          "catIconKey": "ic_food",
          "idUser": "ID_DEL_USUARIO"
        }
        ```

-   **Actualizar una categoría existente**
    -   **Método:** `PUT`
    -   **Ruta:** `http://localhost:8080/category`
    -   **Body (JSON):**
        ```json
        {
          "idCategory": "ID_DE_LA_CATEGORIA",
          "catName": "Comida",
          "catIconKey": "ic_food",
          "idUser": "ID_DEL_USUARIO"
        }
        ```

### 📦 Módulo de Productos (`/products`) — Requiere JWT

-   **Crear un producto (Con atributos flexibles)**
    -   **Método:** `POST`
    -   **Ruta:** `http://localhost:8080/products`
    -   **Body (JSON):**
        ```json
        {
          "proName": "Arroz Integral 1kg",
          "proAmount": 15,
          "proPrice": 2.45,
          "proMarketName": "Mercadona",
          "proStatus": "AVAILABLE",
          "imageUrl": null,
          "idCategory": "ID_DE_LA_CATEGORIA_DE_MONGO",
          "idUser": "ID_DEL_USUARIO",
          "dynamicAttributes": {
            "fechaCaducidad": "2027-12-31",
            "marca": "Hacendado"
          }
        }
        ```

-   **Actualizar un producto existente**
    -   **Método:** `PUT`
    -   **Ruta:** `http://localhost:8080/products`
    -   **Body (JSON):**
        ```json
        {
          "idProduct": "ID_DEL_PRODUCTO",
          "proName": "Arroz Integral 1kg",
          "proAmount": 20,
          "proPrice": 2.50,
          "proMarketName": "Mercadona",
          "proStatus": "AVAILABLE",
          "imageUrl": null,
          "idCategory": "ID_DE_LA_CATEGORIA_DE_MONGO",
          "idUser": "ID_DEL_USUARIO",
          "dynamicAttributes": {
            "fechaCaducidad": "2027-12-31",
            "marca": "Hacendado"
          }
        }
        ```

-   **Listar productos por usuario**
    -   **Método:** `GET`
    -   **Ruta:** `http://localhost:8080/products/user/{idUser}`

-   **Filtrar productos por categoría y usuario (Consumo de vistas en la App)**
    -   **Método:** `GET`
    -   **Ruta:** `http://localhost:8080/products/category/{idCategory}/user/{idUser}`

-   **Eliminar un producto**
    -   **Método:** `DELETE`
    -   **Ruta:** `http://localhost:8080/products/{id}`
    -   **Respuesta:** `204 NO CONTENT` si se elimina, o `404 NOT FOUND` si no existe.
````[cite: 3, 5, 12, 13, 14, 17, 18, 19, 20, 22]
