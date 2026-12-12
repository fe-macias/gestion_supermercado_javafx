CREATE TABLE CATEGORIA (
    id_categoria NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_categoria VARCHAR2(200) NOT NULL UNIQUE,
    descripcion VARCHAR2(200) NULL
);

CREATE TABLE PRODUCTO (
    id_producto NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    nombre_descriptivo VARCHAR2(150) NOT NULL , 
    codigo VARCHAR2(30) NOT NULL UNIQUE ,
    stock_actual NUMBER(10) NOT NULL CHECK(stock_actual >= 0) ,
    stock_minimo NUMBER(10) NOT NULL CHECK(stock_minimo >= 0) , 
    precio_venta NUMBER(10) NOT NULL CHECK(precio_venta > 0) ,
    id_categoria NUMBER NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES CATEGORIA(id_categoria)
);

CREATE TABLE ROL(
    id_rol NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    nombre_rol VARCHAR2(50) NOT NULL UNIQUE
);

CREATE TABLE TRABAJADOR(
    id_trabajador NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    rut VARCHAR2(15) NOT NULL UNIQUE ,
    nombre VARCHAR2(100) NOT NULL ,
    correo VARCHAR2(100) NOT NULL UNIQUE , 
    password_hash VARCHAR2(255) NOT NULL ,
    activo NUMBER(1) DEFAULT 1 NOT NULL CHECK (activo IN (0 , 1)),
    id_rol NUMBER NOT NULL ,
    CONSTRAINT fk_id_rol FOREIGN KEY (id_rol) REFERENCES ROL(id_rol)
);

CREATE TABLE PROVEEDOR(
    id_proveedor NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    nombre VARCHAR2(100) NOT NULL UNIQUE , 
    contacto VARCHAR2(120) NOT NULL 
);

CREATE TABLE MOVIMIENTO_INVENTARIO(
    id_movimiento NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    codigo VARCHAR2(20) NOT NULL UNIQUE ,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL ,
    tipo_movimiento VARCHAR2(20) NOT NULL CHECK (tipo_movimiento IN ('ENTRADA' , 'SALIDA')),
    cantidad NUMBER(10) NOT NULL CHECK(cantidad > 0),
    estado VARCHAR2(20) NOT NULL CHECK(estado IN ('REGISTRADO' , 'VALIDADO' , 'APLICADO')),
    id_producto NUMBER NOT NULL , 
    CONSTRAINT fk_id_producto FOREIGN KEY (id_producto) REFERENCES PRODUCTO(id_producto),
    id_trabajador NUMBER NOT NULL ,
    CONSTRAINT fk_id_trabajador FOREIGN KEY (id_trabajador) REFERENCES TRABAJADOR(id_trabajador)
);

CREATE TABLE ENTRADA_INVENTARIO (
    id_movimiento NUMBER,
    id_proveedor NUMBER NULL,
    costo_unitario NUMBER(10) NOT NULL CHECK (costo_unitario > 0),
    CONSTRAINT pk_entrada_inventario PRIMARY KEY (id_movimiento),
    CONSTRAINT fk_entrada_movimiento FOREIGN KEY (id_movimiento) REFERENCES MOVIMIENTO_INVENTARIO(id_movimiento),
    CONSTRAINT fk_entrada_proveedor FOREIGN KEY (id_proveedor) REFERENCES PROVEEDOR(id_proveedor)
);

CREATE TABLE SALIDA_INVENTARIO (
    id_movimiento NUMBER,
    solicitante VARCHAR2(80) NOT NULL,
    motivo VARCHAR2(150) NOT NULL,
    CONSTRAINT pk_salida_inventario PRIMARY KEY (id_movimiento),
    CONSTRAINT fk_salida_movimiento FOREIGN KEY (id_movimiento) REFERENCES MOVIMIENTO_INVENTARIO(id_movimiento)
);

-- Para volver a cargar desde cero, ejecutar antes (en este orden):
--   DELETE FROM ENTRADA_INVENTARIO; DELETE FROM SALIDA_INVENTARIO;
--   DELETE FROM MOVIMIENTO_INVENTARIO; DELETE FROM PRODUCTO;
--   DELETE FROM PROVEEDOR; DELETE FROM TRABAJADOR; DELETE FROM ROL;
--   DELETE FROM CATEGORIA; COMMIT;


INSERT INTO CATEGORIA (nombre_categoria, descripcion) VALUES ('Abarrotes', 'Categoria Abarrotes');
INSERT INTO CATEGORIA (nombre_categoria, descripcion) VALUES ('Lacteos', 'Categoria Lacteos');
INSERT INTO CATEGORIA (nombre_categoria, descripcion) VALUES ('Bebidas', 'Categoria Bebidas');
INSERT INTO CATEGORIA (nombre_categoria, descripcion) VALUES ('Aseo', 'Categoria Aseo');

INSERT INTO ROL (nombre_rol) VALUES ('Administrador');
INSERT INTO ROL (nombre_rol) VALUES ('Bodeguero');


INSERT INTO TRABAJADOR (rut, nombre, correo, password_hash, activo, id_rol) VALUES ('12.345.678-5', 'Fernando Macias', 'fernando.macias@almacen.cl', 'hash_demo', 1, (SELECT id_rol FROM ROL WHERE nombre_rol = 'Administrador'));
INSERT INTO TRABAJADOR (rut, nombre, correo, password_hash, activo, id_rol) VALUES ('15.678.901-2', 'Cristian Mancilla', 'cristian.mancilla@almacen.cl', 'hash_demo', 1, (SELECT id_rol FROM ROL WHERE nombre_rol = 'Bodeguero'));
INSERT INTO TRABAJADOR (rut, nombre, correo, password_hash, activo, id_rol) VALUES ('17.234.567-8', 'Camila Rojas', 'camila.rojas@almacen.cl', 'hash_demo', 1, (SELECT id_rol FROM ROL WHERE nombre_rol = 'Bodeguero'));

INSERT INTO PROVEEDOR (nombre, contacto) VALUES ('Distribuidora Andes', 'ventas@andes.cl');
INSERT INTO PROVEEDOR (nombre, contacto) VALUES ('Lacteos del Sur', 'contacto@lacteossur.cl');
INSERT INTO PROVEEDOR (nombre, contacto) VALUES ('Bebidas Pacifico', 'pedidos@bpacifico.cl');

INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-001', 'Arroz grado 1 1kg', 80, 20, 1500, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Abarrotes'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-002', 'Fideos spaghetti 400g', 80, 20, 1100, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Abarrotes'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-003', 'Leche entera 1L', 40, 30, 1300, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Lacteos'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-004', 'Aceite vegetal 900ml', 25, 10, 3200, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Abarrotes'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-005', 'Azucar granulada 1kg', 10, 15, 1400, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Abarrotes'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-006', 'Jugo de naranja 1L', 35, 20, 1800, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Bebidas'));
INSERT INTO PRODUCTO (codigo, nombre_descriptivo, stock_actual, stock_minimo, precio_venta, id_categoria) VALUES ('P-007', 'Detergente liquido 3L', 18, 8, 6900, (SELECT id_categoria FROM CATEGORIA WHERE nombre_categoria = 'Aseo'));

INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-001', TIMESTAMP '2026-12-01 09:15:00', 'ENTRADA', 100, 'APLICADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-001'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '15.678.901-2'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-002', TIMESTAMP '2026-12-01 10:40:00', 'ENTRADA', 80, 'APLICADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-002'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '15.678.901-2'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-003', TIMESTAMP '2026-12-02 11:05:00', 'SALIDA', 20, 'APLICADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-001'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '17.234.567-8'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-004', TIMESTAMP '2026-12-03 09:50:00', 'ENTRADA', 60, 'VALIDADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-003'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '15.678.901-2'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-005', TIMESTAMP '2026-12-03 15:20:00', 'SALIDA', 30, 'VALIDADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-002'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '17.234.567-8'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-006', TIMESTAMP '2026-12-04 08:35:00', 'ENTRADA', 40, 'REGISTRADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-004'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '12.345.678-5'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-007', TIMESTAMP '2026-12-04 12:10:00', 'SALIDA', 15, 'REGISTRADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-001'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '12.345.678-5'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-008', TIMESTAMP '2026-12-05 10:00:00', 'SALIDA', 50, 'REGISTRADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-005'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '17.234.567-8'));
INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES ('MOV-009', TIMESTAMP '2026-12-05 16:45:00', 'ENTRADA', 50, 'REGISTRADO', (SELECT id_producto FROM PRODUCTO WHERE codigo = 'P-006'), (SELECT id_trabajador FROM TRABAJADOR WHERE rut = '12.345.678-5'));

INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-001'), (SELECT id_proveedor FROM PROVEEDOR WHERE nombre = 'Distribuidora Andes'), 900);
INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-002'), (SELECT id_proveedor FROM PROVEEDOR WHERE nombre = 'Distribuidora Andes'), 650);
INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-004'), (SELECT id_proveedor FROM PROVEEDOR WHERE nombre = 'Lacteos del Sur'), 950);
INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-006'), (SELECT id_proveedor FROM PROVEEDOR WHERE nombre = 'Distribuidora Andes'), 2300);
INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-009'), (SELECT id_proveedor FROM PROVEEDOR WHERE nombre = 'Bebidas Pacifico'), 1100);

INSERT INTO SALIDA_INVENTARIO (id_movimiento, solicitante, motivo) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-003'), 'Sucursal Centro', 'Traspaso interno');
INSERT INTO SALIDA_INVENTARIO (id_movimiento, solicitante, motivo) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-005'), 'Control de calidad', 'Baja');
INSERT INTO SALIDA_INVENTARIO (id_movimiento, solicitante, motivo) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-007'), 'Minimarket Lopez', 'Despacho de pedido semanal');
INSERT INTO SALIDA_INVENTARIO (id_movimiento, solicitante, motivo) VALUES ((SELECT id_movimiento FROM MOVIMIENTO_INVENTARIO WHERE codigo = 'MOV-008'), 'Sucursal Sur', 'Traspaso interno');

COMMIT;
