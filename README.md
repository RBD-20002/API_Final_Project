# StockBox API - Backend Principal

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot)
![MongoDB](https://img.shields.io/badge/MongoDB-NoSQL-47A248?logo=mongodb)
![JWT](https://img.shields.io/badge/Security-JWT-black?logo=jsonwebtokens) 

Backend principal y núcleo de la lógica de negocio para **StockBox**, una plataforma multiplataforma de gestión inteligente de almacenes e inventarios. Diseñada como una API RESTful sin estado (*stateless*) construida con **Spring Boot**, conectada a **MongoDB** y asegurada mediante **Spring Security + JWT**.

📱 **Cliente Móvil:** Esta API da soporte directo a la aplicación nativa Android [StockBox App](https://github.com/RBD-20002/APP_Final_Project).

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 17 (LTS)
* **Framework Principal:** Spring Boot 4.1.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-mongodb`, `spring-boot-starter-security`)
* **Seguridad:** Spring Security + JSON Web Tokens (`jjwt` 0.12.6) + `BCryptPasswordEncoder`
* **Base de Datos:** MongoDB (`bd_final_project`) vía Spring Data MongoDB
* **Gestor de Dependencias:** Maven Wrapper (`mvnw`)
* **Reducción de Boilerplate:** Lombok

---

## 📐 Arquitectura del Sistema

El proyecto sigue una arquitectura en capas desacoplada para facilitar la escalabilidad y el mantenimiento:

1. **Capa de Controladores (`.controller`):** Expone los endpoints REST (`CategoryController`, `ProductController`, `UserController`) gestionando peticiones HTTP y respuestas estandarizadas mediante `ResponseEntity`.
2. **Capa de Transferencia de Datos (`.dto`):** Objetos planos (`CategoryCreateDTO`, `CategoryUpdateDTO`, `ProductCreateDTO`, `ProductUpdateDTO`, `UserCreateDTO`, `UserLoginDTO`, `UserResponseDTO`) encargados de recibir y devolver información del cliente móvil sin exponer directamente las entidades de la base de datos.
3. **Capa de Servicios (`.service`):** Concentra la lógica de negocio (`CategoriesService`, `ProductsService`, `UsersService`), validaciones de existencia y propiedad, cifrado de credenciales y emisión de tokens JWT.
4. **Capa de Acceso a Datos (`.repository`):** Interfaces que extienden de `MongoRepository` (`CategoryRepo`, `ProductRepo`, `UserRepo`) para interactuar con la base de datos.
5. **Capa de Seguridad (`.security`):** Componentes de autenticación y control de acceso (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`).
6. **Capa de Entidades (`.entity`):** Modelos de dominio mapeados a colecciones documentales de MongoDB (`categories`, `products`, `users`).

---

## 💡 Decisiones Críticas de Diseño y Funcionalidades Clave

### 1. Catálogo Dinámico (*Schemaless* con MongoDB)
A diferencia de las bases de datos relacionales rígidas, StockBox aprovecha la naturaleza documental de MongoDB mediante un campo `Map<String, Object> dynamicAttributes` en los productos:
* **Adaptabilidad por categoría:** Si un producto pertenece a *"Ropa"*, la app envía campos como `talla` o `color`; si pertenece a *"Comida"*, envía `fechaCaducidad` o `marca`, sin necesidad de alterar esquemas ni migrar tablas.
* **Tipado seguro e integridad:** En los DTOs de producto (`ProductCreateDTO` y `ProductUpdateDTO`) se manejan `proAmount` (`Integer`) y `proPrice` (`Double`) para permitir operaciones aritméticas fiables. Además, `ProductsService` valida que la categoría exista (`findByIdCategory`) y que el `idUser` coincida con el propietario real antes de crear o actualizar un recurso.

### 2. Autenticación Stateless con JWT
* **Cifrado robusto:** En `UsersService`, las contraseñas se cifran con `passwordEncoder.encode(...)` al registrar usuarios y se verifican con `passwordEncoder.matches(...)` al iniciar sesión.
* **Emisión de tokens:** Tanto en el registro como en el login, `JwtService.generationToken(...)` genera un token JWT firmado (con `subject` igual a `userEmail` y claim `idUser`) devuelto dentro de `UserResponseDTO`.
* **Filtro personalizado:** `SecurityConfig` establece una política de sesión `STATELESS`, deshabilita CSRF, deja públicos `POST /users` y `POST /users/login`, protege el resto de endpoints y registra `JwtAuthenticationFilter` antes de `UsernamePasswordAuthenticationFilter` para validar `Authorization: Bearer <token>`.

### 3. Seguridad de Enrutamiento, CORS y Consumo Móvil
* Configuración explícita de CORS en `SecurityConfig` (`cors(Customizer.withDefaults())`) y anotación `@CrossOrigin(origins = "*")` en los controladores para permitir peticiones desde emuladores (`10.0.2.2`) y dispositivos físicos de Android Studio.
* Autenticación mediante peticiones `POST` encapsulando las credenciales en el cuerpo HTTP (`@RequestBody`) en lugar de exponerlas en la URL.

---

## 🚀 Instalación y Ejecución Local

### Requisitos previos
* **Java JDK 17** o superior.
* **MongoDB** ejecutándose en local (`localhost:27017`).

### Pasos para arrancar
1. Clona el repositorio (recuerda actualizar la URL si renombras el repo a `API_Final_Project`):
   ```bash
   git clone [https://github.com/RBD-20002/API_Final_Project.git](https://github.com/RBD-20002/API_Final_Project.git)
   cd API_Final_Project
   ```
2. Configura el archivo `src/main/resources/application.properties`:
   ```properties
   spring.application.name=api-management
   server.port=8080
   spring.mongodb.uri=mongodb://localhost:27017/bd_final_project
   jwt.secret=TU_CLAVE_SECRETA_EN_BASE64
   jwt.expiration=86400000
   ```
3. Ejecuta el servidor usando Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(En Windows: `mvnw.cmd spring-boot:run`)*

---

## 🛣️ Catálogo de Endpoints (Manual de Pruebas en Postman/Insomnia)

Todas las rutas locales escuchan por defecto en el puerto `8080`. Para pruebas desde el emulador de Android Studio, sustituir `localhost` por la IP puente `10.0.2.2`.

Para las rutas protegidas por JWT (`/category` y `/products`), incluye en la cabecera:
`Authorization: Bearer <token>`

### 👤 Módulo de Usuarios (`/users`) — Público

* **Registrar un nuevo usuario**
  * **Método:** `POST`
  * **Ruta:** `http://localhost:8080/users`
  * **Body (JSON):**
    ```json
    {
      "userName": "Ricardo",
      "userEmail": "ricardo@example.com",
      "userPassword": "miPasswordSeguro123"
    }
    ```
  * **Respuesta:** `201 CREATED` con `UserResponseDTO` (incluye `token`), o `409 CONFLICT` si el correo ya está registrado.

* **Inicio de sesión (Login)**
  * **Método:** `POST`
  * **Ruta:** `http://localhost:8080/users/login`
  * **Body (JSON):**
    ```json
    {
      "userEmail": "ricardo@example.com",
      "userPassword": "miPasswordSeguro123"
    }
    ```
  * **Respuesta:** `200 OK` con `UserResponseDTO` (incluye `token`), o `401 UNAUTHORIZED` si falla la autenticación.

### 🗂️ Módulo de Categorías (`/category`) — Requiere JWT

* **Listar categorías por usuario**
  * **Método:** `GET`
  * **Ruta:** `http://localhost:8080/category/user/{idUser}`

* **Obtener una categoría por su ID único**
  * **Método:** `GET`
  * **Ruta:** `http://localhost:8080/category/{id}`

* **Crear una nueva categoría**
  * **Método:** `POST`
  * **Ruta:** `http://localhost:8080/category`
  * **Body (JSON):**
    ```json
    {
      "catName": "Comida",
      "catIconKey": "ic_food",
      "idUser": "ID_DEL_USUARIO"
    }
    ```

* **Actualizar una categoría existente**
  * **Método:** `PUT`
  * **Ruta:** `http://localhost:8080/category`
  * **Body (JSON):**
    ```json
    {
      "idCategory": "ID_DE_LA_CATEGORIA",
      "catName": "Comida",
      "catIconKey": "ic_food",
      "idUser": "ID_DEL_USUARIO"
    }
    ```

### 📦 Módulo de Productos (`/products`) — Requiere JWT

* **Crear un producto (Con atributos flexibles)**
  * **Método:** `POST`
  * **Ruta:** `http://localhost:8080/products`
  * **Body (JSON):**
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

* **Actualizar un producto existente**
  * **Método:** `PUT`
  * **Ruta:** `http://localhost:8080/products`
  * **Body (JSON):**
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

* **Listar productos por usuario**
  * **Método:** `GET`
  * **Ruta:** `http://localhost:8080/products/user/{idUser}`

* **Filtrar productos por categoría y usuario (Consumo de vistas en la App)**
  * **Método:** `GET`
  * **Ruta:** `http://localhost:8080/products/category/{idCategory}/user/{idUser}`

* **Eliminar un producto**
  * **Método:** `DELETE`
  * **Ruta:** `http://localhost:8080/products/{id}`
  * **Respuesta:** `204 NO CONTENT` si se elimina, o `404 NOT FOUND` si no existe.
