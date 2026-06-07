# 🏗️ Arquitectura Hexagonal con Spring Boot

Proyecto de línea base que implementa la **Arquitectura Hexagonal (Ports & Adapters)** de Alistair Cockburn.

## 🗂️ Estructura del Proyecto

```
src/main/java/com/example/hexagonal/
│
├── domain/                          ← 🎯 NÚCLEO - Sin dependencias externas
│   ├── model/
│   │   ├── Product.java             ← Entidad de dominio (lógica de negocio)
│   │   └── ProductCategory.java     ← Enum del dominio
│   └── exception/
│       └── ProductNotFoundException.java
│
├── application/                     ← 🔌 PUERTOS (interfaces)
│   ├── port/
│   │   ├── in/                      ← PORT IN (Driving Ports)
│   │   │   ├── ProductUseCase.java       ← "¿Qué puede hacer la app?"
│   │   │   └── ProductQueryUseCase.java  ← Consultas separadas (CQRS ligero)
│   │   └── out/                     ← PORT OUT (Driven Ports)
│   │       ├── ProductRepositoryPort.java  ← "¿Qué necesita la app?"
│   │       └── NotificationPort.java
│   └── service/
│       └── ProductService.java      ← Implementa Port IN, usa Port OUT
│
└── infrastructure/                  ← 🔧 ADAPTADORES (implementaciones)
    ├── adapter/
    │   ├── in/                      ← ADAPTADORES DE ENTRADA
    │   │   └── web/
    │   │       ├── controller/
    │   │       │   ├── ProductController.java     ← REST → Port IN
    │   │       │   └── GlobalExceptionHandler.java
    │   │       └── dto/
    │   │           └── ProductDto.java
    │   └── out/                     ← ADAPTADORES DE SALIDA
    │       └── persistence/
    │           ├── ProductJpaAdapter.java     ← Port OUT → JPA
    │           ├── LogNotificationAdapter.java← Port OUT → Logger
    │           ├── entity/
    │           ├── mapper/
    │           └── repository/
    └── config/
        ├── OpenApiConfig.java
        └── DataInitializer.java
```

## 🔄 Flujo de una petición

```
HTTP Request
    ↓
[ProductController]        ← Adaptador IN
    ↓ llama a
[ProductUseCase]           ← PORT IN (interfaz)
    ↓ implementado por
[ProductService]           ← Servicio de aplicación
    ↓ llama a
[ProductRepositoryPort]    ← PORT OUT (interfaz)
    ↓ implementado por
[ProductJpaAdapter]        ← Adaptador OUT
    ↓ delega a
[SpringProductRepository]  ← Spring Data JPA
    ↓
Base de Datos (H2)
```

## 🚀 Cómo ejecutar

### Requisitos
- Java 17+
- Maven 3.8+

### Ejecutar
```bash
mvn spring-boot:run
```

### URLs disponibles
| URL | Descripción |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI interactivo |
| http://localhost:8080/h2-console | Consola H2 (JDBC URL: `jdbc:h2:mem:hexagonaldb`) |
| http://localhost:8080/api/v1/products | API REST |

### Ejecutar tests
```bash
mvn test
```

## 📡 Endpoints disponibles

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/v1/products` | Crear producto |
| `GET` | `/api/v1/products` | Listar todos |
| `GET` | `/api/v1/products/{id}` | Obtener por ID |
| `GET` | `/api/v1/products/available` | Solo con stock |
| `GET` | `/api/v1/products/category/{cat}` | Por categoría |
| `PATCH` | `/api/v1/products/{id}/price` | Actualizar precio |
| `POST` | `/api/v1/products/{id}/sell` | Vender (reducir stock) |
| `DELETE` | `/api/v1/products/{id}` | Eliminar |

## 💡 Principios aplicados

- **Independencia del dominio**: `Product.java` no importa Spring, JPA ni Lombok
- **Inversión de dependencias**: La app depende de interfaces (ports), no de implementaciones
- **Separación de concerns**: Cada capa tiene una responsabilidad clara
- **Testabilidad**: El servicio se prueba con mocks sin levantar Spring
- **Intercambiabilidad**: Cambiar H2 por PostgreSQL = solo cambiar el adaptador JPA

## 🔧 Cambiar la base de datos a PostgreSQL

1. Reemplazar dependencia H2 por PostgreSQL en `pom.xml`
2. Actualizar `application.properties` con la URL de PG
3. **No tocar** nada en `domain/` ni `application/` ✅
