# Top Alfajor

Tienda online de alfajores argentinos con catálogo por marca, carrito, compra con control de stock y un panel de administración protegido con login.

> **Estado:** proyecto demostrativo en evolución. No es un comercio real: no hay pagos ni envíos.

[Portfolio](URL_DE_TU_PORTFOLIO) · [LinkedIn](URL_DE_TU_LINKEDIN) · Demo en línea: próximamente


## Capturas de pantalla

| Inicio · Banner destacado y últimas unidades | Inicio · Marcas y tradición argentina |
|---|---|
| ![Inicio](docs/inicio.jpg) | ![Marcas y tradición argentina](docs/iniciop2.png) |

| Exploración por marca | Catálogo con Buscador |
|---|---|
| ![Marcas](docs/exploracion-marca.png) | ![Catálogo](docs/catalogo-completo.png) |

| Detalle del producto | Carrito de compra |
|---|---|
| ![Detalle](docs/detalle-producto.png) | ![Carrito](docs/carrito.png) |

| Panel: Stock y carga de alfajores | Panel: ventas y estadísticas |
|---|---|
| ![Formulario de carga y listado de stock de alfajores](docs/formulario-carga.png) | ![Panel de ventas y estadísticas](docs/estadisticas-venta.png) |
## Qué demuestra este proyecto

- Diseño de una base de datos relacional (marcas, categorías, alfajores, ventas y detalle de ventas) en PostgreSQL.
- API REST con Spring Boot: validaciones, transacciones y control de stock.
- Autenticación con JWT y endpoints protegidos.
- Detección y corrección de un problema de rendimiento (N+1), con mediciones antes y después.
- Subida de imágenes validada en el servidor y entregada optimizada.
- Manejo de secretos con variables de entorno, sin credenciales en el código.

## Funcionalidades

### Para clientes

- Pantalla de inicio con producto destacado, acceso a cada marca y una sección de últimas unidades, que muestra los productos con menos stock disponible.
- Página individual para cada marca (`/marcas/:nombre`).
- Catálogo completo con buscador por nombre (ignora tildes) y paginación.
- Detalle de cada producto, con las unidades disponibles que descuentan lo que ya está en el carrito.
- Carrito de compras persistente, incluso después de recargar la página.
- Confirmación de compras con validación del stock disponible.

### Para administradores

- Inicio y cierre de sesión con autenticación JWT.
- Panel con dos pestañas:
  - **Alfajores:** listado con buscador por nombre, tipo o ID, y formulario para alta y edición.
  - **Ventas:** listado de ventas y estadísticas.
- Carga de imágenes desde el panel (JPG, PNG o WebP, hasta 5 MB).
- Peso en gramos con decimales y tipo (Simple o Triple) elegido desde un desplegable.
- Alta de marcas y categorías.
- Estadísticas de ventas:
  - Recaudación total.
  - Unidades vendidas.
  - Top 3 de alfajores más vendidos, que se actualiza con cada compra nueva.

## Tecnologías utilizadas

| Área | Tecnología |
|---|---|
| Frontend | React 19, Vite, React Router |
| Backend | Java 25, Spring Boot 4, Spring Data JPA / Hibernate, Maven |
| Base de datos | PostgreSQL (alojada en Neon) |
| Seguridad | Spring Security, JWT (jjwt), BCrypt |
| Imágenes | Cloudinary |

## Decisiones técnicas destacadas

### 1. Validación de precios y transacciones de compra

El backend es responsable de determinar los precios y calcular el importe total de cada compra.

El cliente únicamente envía los identificadores de los productos y las cantidades solicitadas. El servidor consulta los precios almacenados en la base de datos, para no confiar en valores enviados desde el navegador.

La actualización del stock y el registro de la venta se ejecutan dentro de una misma transacción, garantizando que ambas operaciones se completen correctamente o ninguna se aplique.

### 2. Optimización de consultas: problema N+1

Durante el desarrollo se identificó un problema de rendimiento en la consulta del catálogo.

Inicialmente, cada carga del Home realizaba aproximadamente 45 consultas a la base de datos, debido a la recuperación individual de las marcas y categorías asociadas a cada alfajor. Para identificar el problema se habilitó el registro de consultas SQL de Hibernate.

La solución fue usar `@EntityGraph` en el repositorio, que recupera los alfajores junto con sus marcas y categorías en una sola consulta con `LEFT JOIN`.

**Resultados medidos:**

| Indicador | Antes | Después |
|---|---:|---:|
| Consultas SQL por carga del Home | ~45 | 2 |
| Tiempo de respuesta de `/api/alfajores` | No registrado | ~230 ms |

El tiempo posterior se midió con las herramientas de desarrollo del navegador (DevTools), con la base de datos activa.

### 3. Subida de imágenes por el backend

Las imágenes no se suben directamente desde el navegador a Cloudinary: pasan por el backend, que usa la clave secreta de la cuenta (guardada en una variable de entorno, nunca en el navegador).

Antes de subir, el servidor valida el tamaño (máximo 5 MB), el tipo declarado (JPG, PNG o WebP) y el **contenido real del archivo** (sus primeros bytes), porque el tipo declarado por el cliente puede ser falso. Solo los administradores con token válido pueden usar este endpoint.

La URL que se guarda corresponde a una versión achicada (ancho máximo de 600 px y formato automático), para que las imágenes se descarguen livianas.

### 4. La base de datos como fuente de verdad del stock

El descuento real del stock ocurre únicamente en el backend, al confirmar la compra, dentro de la transacción. En el detalle de cada producto, las unidades "disponibles" se calculan restando lo que ya está en el carrito. Es un valor solo visual: no reserva stock, y el backend vuelve a verificarlo al confirmar.

### 5. Gestión segura de credenciales

Las credenciales de conexión a la base de datos, la clave de firma de los tokens JWT y las credenciales de Cloudinary se administran mediante variables de entorno.

La aplicación requiere la variable `JWT_SECRET` para iniciar correctamente, evitando utilizar claves predeterminadas inseguras.

### 6. Configuración centralizada de CORS

Los orígenes permitidos para las solicitudes del frontend se administran mediante la propiedad `app.cors.allowed-origins`, en un único lugar y sin configuraciones dispersas en los controladores.

## Modelo de datos

La aplicación utiliza PostgreSQL como sistema de gestión de bases de datos relacional.

Las principales entidades son:

- **MARCA:** almacena las marcas de alfajores.
- **ALFAJOR:** contiene los datos de cada producto (nombre, precio, stock, peso en gramos con decimales, tipo e imagen).
- **CATEGORIA:** clasifica los productos según su cobertura y su relleno.
- **VENTA:** registra las compras realizadas.
- **DETALLE_VENTA:** almacena los productos, cantidades y precios unitarios de cada venta.
- **ADMINISTRADOR:** almacena las credenciales de acceso al panel administrativo.

Cada alfajor está asociado a una categoría y, opcionalmente, a una marca. Las ventas se relacionan con sus detalles, conservando el precio unitario al momento de la compra.

Las contraseñas de los administradores se almacenan con hashing BCrypt.

## API REST

### Endpoints públicos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/alfajores` | Obtener todos los alfajores |
| GET | `/api/alfajores/{id}` | Obtener un alfajor por ID |
| GET | `/api/marcas` | Obtener marcas |
| GET | `/api/categorias` | Obtener categorías |
| POST | `/api/ventas/confirmar` | Confirmar una compra |
| POST | `/api/auth/login` | Autenticación de administrador |

### Endpoints protegidos

Requieren autenticación mediante token JWT.

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/alfajores` | Registrar un alfajor |
| PUT | `/api/alfajores/{id}` | Actualizar un alfajor |
| DELETE | `/api/alfajores/{id}` | Eliminar un alfajor |
| POST | `/api/marcas` | Registrar una marca |
| POST | `/api/categorias` | Registrar una categoría |
| POST | `/api/imagenes` | Subir una imagen (multipart, campo `archivo`) |
| GET | `/api/ventas` | Consultar ventas |

## Instalación y ejecución

### Requisitos previos

- Java 25.
- Node.js y npm.
- Git.
- Una base de datos PostgreSQL (por ejemplo, Neon).
- Opcional: una cuenta gratuita de Cloudinary, para subir imágenes desde el panel.

### 1. Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
cd NOMBRE_DEL_REPOSITORIO
```

### 2. Configurar el backend

Crear un archivo `.env` en la carpeta `backend`, junto al archivo `pom.xml`. Usar `.env.example` como referencia:

```env
DB_URL=jdbc:postgresql://HOST/BASE?sslmode=require
DB_USER=USUARIO
DB_PASS=CONTRASEÑA
JWT_SECRET=CLAVE_SECRETA
CLOUDINARY_URL=cloudinary://CLAVE_API:SECRETO@NOMBRE_DE_LA_NUBE
```

| Variable | ¿Obligatoria? | Para qué sirve |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASS` | Sí | Conexión a PostgreSQL |
| `JWT_SECRET` | Sí | Firma de los tokens de sesión |
| `CLOUDINARY_URL` | No | Subida de imágenes. Sin ella la tienda funciona, pero el panel no puede subir archivos (se puede pegar la URL de una imagen) |
| `CORS_ORIGINS` | No | Orígenes permitidos (por defecto, `http://localhost:5173`) |

Para generar una clave JWT segura:

```bash
openssl rand -hex 32
```

Los siguientes comandos están pensados para Git Bash. Cargar las variables de entorno y ejecutar el servidor:

```bash
cd backend
set -a && source .env && set +a
./mvnw spring-boot:run
```

El backend estará disponible en `http://localhost:8080`. Las tablas se generan automáticamente durante el inicio de la aplicación.

### 3. Crear el administrador

El sistema no dispone de una pantalla de registro de administradores. La creación inicial se realiza directamente en PostgreSQL, con la extensión `pgcrypto` habilitada:

```sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO administrador (usuario, password)
VALUES (
    'admin',
    crypt('ELEGIR_UNA_CLAVE_SEGURA', gen_salt('bf', 10))
);
```

Reemplazar la contraseña de ejemplo por una clave segura.

### 4. Configurar el frontend

En una nueva terminal:

```bash
cd frontend
npm install
npm run dev
```

El frontend estará disponible en `http://localhost:5173`. El acceso al panel de administración se encuentra en `/Login`.

## Limitaciones conocidas

- No se puede eliminar un alfajor que ya tenga ventas registradas, por una restricción de la base de datos, y el mensaje de error que muestra la aplicación no lo explica con claridad.
- La URL del backend está fija en `http://localhost:8080/api` dentro del frontend.
- El catálogo se pagina en el navegador: el backend devuelve todos los alfajores en cada pedido.
- Si se sube una imagen y después se cancela el formulario, el archivo queda guardado en Cloudinary sin usarse.

## Mejoras futuras

**Despliegue**
- [ ] Configurar la URL del backend con una variable de entorno de Vite.
- [ ] Publicar el frontend y el backend, y agregar el enlace a la demo en línea.

**Datos y reglas de negocio**
- [ ] Desactivar (baja lógica) en vez de eliminar los alfajores con ventas, y responder con un error `409` y un mensaje claro.
- [ ] Editar y eliminar marcas y categorías desde el panel.
- [ ] Guardar los precios como `BigDecimal` en lugar de `Double`.
- [ ] Devolver el stock al anular una venta y llevar un historial de movimientos.

**Rendimiento y escalabilidad**
- [ ] Paginación del lado del servidor.
- [ ] Bloqueo de stock para compras simultáneas.
- [ ] Eliminar de Cloudinary las imágenes que quedan sin usar.

**Seguridad y calidad**
- [ ] Limitar los intentos de inicio de sesión.
- [ ] Manejo centralizado de errores en el backend.
- [ ] Pruebas automatizadas para compra, autenticación y subida de imágenes.

**Funcionalidades**
- [ ] Ranking real de los alfajores más vendidos en el inicio, calculado a partir de las ventas.
- [ ] Registro de administradores y roles.
- [ ] Pasarela de pago de prueba.

## Autoría

Proyecto personal desarrollado de punta a punta por Natalia Ayusa Gramajo: frontend, backend, base de datos y seguridad.