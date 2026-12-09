# Ecommerce App — PRT-209

Aplicación web para la gestión de un comercio electrónico, desarrollada como parte de la prueba técnica PRT-209 utilizando Java, Spring Boot, Angular y PostgreSQL.

El proyecto permite administrar productos, inventarios, usuarios, promociones y órdenes de compra. También cuenta con reportes comerciales y un módulo de auditoría para consultar los cambios registrados en el sistema.

La aplicación dispone de dos perfiles de usuario: administrador y cliente, cada uno con acceso a las funcionalidades correspondientes a su rol.

## Tecnologías utilizadas

| Backend | Frontend | Herramientas |
|---|---|---|
| Java 21 | Angular 21 | Git |
| Spring Boot | TypeScript | Postman |
| Spring Security | Bootstrap | Maven |
| Spring Data JPA | Bootstrap Icons | PostgreSQL 16 |
| Hibernate | RxJS y Signals | npm 11 |
| JUnit y Mockito | Vitest | |

## Arquitectura y estructura del proyecto

El proyecto está dividido en dos aplicaciones independientes que se comunican mediante servicios REST.

El backend se encarga de las reglas de negocio, la seguridad, las validaciones y el acceso a la base de datos. El frontend gestiona la presentación de la información y la interacción con el usuario.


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

La estructura del repositorio es la siguiente:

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

En la carpeta `database` se encuentran los archivos necesarios para restaurar la estructura de la base de datos. La carpeta `docs` contiene la colección de Postman utilizada para probar los servicios.

## Instalación y ejecución

### 1. Requisitos previos

Para ejecutar la aplicación en un entorno local se requiere:

- Java JDK 21.
- PostgreSQL 16.
- Node.js 22.
- npm 11.
- Git.
- OpenSSL para generar la clave de firma JWT.

El backend incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

Las instrucciones que se presentan a continuación corresponden a un entorno Linux utilizando Bash.

### 2. Descargar el proyecto

```bash
git clone https://github.com/carlmm12/ecommerceApp.git
cd ecommerceApp
```

La rama `main` contiene la versión estable correspondiente a la entrega de la prueba técnica.

### 3. Configurar la base de datos

Ingresar a PostgreSQL con un usuario que tenga permisos para crear bases de datos y usuarios:

```bash
sudo -u postgres psql
```

Crear el usuario y la base de datos de la aplicación:

```sql
CREATE USER ecommerce_user WITH PASSWORD 'SU_CONTRASENA';

CREATE DATABASE ecommerce OWNER ecommerce_user;
```

Reemplazar `SU_CONTRASENA` por la contraseña que se desea utilizar para la conexión.

Salir de PostgreSQL:

```sql
\q
```

Desde la raíz del proyecto, ejecutar:

```bash
psql -h localhost -U ecommerce_user -d ecommerce -v ON_ERROR_STOP=1 -f database/schema.sql
```

Ingresar la contraseña del usuario cuando sea solicitada.

El archivo `schema.sql` contiene la estructura exportada de la base de datos, incluyendo las vistas e índices. El archivo `vistas.sql` se deja como referencia y no es necesario ejecutarlo nuevamente.

La base de datos se entrega sin los registros utilizados durante las pruebas de desarrollo.

### 4. Ejecutar el backend

Ingresar a la carpeta del backend:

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

Estas variables corresponden a:

| Variable | Descripción |
|---|---|
| DB_PASSWORD | Contraseña del usuario de PostgreSQL. |
| JWT_SECRET | Clave utilizada para firmar y verificar los tokens JWT. |
| ADMIN_EMAIL | Correo del administrador inicial. |
| ADMIN_PASSWORD | Contraseña del administrador inicial. |

Durante la primera ejecución se crea el administrador inicial utilizando las credenciales configuradas. Si el administrador ya existe, se conserva su contraseña registrada.

La contraseña debe cumplir las validaciones de seguridad de la aplicación.

Para iniciar el backend:

```bash
./mvnw spring-boot:run
```

Si el archivo Maven Wrapper no tiene permisos de ejecución:

```bash
chmod +x mvnw
```

La API estará disponible en:

http://localhost:8080/api

Las variables de entorno deben permanecer disponibles en la terminal desde la cual se ejecuta el backend.

### 5. Ejecutar el frontend

Abrir una segunda terminal e ingresar a la carpeta del frontend desde la raíz del proyecto:

```bash
cd frontend
```

Instalar las dependencias:

```bash
npx --yes npm@11 ci
```

Iniciar la aplicación:

```bash
npx ng serve
```

Abrir el navegador e ingresar a:

http://localhost:4200

Para utilizar la aplicación es necesario mantener PostgreSQL, el backend y el frontend en ejecución.

## Uso de la aplicación

### Administrador

El acceso se realiza utilizando el correo y la contraseña definidos durante la configuración inicial del backend.

Desde el menú administrativo se pueden realizar las siguientes operaciones:

- Consultar y gestionar usuarios.
- Crear, actualizar, activar y desactivar productos.
- Administrar las existencias de los productos.
- Configurar promociones, horarios y porcentajes de descuento.
- Consultar, completar y cancelar órdenes de compra.
- Consultar reportes comerciales.
- Revisar los registros de auditoría.

Para comenzar a utilizar el sistema sobre una base de datos nueva, se recomienda crear algunos productos, asignarles existencias y configurar una promoción.

### Cliente

El cliente puede crear una cuenta desde la pantalla de registro e iniciar sesión con sus propias credenciales.

Una vez dentro de la aplicación, puede consultar el catálogo de productos, realizar búsquedas mediante diferentes criterios y agregar los artículos que desea comprar al carrito.

Los productos se presentan mediante tarjetas visuales que muestran su nombre, categoría, descripción y precio.

El carrito permite consultar los productos seleccionados, sus cantidades y el subtotal estimado. También permite eliminar artículos antes de confirmar la compra.

Desde el menú de órdenes, el cliente puede:

- Realizar una compra normal.
- Realizar una compra aleatoria.
- Consultar su historial de compras.
- Visualizar el detalle de cada orden.
- Consultar el descuento aplicado y el total de la compra.
- Cancelar sus órdenes pendientes.

El detalle de las órdenes se presenta mediante una ventana modal, sin necesidad de abandonar la pantalla actual.

## Reglas de negocio

### Promociones y descuentos

El sistema contempla tres modalidades de descuento:

| Modalidad | Porcentaje inicial |
|---|---:|
| Compra normal dentro del horario promocional | 10 % |
| Compra aleatoria dentro del horario promocional | 50 % |
| Descuento adicional por fidelización | 5 % |

El administrador puede modificar los porcentajes, los horarios de aplicación y la cantidad mínima de compras completadas requerida para considerar a un cliente como frecuente.

La compra aleatoria selecciona un producto activo que tenga existencias disponibles.

Los descuentos se calculan exclusivamente en el backend al momento de registrar la orden. El frontend presenta los valores resultantes de dicho cálculo.

Cada orden conserva su subtotal, porcentaje acumulado de descuento, valor descontado y total definitivo.

### Inventario y órdenes

Al registrar una orden se verifica la disponibilidad de los productos y se reservan las cantidades correspondientes.

No se permiten compras que superen las existencias disponibles ni cantidades negativas.

Las órdenes pueden tener los siguientes estados:

| Estado | Descripción |
|---|---|
| PENDIENTE | La orden fue registrada y está pendiente de finalizar. |
| COMPLETADA | La orden fue finalizada por el administrador. |
| CANCELADA | La orden fue cancelada y sus existencias fueron restauradas. |

La finalización de una orden no genera un segundo descuento de inventario, debido a que las cantidades fueron reservadas durante su creación.

### Reportes

El administrador puede consultar los siguientes reportes:

- Productos activos.
- Cinco productos más vendidos.
- Cinco clientes más frecuentes.

Los reportes de ventas y frecuencia de compra consideran las órdenes completadas.

## Seguridad

La autenticación se realiza mediante JWT y el acceso a las funcionalidades se controla según los roles ADMINISTRADOR y CLIENTE.

Spring Security protege los servicios del backend, mientras que Angular utiliza guards e interceptores para gestionar la navegación y el envío del token de autenticación.

Las contraseñas se almacenan mediante BCrypt y las credenciales de conexión se configuran a través de variables de entorno, evitando incluirlas directamente en el código fuente.

También se realizan validaciones de los datos recibidos y controles de acceso a las órdenes según el usuario autenticado.

La configuración CORS permite la comunicación con el frontend local.

## Servicios REST

Los principales endpoints de la aplicación son:

| Método | Endpoint | Descripción |
|---|---|---|
| POST | /api/auth/login | Iniciar sesión |
| POST | /api/auth/registro | Registrar cliente |
| GET | /api/productos | Consultar productos |
| GET | /api/productos/buscar | Buscar productos |
| POST | /api/productos | Crear producto |
| PUT | /api/productos/{id} | Actualizar producto |
| PATCH | /api/productos/{id}/estado | Cambiar estado del producto |
| GET | /api/inventarios | Consultar inventarios |
| PUT | /api/inventarios/{productoId} | Actualizar existencias |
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
| GET | /api/reportes/productos-mas-vendidos | Productos más vendidos |
| GET | /api/reportes/clientes-frecuentes | Clientes más frecuentes |
| GET | /api/auditorias | Consultar auditorías |
| GET | /api/auditorias/{entidad}/{entidadId} | Consultar auditorías por registro |

Las operaciones protegidas requieren un token JWT válido y los permisos correspondientes.

### Pruebas con Postman

Importar la colección ubicada en:

docs/ecommerce.postman_collection.json

Realizar primero el inicio de sesión y utilizar el token obtenido para ejecutar las peticiones protegidas.

## Pruebas automatizadas

Durante el desarrollo se realizaron pruebas unitarias sobre las principales funcionalidades del backend y frontend.

### Backend

Las pruebas se pueden ejecutar desde la carpeta `backend`:

```bash
./mvnw test
```

Resultados de las pruebas unitarias ejecutadas durante el desarrollo:

| Componente | Pruebas exitosas |
|---|---:|
| Servicio de descuentos | 8 |
| Servicio de inventarios | 6 |
| Servicio de órdenes | 7 |
| **Total** | **21** |

### Frontend

Desde la carpeta `frontend`:

```bash
npx ng test --watch=false
```

| Componente | Pruebas exitosas |
|---|---:|
| ProductoService | 4 |
| AutenticacionService | 5 |
| App | 2 |
| **Total** | **11** |

Se ejecutaron satisfactoriamente 32 pruebas automatizadas entre backend y frontend durante el desarrollo. Las 11 pruebas del frontend fueron ejecutadas nuevamente después de incorporar las mejoras visuales.

Estos resultados corresponden a las pruebas ejecutadas y no representan una cobertura completa de la aplicación.

## Compilación y empaquetado

### Backend

Configurar previamente las variables de entorno indicadas en la sección de instalación.

Desde la carpeta `backend`:

```bash
./mvnw clean package
```

Una vez generado el ejecutable, iniciar la aplicación mediante:

```bash
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

### Frontend

Desde la carpeta `frontend`:

```bash
npx ng build --configuration production
```

Los archivos generados estarán disponibles en la carpeta `dist`.

La aplicación está configurada para ejecución local. Para desplegarla en otro ambiente se deben ajustar la conexión a la base de datos, la dirección de la API, la configuración CORS, las variables de entorno y el servidor encargado de publicar el frontend.

## Control de versiones

Durante el desarrollo se utilizó Git con un flujo de trabajo basado en las siguientes ramas:

- `main`: versión estable de entrega.
- `develop`: integración de funcionalidades.
- `feature/*`: desarrollo de funcionalidades y mejoras.

Los mensajes de commit son descriptivos y permiten identificar los cambios realizados durante el desarrollo.

## Autor

Carl Mora Martínez

Desarrollador de Software — Full Stack

Prueba técnica PRT-209 — 2026.