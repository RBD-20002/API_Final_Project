# Storage API Management - Backend Principal

Este proyecto constituye el núcleo de la lógica de negocio (Backend) para la plataforma de gestión de almacenes e inventarios. Está diseñado como una API REST utilizando **Spring Boot** y **Java**, conectada a una base de datos no relacional **MongoDB** y protegida con **Spring Security + JWT** para ofrecer autenticación sin estado (*stateless*) y máxima flexibilidad en el almacenamiento de datos de catálogo.

La API sirve de puente directo y seguro para la aplicación móvil nativa desarrollada en **Android Studio**.

---

## 🛠️ Stack Tecnológico Utilizado

- **Lenguaje:** Java
- **Framework Principal:** Spring Boot
- **Seguridad:** Spring Security + JSON Web Tokens (`jjwt` 0.12.6) + `BCryptPasswordEncoder`
- **Base de Datos:** MongoDB (`bd_final_project`)
- **Gestor de Dependencias:** Maven
- **Persistencia:** Spring Data MongoDB
- **Reducción de Boilerplate:** Lombok

---

## 📐 Arquitectura del Sistema

El backend sigue una arquitectura en capas, garantizando el desacoplamiento del código y facilitando el mantenimiento:

1. **Capa de Controladores (`.controller`):** Expone los endpoints REST (`CategoryController`, `ProductController`, `UserController`) y gestiona las peticiones HTTP y códigos de estado mediante `ResponseEntity`.
2. **Capa de Transferencia de Datos (`.dto`):** Objetos planos (`CategoryCreateDTO`, `CategoryUpdateDTO`, `ProductCreateDTO`, `ProductUpdateDTO`, `UserCreateDTO`, `UserLoginDTO`, `UserResponseDTO`) encargados de transportar información entre el cliente y la API sin exponer directamente las entidades de persistencia.
3. **Capa de Servicios (`.service`):** Contiene la lógica de negocio (`CategoriesService`, `ProductsService`, `UsersService`), validaciones de existencia y propiedad, codificación/verificación de contraseñas y generación de tokens JWT.
4. **Capa de Acceso a Datos (`.repository`):** Interfaces que extienden de `MongoRepository` (`CategoryRepo`, `ProductRepo`, `UserRepo`) para las consultas y operaciones sobre MongoDB.
5. **Capa de Seguridad (`.security`):** Componentes de seguridad y autenticación (`SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`).
6. **Capa de Entidades (`.entity`):** Modelos de dominio mapeados a las colecciones de MongoDB (`categories`, `products`, `users`).

---

## 💡 Decisiones Críticas de Diseño y Funcionalidades Clave

Durante el desarrollo se implementaron cambios y mecanismos clave para soportar el catálogo flexible, asegurar las credenciales y facilitar el consumo desde la aplicación móvil:

### 1. El Atributo Estrella: Formularios Variables y Catálogo Dinámico
A diferencia de las bases de datos relacionales donde los campos son fijos, en este proyecto se aprovecha la naturaleza documental de MongoDB para manejar atributos variables y tipos numéricos consistentes:
- En `ProductCreateDTO` y `ProductUpdateDTO`, `proAmount` se maneja como `Integer` y `proPrice` como `Double`.
- Se incorpora el campo `Map<String, Object> dynamicAttributes` tanto en los DTOs como en la entidad `Product`. Esto permite que, según la categoría o el contexto del producto (por ejemplo, "Ropa" con `talla` y `color`, o "Comida" con `fechaCaducidad` y `marca`), el cliente envíe pares clave-valor dinámicos sin alterar la estructura fija de la clase.
- En `ProductsService`, al crear un producto se comprueba que la categoría exista (`findByIdCategory`), y al actualizar un producto se valida que el `idUser` del DTO coincida con el propietario del producto.

### 2. Autenticación JWT, Hashing de Contraseñas y Seguridad Stateless
- En `UsersService`, las contraseñas se cifran con `passwordEncoder.encode(...)` al registrar usuarios y se validan con `passwordEncoder.matches(...)` al iniciar sesión.
- Tanto en el registro como en el login, `JwtService.generationToken(...)` genera un token JWT firmado con `jwt.secret` y tiempo de expiración `jwt.expiration` (incluyendo `subject` con el `userEmail` y el claim `idUser`), devolviéndolo dentro de `UserResponseDTO`.
- `SecurityConfig` configura la sesión como `SessionCreationPolicy.STATELESS`, deshabilita CSRF, permite públicamente `POST /users` y `POST /users/login`, exige autenticación para el resto de rutas y registra `JwtAuthenticationFilter` antes de `UsernamePasswordAuthenticationFilter` para leer y validar el header `Authorization: Bearer <token>`.

### 3. Configuración CORS y Envío de Credenciales por POST
- Para permitir que el emulador o dispositivos de Android Studio consuman la API sin bloqueos de origen cruzado, se habilita CORS en `SecurityConfig` (`cors(Customizer.withDefaults())`) y se anota `@CrossOrigin(origins = "*")` en los controladores.
- El inicio de sesión se expone mediante `POST /users/login` recibiendo `UserLoginDTO` en el cuerpo de la petición (`@RequestBody`) en lugar de enviar credenciales por parámetros en la URL.

---

## ⚙️ Configuración (`application.properties`)

```properties
spring.application.name=api-management
server.port=8080
spring.mongodb.uri=mongodb://localhost:27017/bd_final_project
jwt.secret=TU_CLAVE_SECRETA_EN_BASE64
jwt.expiration=86400000
