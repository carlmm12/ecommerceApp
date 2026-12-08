# Ecommerce App — PRT-209

Aplicación web Full Stack para la gestión de un comercio electrónico, desarrollada como prueba técnica mediante Java, Spring Boot, Angular, TypeScript y PostgreSQL.

## 1. Descripción

El sistema permite gestionar usuarios, productos, inventarios, órdenes de compra, promociones, reportes comerciales y auditorías, mediante una arquitectura modular con separación de responsabilidades.

Cuenta con autenticación JWT y autorización basada en roles.

## 2. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Java 21 | Lenguaje del backend |
| Spring Boot | Desarrollo de API REST |
| Spring Security | Autenticación y autorización |
| Spring Data JPA | Persistencia de datos |
| Hibernate | Mapeo objeto-relacional |
| PostgreSQL | Base de datos relacional |
| Maven | Gestión de dependencias y compilación |
| Angular 21 | Desarrollo frontend |
| TypeScript | Tipado y lógica frontend |
| Bootstrap | Diseño de interfaces |
| RxJS | Operaciones asíncronas y reactivas |
| JUnit y Mockito | Pruebas unitarias backend |
| Vitest | Pruebas unitarias frontend |
| Postman | Pruebas de endpoints REST |
| Git | Control de versiones |

## 3. Arquitectura

```text
Angular
    |
    | HTTP / JSON / JWT
    |
Spring Boot REST API
    |
Controllers
    |
Services
    |
Repositories
    |
PostgreSQL
```

El backend concentra las reglas de negocio, las validaciones, los cálculos de descuentos y la seguridad.

El frontend administra la presentación de información y la interacción con los usuarios.

## 4. Estructura del proyecto

```text
ecommerceApp/
├── backend/
├── frontend/
├── database/
│   ├── schema.sql
│   └── vistas.sql
├── docs/
│   └── ecommerce.postman_collection.json
├── .gitignore
└── README.md
```

## 5. Funcionalidades

### Administrador

- Gestión de usuarios.
- Creación y actualización de productos.
- Activación y desactivación de productos.
- Administración de inventarios.
- Consulta, finalización y cancelación de órdenes.
- Configuración de promociones.
- Consulta de reportes comerciales.
- Consulta de auditorías.

### Cliente

- Registro e inicio de sesión.
- Consulta de productos activos.
- Búsqueda mediante múltiples criterios.
- Carrito de compras.
- Creación de órdenes normales y aleatorias.
- Consulta de órdenes propias.
- Visualización de descuentos.
- Cancelación de órdenes pendientes propias.

## 6. Reglas de negocio

### Descuentos

El sistema permite configurar:

- Descuento normal del 10% dentro del horario promocional.
- Descuento del 50% para compras aleatorias dentro del horario promocional.
- Descuento adicional del 5% para clientes frecuentes.
- Cantidad mínima de compras completadas para considerar un cliente frecuente.
- Horarios y porcentajes promocionales parametrizables.

Los descuentos se calculan exclusivamente en el backend.

La compra aleatoria selecciona un producto activo con existencias disponibles.

### Inventario

- Las órdenes reservan existencias al momento de su creación.
- No se permiten cantidades negativas.
- La cancelación de una orden pendiente restaura las existencias.
- La finalización de una orden no genera un segundo descuento de inventario.

### Estados de las órdenes

- PENDIENTE
- COMPLETADA
- CANCELADA

## 7. Requisitos de instalación

- Java 21.
- PostgreSQL 16.
- Node.js 22.
- npm 11.
- Git.

## 8. Configuración de la base de datos

Crear un usuario y una base de datos en PostgreSQL:

```sql
CREATE USER ecommerce_user WITH PASSWORD 'SU_CONTRASENA';
CREATE DATABASE ecommerce OWNER ecommerce_user;
```

Restaurar la estructura desde la raíz del proyecto:

```bash
psql -h localhost -U ecommerce_user -d ecommerce -v ON_ERROR_STOP=1 -f database/schema.sql
```

El archivo `schema.sql` contiene la estructura exportada de la base de datos. El archivo `vistas.sql` se incluye adicionalmente como referencia de las vistas e índices definidos para el proyecto.

## 9. Ejecutar el backend

Ingresar a la carpeta:

```bash
cd backend
```

Configurar las variables de entorno:

```bash
read -rsp "Contrasena PostgreSQL: " DB_PASSWORD
echo
export DB_PASSWORD

export JWT_SECRET="$(openssl rand -base64 32)"

export ADMIN_EMAIL="admin@ecommerce.com"

read -rsp "Contrasena administrador: " ADMIN_PASSWORD
echo
export ADMIN_PASSWORD
```

Compilar:

```bash
./mvnw clean package
```

Ejecutar:

```bash
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

También es posible iniciar la aplicación utilizando:

```bash
./mvnw spring-boot:run
```

La API estará disponible en:

http://localhost:8080/api

El administrador inicial se configura mediante variables de entorno. La contraseña debe cumplir las validaciones de seguridad de la aplicación.

## 10. Ejecutar el frontend

Desde la raíz del proyecto:

```bash
cd frontend
```

Instalar las dependencias:

```bash
npx --yes npm@11 ci
```

Iniciar Angular:

```bash
npx ng serve
```

Acceder a:

http://localhost:4200

## 11. Endpoints principales

| Método | Endpoint | Responsabilidad |
|---|---|---|
| POST | /api/auth/login | Autenticación |
| POST | /api/auth/registro | Registro |
| GET | /api/productos | Consultar productos |
| GET | /api/productos/buscar | Buscar productos |
| POST | /api/productos | Crear producto |
| PUT | /api/productos/{id} | Actualizar producto |
| PATCH | /api/productos/{id}/estado | Cambiar estado |
| GET | /api/inventarios | Consultar inventarios |
| PUT | /api/inventarios/{productoId} | Actualizar inventario |
| GET | /api/usuarios | Consultar usuarios |
| PUT | /api/usuarios/{id} | Actualizar usuario |
| POST | /api/ordenes | Crear orden |
| GET | /api/ordenes | Consultar órdenes |
| PATCH | /api/ordenes/{id}/completar | Completar orden |
| PATCH | /api/ordenes/{id}/cancelar | Cancelar orden |
| GET | /api/promociones | Consultar promociones |
| POST | /api/promociones | Crear promoción |
| PUT | /api/promociones/{id} | Actualizar promoción |
| GET | /api/reportes/productos-activos | Productos activos |
| GET | /api/reportes/productos-mas-vendidos | Top 5 productos |
| GET | /api/reportes/clientes-frecuentes | Top 5 clientes |
| GET | /api/auditorias | Consultar auditorías |
| GET | /api/auditorias/{entidad}/{entidadId} | Buscar auditorías |

Las operaciones protegidas requieren un token JWT válido y los permisos correspondientes.

## 12. Seguridad

- Autenticación mediante JWT.
- Autorización basada en roles ADMINISTRADOR y CLIENTE.
- Protección de endpoints mediante Spring Security.
- Guards e interceptor HTTP en Angular.
- Validación de datos de entrada.
- Credenciales configuradas mediante variables de entorno.
- Restricción CORS para el frontend local.
- Control de acceso a órdenes según el usuario autenticado.

## 13. Pruebas automatizadas

### Backend

```bash
cd backend
./mvnw test
```

Pruebas unitarias verificadas:

| Componente | Pruebas |
|---|---:|
| Servicio de descuentos | 8 |
| Servicio de inventarios | 6 |
| Servicio de órdenes | 7 |
| Total | 21 |

### Frontend

```bash
cd frontend
npx ng test --watch=false
```

| Componente | Pruebas |
|---|---:|
| ProductoService | 4 |
| AutenticacionService | 5 |
| App | 2 |
| Total | 11 |

Resultado observado durante el desarrollo: 32 pruebas automatizadas exitosas entre backend y frontend.

### Compilación de producción

```bash
npx ng build --configuration production
```

## 14. Pruebas de API con Postman

Importar la colección ubicada en:

```text
docs/ecommerce.postman_collection.json
```

Ejecutar primero la autenticación y utilizar el JWT obtenido para las operaciones protegidas.

## 15. Control de versiones

Se utiliza un flujo simplificado de trabajo basado en las ramas:

- main: versión estable de entrega.
- develop: integración de funcionalidades.

Los commits utilizan convenciones descriptivas para facilitar la trazabilidad de los cambios.

## 16. Limitaciones y mejoras futuras

- Ampliar la cobertura de pruebas automatizadas y agregar pruebas E2E.
- Realizar pruebas de concurrencia y carga.
- Incorporar migraciones versionadas de base de datos.
- Incorporar Docker y pipelines CI/CD.
- Implementar paginación para grandes volúmenes de información.
- Optimizar el tamaño inicial del frontend.
- Revisar y actualizar las dependencias de desarrollo con vulnerabilidades conocidas.
- Reforzar la gestión de sesiones y configuración de seguridad para producción.

Durante la auditoría npm se detectaron 11 vulnerabilidades en el árbol de desarrollo y ninguna en las dependencias de producción. No se aplicaron actualizaciones forzadas que pudieran introducir incompatibilidades.

La compilación de producción Angular fue exitosa, con una advertencia por superar el presupuesto inicial de tamaño.

La aplicación está configurada para ejecución local y demostración técnica.

## 17. Autor

Carl Mora Martínez

Desarrollador de Software — Full Stack

Prueba técnica PRT-209 — 2026.
