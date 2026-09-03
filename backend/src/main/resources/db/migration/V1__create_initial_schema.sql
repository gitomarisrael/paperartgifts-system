-- =====================================================================
-- V1__create_initial_schema.sql
-- Primera migración Flyway — crea todas las tablas del sistema
-- =====================================================================
-- Flyway ejecuta este script UNA SOLA VEZ al arrancar la aplicación.
-- Si el script ya fue ejecutado, Flyway lo salta (lo sabe porque guarda
-- un registro con el checksum en la tabla "flyway_schema_history").
-- NUNCA modificar un script ya ejecutado en producción — crear uno nuevo.
-- =====================================================================


-- ---------------------------------------------------------------
-- TABLA: usuarios
-- ---------------------------------------------------------------
-- Almacena los usuarios del sistema con su rol y credenciales.
-- La contraseña NUNCA se guarda en texto plano — solo el hash BCrypt.
-- El campo "activo" permite desactivar un usuario sin borrarlo (soft delete).
-- ---------------------------------------------------------------
CREATE TABLE usuarios (
    -- BIGSERIAL: entero de 64 bits que se autoincrementa. Ideal para IDs.
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    -- UNIQUE garantiza que no puede haber dos usuarios con el mismo email
    email       VARCHAR(150) UNIQUE NOT NULL,
    -- VARCHAR(255) porque BCrypt siempre genera hashes de 60 caracteres
    password_hash VARCHAR(255) NOT NULL,
    -- CHECK restringe los valores permitidos directamente en la BD
    rol         VARCHAR(20)  NOT NULL CHECK (rol IN ('ADMIN', 'VENDEDOR', 'CLIENTE')),
    activo      BOOLEAN      DEFAULT true,
    created_at  TIMESTAMP    DEFAULT NOW()
);


-- ---------------------------------------------------------------
-- TABLA: refresh_tokens
-- ---------------------------------------------------------------
-- Guarda los refresh tokens activos por usuario.
-- Cuando el usuario hace logout, el token se marca como "revocado = true"
-- en lugar de borrarse, para mantener trazabilidad.
-- La FK a usuarios garantiza que no puede existir un token huérfano.
-- ---------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    -- NOT NULL REFERENCES: FK obligatoria — todo token debe tener un dueño
    usuario_id  BIGINT       NOT NULL REFERENCES usuarios(id),
    -- UUID aleatorio generado en Java, único en toda la tabla
    token       VARCHAR(255) UNIQUE NOT NULL,
    expira_en   TIMESTAMP    NOT NULL,
    -- false = activo, true = revocado por logout o expiración
    revocado    BOOLEAN      DEFAULT false,
    created_at  TIMESTAMP    DEFAULT NOW()
);


-- ---------------------------------------------------------------
-- TABLA: categorias
-- ---------------------------------------------------------------
-- Catálogo de categorías de productos: Papelería, Manualidades, Regalos.
-- Tabla simple y pequeña — no necesita soft delete.
-- ---------------------------------------------------------------
CREATE TABLE categorias (
    id          BIGSERIAL PRIMARY KEY,
    -- UNIQUE evita categorías duplicadas (ej: dos "Papelería")
    nombre      VARCHAR(80)  UNIQUE NOT NULL,
    -- TEXT sin límite de longitud, campo opcional
    descripcion TEXT
);


-- ---------------------------------------------------------------
-- TABLA: productos
-- ---------------------------------------------------------------
-- Catálogo completo de productos de la papelería.
-- categoria_id puede ser NULL si el producto aún no tiene categoría asignada.
-- NUMERIC(10,2): número con hasta 10 dígitos totales y 2 decimales (ej: 99999999.99)
-- updated_at se actualiza automáticamente desde Java con @PreUpdate en la entidad.
-- ---------------------------------------------------------------
CREATE TABLE productos (
    id           BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(150)   NOT NULL,
    -- FK opcional (sin NOT NULL) — permite productos sin categoría temporalmente
    categoria_id BIGINT         REFERENCES categorias(id),
    descripcion  TEXT,
    -- CHECK precio >= 0 evita precios negativos a nivel de BD
    precio       NUMERIC(10, 2) NOT NULL CHECK (precio >= 0),
    -- CHECK stock >= 0 evita stock negativo aunque haya un bug en el código
    stock        INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    -- URL de Cloudinary: se guarda solo la URL, la imagen vive en Cloudinary
    imagen_url   TEXT,
    -- false = inactivo (soft delete), el producto no aparece en el catálogo
    activo       BOOLEAN        DEFAULT true,
    created_at   TIMESTAMP      DEFAULT NOW(),
    updated_at   TIMESTAMP      DEFAULT NOW()
);


-- ---------------------------------------------------------------
-- TABLA: clientes
-- ---------------------------------------------------------------
-- Registro de clientes que realizan compras.
-- email y telefono son opcionales porque en ventas presenciales
-- el cliente puede no querer dejar sus datos.
-- ---------------------------------------------------------------
CREATE TABLE clientes (
    id           BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(150) NOT NULL,
    email        VARCHAR(150),
    telefono     VARCHAR(20),
    -- PRESENCIAL: compra en tienda física. ONLINE: compra por catálogo web.
    tipo_cliente VARCHAR(20)  DEFAULT 'PRESENCIAL' CHECK (tipo_cliente IN ('PRESENCIAL', 'ONLINE')),
    created_at   TIMESTAMP    DEFAULT NOW()
);


-- ---------------------------------------------------------------
-- TABLA: ventas
-- ---------------------------------------------------------------
-- Cabecera de cada transacción de venta.
-- usuario_id (NOT NULL): toda venta debe ser registrada por alguien.
-- cliente_id (NULL permitido): venta anónima sin datos del cliente.
-- El total se calcula y guarda en Java para tener el valor fijo histórico.
-- ---------------------------------------------------------------
CREATE TABLE ventas (
    id         BIGSERIAL PRIMARY KEY,
    -- NOT NULL: obligatorio saber qué vendedor procesó la venta
    usuario_id BIGINT         NOT NULL REFERENCES usuarios(id),
    -- NULL permitido: venta sin cliente registrado (compra anónima)
    cliente_id BIGINT         REFERENCES clientes(id),
    fecha      TIMESTAMP      DEFAULT NOW(),
    total      NUMERIC(10, 2) NOT NULL,
    -- Estado inicial siempre es COMPLETADA; ANULADA requiere acción explícita
    estado     VARCHAR(20)    DEFAULT 'COMPLETADA' CHECK (estado IN ('COMPLETADA', 'ANULADA', 'PENDIENTE')),
    notas      TEXT,
    created_at TIMESTAMP      DEFAULT NOW()
);


-- ---------------------------------------------------------------
-- TABLA: detalles_venta
-- ---------------------------------------------------------------
-- Líneas de detalle de cada venta (los productos incluidos).
-- Es la tabla intermedia entre ventas y productos (relación N:M).
-- precio_unitario se guarda aquí para conservar el precio histórico
-- aunque el precio del producto cambie en el futuro.
-- ---------------------------------------------------------------
CREATE TABLE detalles_venta (
    id              BIGSERIAL      PRIMARY KEY,
    -- NOT NULL: un detalle sin venta no tiene sentido
    venta_id        BIGINT         NOT NULL REFERENCES ventas(id),
    producto_id     BIGINT         NOT NULL REFERENCES productos(id),
    -- CHECK cantidad > 0: no se puede vender 0 unidades
    cantidad        INTEGER        NOT NULL CHECK (cantidad > 0),
    -- Precio al momento de la venta — no cambia aunque el producto cambie de precio
    precio_unitario NUMERIC(10, 2) NOT NULL,
    -- subtotal = cantidad * precio_unitario (calculado en Java antes de insertar)
    subtotal        NUMERIC(10, 2) NOT NULL
);


-- ---------------------------------------------------------------
-- TABLA: audit_log
-- ---------------------------------------------------------------
-- Registro inmutable de todas las operaciones de escritura del sistema.
-- Solo tiene INSERT — nunca UPDATE ni DELETE.
-- usuario_id con FK opcional (NULL si la acción fue del sistema, no de un usuario).
-- ip permite rastrear desde dónde se realizó cada acción.
-- ---------------------------------------------------------------
CREATE TABLE audit_log (
    id         BIGSERIAL    PRIMARY KEY,
    -- NULL permitido: algunas acciones las ejecuta el sistema sin usuario (ej: tareas programadas)
    usuario_id BIGINT       REFERENCES usuarios(id),
    -- Verbo de la acción: CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    accion     VARCHAR(50)  NOT NULL,
    -- Nombre de la entidad afectada: Producto, Venta, Usuario, etc.
    entidad    VARCHAR(50)  NOT NULL,
    -- ID del registro afectado en su tabla original
    entidad_id BIGINT,
    -- JSON o texto con los datos antes/después del cambio
    detalle    TEXT,
    -- IPv4 (15 chars) o IPv6 (hasta 45 chars)
    ip         VARCHAR(45),
    created_at TIMESTAMP    DEFAULT NOW()
);


-- =====================================================================
-- ÍNDICES — Optimización de consultas frecuentes
-- =====================================================================
-- Un índice es como el índice de un libro: permite encontrar registros
-- sin leer toda la tabla. Se crean en columnas que se usan frecuentemente
-- en WHERE, JOIN u ORDER BY. El costo es espacio en disco extra.
-- =====================================================================

-- Acelera: buscar productos por categoría (filtro más común en el catálogo)
CREATE INDEX idx_productos_categoria ON productos(categoria_id);

-- Acelera: búsqueda de productos por nombre (barra de búsqueda del frontend)
CREATE INDEX idx_productos_nombre ON productos(nombre);

-- Acelera: filtrar ventas por fecha (reportes diarios, semanales, mensuales)
CREATE INDEX idx_ventas_fecha ON ventas(fecha);

-- Acelera: buscar ventas por vendedor (historial de un usuario específico)
CREATE INDEX idx_ventas_usuario ON ventas(usuario_id);

-- Índice compuesto: consultar logs de un usuario en un rango de fechas
CREATE INDEX idx_audit_usuario_fecha ON audit_log(usuario_id, created_at);

-- Índice compuesto: buscar el historial de cambios de un registro específico
-- Ej: "todos los cambios que se hicieron al Producto con id=42"
CREATE INDEX idx_audit_entidad ON audit_log(entidad, entidad_id, created_at);
