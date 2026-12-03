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
