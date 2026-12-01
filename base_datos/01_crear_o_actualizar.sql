-- CREAR O ACTUALIZAR: MariaDB 10.11 o posterior.
-- Ejecutar completo en HeidiSQL. Respaldar primero si ya hay datos.
-- No borra tablas ni usuarios ni cambia contraseñas. No carga datos de prueba.
-- Instalación nueva en MariaDB 10.11 o posterior. No borra bases existentes.
CREATE DATABASE IF NOT EXISTS inventario_logistica CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventario_logistica;
SET FOREIGN_KEY_CHECKS=0;
CREATE TABLE IF NOT EXISTS `apartados` (
  `id_apartado` int(11) NOT NULL AUTO_INCREMENT,
  `id_live` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `id_cliente` int(11) NOT NULL,
  `fecha_apartado` datetime NOT NULL,
  `fecha_expiracion` datetime NOT NULL,
  `estado` enum('ACTIVO','CONFIRMADO','LIBERADO','VENCIDO') NOT NULL DEFAULT 'ACTIVO',
  `cantidad` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_apartado`),
  KEY `fk_apartados_live` (`id_live`),
  KEY `fk_apartados_producto` (`id_producto`),
  KEY `fk_apartados_cliente` (`id_cliente`),
  CONSTRAINT `fk_apartados_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
  CONSTRAINT `fk_apartados_live` FOREIGN KEY (`id_live`) REFERENCES `lives` (`id_live`),
  CONSTRAINT `fk_apartados_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `auditoria` (
  `id_auditoria` bigint(20) NOT NULL AUTO_INCREMENT,
  `id_usuario` int(11) NOT NULL,
  `fecha_hora` datetime DEFAULT current_timestamp(),
  `accion` varchar(50) NOT NULL,
  `tabla_afectada` varchar(100) NOT NULL,
  `id_registro` int(11) DEFAULT NULL,
  `descripcion` text DEFAULT NULL,
  `direccion_ip` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id_auditoria`),
  KEY `fk_auditoria_usuario` (`id_usuario`),
  CONSTRAINT `fk_auditoria_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `cajas` (
  `id_caja` int(11) NOT NULL AUTO_INCREMENT,
  `id_proveedor` int(11) NOT NULL,
  `fecha_recepcion` datetime NOT NULL,
  `numero_guia` varchar(50) DEFAULT NULL,
  `cantidad_declarada` int(11) NOT NULL,
  `cantidad_contada` int(11) DEFAULT 0,
  `estado` enum('RECIBIDA','EN_CLASIFICACION','CLASIFICADA') DEFAULT 'RECIBIDA',
  `observaciones` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_caja`),
  KEY `fk_cajas_proveedor` (`id_proveedor`),
  CONSTRAINT `fk_cajas_proveedor` FOREIGN KEY (`id_proveedor`) REFERENCES `proveedores` (`id_proveedor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `carritos` (
  `id_carrito` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) DEFAULT NULL,
  `fecha_creacion` datetime DEFAULT NULL,
  `estado` enum('ACTIVO','CONVERTIDO','ABANDONADO') DEFAULT NULL,
  PRIMARY KEY (`id_carrito`),
  KEY `fk_id_cliente` (`id_cliente`),
  CONSTRAINT `fk_id_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `categorias` (
  `id_categoria` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `stock_minimo` int(11) DEFAULT 0,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `clientes` (
  `id_cliente` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `apellido` varchar(100) DEFAULT NULL,
  `usuario_plataforma` varchar(100) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `fecha_registro` datetime DEFAULT current_timestamp(),
  `clasificacion` varchar(30) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  `ci` int(20) DEFAULT NULL,
  `id_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_cliente`),
  KEY `fk_id_usuario` (`id_usuario`),
  CONSTRAINT `fk_id_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `cupones` (
  `id_cupon` int(11) NOT NULL AUTO_INCREMENT,
  `id_promocion` int(11) NOT NULL,
  `codigo` varchar(50) NOT NULL,
  `limite_global` int(11) DEFAULT NULL,
  `limite_por_cliente` int(11) DEFAULT NULL,
  `usos_actuales` int(11) DEFAULT 0,
  `monto_minimo` decimal(10,2) DEFAULT NULL,
  `fecha_inicio` datetime DEFAULT NULL,
  `fecha_fin` datetime DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_cupon`),
  UNIQUE KEY `codigo` (`codigo`),
  KEY `fk_cupones_promocion` (`id_promocion`),
  CONSTRAINT `fk_cupones_promocion` FOREIGN KEY (`id_promocion`) REFERENCES `promociones` (`id_promocion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_caja` (
  `id_detalle_caja` int(11) NOT NULL AUTO_INCREMENT,
  `id_caja` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad_declarada` int(11) NOT NULL,
  `cantidad_contada` int(11) NOT NULL,
  `tipo_discrepancia` enum('NINGUNA','FALTANTE','DANADO','SOBRANTE') DEFAULT 'NINGUNA',
  `observacion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_detalle_caja`),
  KEY `fk_detalle_caja_caja` (`id_caja`),
  KEY `fk_detalle_caja_producto` (`id_producto`),
  CONSTRAINT `fk_detalle_caja_caja` FOREIGN KEY (`id_caja`) REFERENCES `cajas` (`id_caja`),
  CONSTRAINT `fk_detalle_caja_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_carrito` (
  `id_detalle_carrito` int(11) NOT NULL AUTO_INCREMENT,
  `id_carrito` int(11) DEFAULT NULL,
  `id_producto` int(11) DEFAULT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id_detalle_carrito`),
  UNIQUE KEY `uk_carrito_producto` (`id_carrito`,`id_producto`),
  KEY `fk_id_carrito` (`id_carrito`),
  KEY `fk_id_producto` (`id_producto`),
  CONSTRAINT `fk_id_carrito` FOREIGN KEY (`id_carrito`) REFERENCES `carritos` (`id_carrito`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_id_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_pedidos` (
  `id_detalle_pedido` int(11) NOT NULL AUTO_INCREMENT,
  `id_pedido` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `descuento` decimal(10,2) DEFAULT 0.00,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id_detalle_pedido`),
  KEY `fk_detalle_pedidos_pedido` (`id_pedido`),
  KEY `fk_detalle_pedidos_producto` (`id_producto`),
  CONSTRAINT `fk_detalle_pedidos_pedido` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
  CONSTRAINT `fk_detalle_pedidos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_ventas` (
  `id_detalle_venta` int(11) NOT NULL AUTO_INCREMENT,
  `id_venta` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `descuento` decimal(10,2) DEFAULT 0.00,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id_detalle_venta`),
  KEY `fk_detalle_ventas_venta` (`id_venta`),
  KEY `fk_detalle_ventas_producto` (`id_producto`),
  CONSTRAINT `fk_detalle_ventas_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `fk_detalle_ventas_venta` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `direcciones_cliente` (
  `id_direccion` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) NOT NULL,
  `direccion` varchar(255) NOT NULL,
  `referencia` varchar(255) DEFAULT NULL,
  `ciudad` varchar(100) DEFAULT NULL,
  `es_principal` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`id_direccion`),
  KEY `fk_direcciones_cliente` (`id_cliente`),
  CONSTRAINT `fk_direcciones_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `historial_estado_pedido` (
  `id_historial` int(11) NOT NULL AUTO_INCREMENT,
  `id_pedido` int(11) NOT NULL,
  `estado_anterior` varchar(30) DEFAULT NULL,
  `estado_nuevo` varchar(30) NOT NULL,
  `fecha_hora` datetime DEFAULT current_timestamp(),
  `id_usuario` int(11) NOT NULL,
  PRIMARY KEY (`id_historial`),
  KEY `fk_historial_pedido` (`id_pedido`),
  KEY `fk_historial_usuario` (`id_usuario`),
  CONSTRAINT `fk_historial_pedido` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
  CONSTRAINT `fk_historial_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `horarios_entrega` (
  `id_horario` int(11) NOT NULL AUTO_INCREMENT,
  `id_punto` int(11) NOT NULL,
  `dia` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `capacidad` int(11) NOT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_horario`),
  KEY `fk_horarios_punto` (`id_punto`),
  CONSTRAINT `fk_horarios_punto` FOREIGN KEY (`id_punto`) REFERENCES `puntos_entrega` (`id_punto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `live_productos` (
  `id_live_producto` int(11) NOT NULL AUTO_INCREMENT,
  `id_live` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `precio_live` decimal(10,2) DEFAULT NULL,
  `cantidad` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_live_producto`),
  UNIQUE KEY `uk_live_producto` (`id_live`,`id_producto`),
  KEY `fk_live_productos_live` (`id_live`),
  KEY `fk_live_productos_producto` (`id_producto`),
  CONSTRAINT `fk_live_productos_live` FOREIGN KEY (`id_live`) REFERENCES `lives` (`id_live`),
  CONSTRAINT `fk_live_productos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `lives` (
  `id_live` int(11) NOT NULL AUTO_INCREMENT,
  `fecha` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `id_anfitrion` int(11) NOT NULL,
  `estado` enum('PROGRAMADO','EN_CURSO','CERRADO','CANCELADO') NOT NULL DEFAULT 'PROGRAMADO',
  PRIMARY KEY (`id_live`),
  KEY `fk_lives_anfitrion` (`id_anfitrion`),
  CONSTRAINT `fk_lives_anfitrion` FOREIGN KEY (`id_anfitrion`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `modalidades_entrega` (
  `id_modalidad_entrega` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_modalidad_entrega`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `movimientos_stock` (
  `id_movimiento` int(11) NOT NULL AUTO_INCREMENT,
  `id_producto` int(11) NOT NULL,
  `tipo_movimiento` enum('ENTRADA','SALIDA','MERMA') NOT NULL,
  `cantidad` int(11) NOT NULL,
  `fecha_hora` datetime DEFAULT current_timestamp(),
  `motivo` varchar(255) DEFAULT NULL,
  `id_usuario` int(11) DEFAULT NULL,
  `id_caja` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_movimiento`),
  KEY `fk_movimientos_producto` (`id_producto`),
  KEY `fk_movimientos_usuario` (`id_usuario`),
  KEY `fk_movimientos_caja` (`id_caja`),
  CONSTRAINT `fk_movimientos_caja` FOREIGN KEY (`id_caja`) REFERENCES `cajas` (`id_caja`),
  CONSTRAINT `fk_movimientos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `fk_movimientos_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pagos` (
  `id_pago` int(11) NOT NULL AUTO_INCREMENT,
  `id_pedido` int(11) NOT NULL,
  `numero_transaccion` varchar(100) DEFAULT NULL,
  `metodo` varchar(50) DEFAULT NULL,
  `monto` decimal(10,2) DEFAULT NULL,
  `fecha` datetime DEFAULT NULL,
  PRIMARY KEY (`id_pago`),
  KEY `fk_pagos_pedido` (`id_pedido`),
  CONSTRAINT `fk_pagos_pedido` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `parametros_sistema` (
  `id_parametro` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `valor` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `tipo_dato` varchar(30) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_parametro`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pedidos` (
  `id_pedido` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `estado` enum('PENDIENTE','CONFIRMADO','PREPARACION','ENVIADO','ENTREGADO','LISTO_PARA_RECOGER','CANCELADO') NOT NULL DEFAULT 'PENDIENTE',
  `subtotal` decimal(10,2) NOT NULL DEFAULT 0.00,
  `costo_envio` decimal(10,2) NOT NULL DEFAULT 0.00,
  `descuento` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `id_modalidad_entrega` int(11) NOT NULL,
  `id_horario` int(11) DEFAULT NULL,
  `nombre_retira` varchar(50) DEFAULT NULL,
  `ci_retira` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_pedido`),
  KEY `fk_pedidos_cliente` (`id_cliente`),
  KEY `fk_pedidos_modalidad` (`id_modalidad_entrega`),
  KEY `fk_id_horario` (`id_horario`),
  CONSTRAINT `fk_id_horario` FOREIGN KEY (`id_horario`) REFERENCES `horarios_entrega` (`id_horario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_pedidos_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
  CONSTRAINT `fk_pedidos_modalidad` FOREIGN KEY (`id_modalidad_entrega`) REFERENCES `modalidades_entrega` (`id_modalidad_entrega`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `permisos` (
  `id_permiso` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_permiso`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `producto_fotos` (
  `id_foto` int(11) NOT NULL AUTO_INCREMENT,
  `id_producto` int(11) NOT NULL,
  `ruta_foto` varchar(255) DEFAULT NULL,
  `fecha_registro` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id_foto`),
  KEY `fk_producto_fotos_producto` (`id_producto`),
  CONSTRAINT `fk_producto_fotos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `productos` (
  `id_producto` int(11) NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `id_categoria` int(11) NOT NULL,
  `material` varchar(100) DEFAULT NULL,
  `peso` decimal(10,2) DEFAULT NULL,
  `calidad` varchar(50) DEFAULT NULL,
  `precio_costo` decimal(10,2) DEFAULT NULL,
  `precio_venta` decimal(10,2) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  `ruta_foto` varchar(256) DEFAULT NULL,
  `imagen` longblob DEFAULT NULL,
  PRIMARY KEY (`id_producto`),
  UNIQUE KEY `codigo` (`codigo`),
  KEY `fk_productos_categoria` (`id_categoria`),
  CONSTRAINT `fk_productos_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `promocion_categorias` (
  `id_promocion_categoria` int(11) NOT NULL AUTO_INCREMENT,
  `id_promocion` int(11) NOT NULL,
  `id_categoria` int(11) NOT NULL,
  PRIMARY KEY (`id_promocion_categoria`),
  UNIQUE KEY `uk_promocion_categoria` (`id_promocion`,`id_categoria`),
  KEY `fk_promocion_categorias_categoria` (`id_categoria`),
  CONSTRAINT `fk_promocion_categorias_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`),
  CONSTRAINT `fk_promocion_categorias_promocion` FOREIGN KEY (`id_promocion`) REFERENCES `promociones` (`id_promocion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `promocion_productos` (
  `id_promocion_producto` int(11) NOT NULL AUTO_INCREMENT,
  `id_promocion` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad_requerida` int(11) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_promocion_producto`),
  UNIQUE KEY `uk_promocion_producto` (`id_promocion`,`id_producto`),
  KEY `fk_promocion_productos_producto` (`id_producto`),
  CONSTRAINT `fk_promocion_productos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `fk_promocion_productos_promocion` FOREIGN KEY (`id_promocion`) REFERENCES `promociones` (`id_promocion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `promociones` (
  `id_promocion` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `tipo` enum('PORCENTAJE','DESCUENTO_FIJO','COMBO','DOS_POR_UNO') NOT NULL,
  `valor` decimal(10,2) DEFAULT NULL,
  `monto_minimo` decimal(10,2) DEFAULT NULL,
  `fecha_inicio` datetime NOT NULL,
  `fecha_fin` datetime NOT NULL,
  `id_live` int(11) DEFAULT NULL,
  `prioridad` int(11) DEFAULT 0,
  `activo` tinyint(1) DEFAULT 1,
  `modo_aplicacion` enum('AUTOMATICA','CUPON') NOT NULL DEFAULT 'AUTOMATICA',
  `alcance` enum('PRODUCTO','CATEGORIA','COMPRA') NOT NULL DEFAULT 'PRODUCTO',
  `precio_combo` decimal(10,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id_promocion`),
  KEY `fk_promociones_live` (`id_live`),
  CONSTRAINT `fk_promociones_live` FOREIGN KEY (`id_live`) REFERENCES `lives` (`id_live`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `proveedores` (
  `id_proveedor` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `nit` varchar(20) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `direccion` varchar(200) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_proveedor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `puntos_entrega` (
  `id_punto` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `direccion` varchar(255) NOT NULL,
  `activo` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id_punto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reclamos` (
  `id_reclamo` int(11) NOT NULL AUTO_INCREMENT,
  `id_pedido` int(11) NOT NULL,
  `id_producto` int(11) DEFAULT NULL,
  `descripcion` text DEFAULT NULL,
  `fecha` datetime DEFAULT current_timestamp(),
  `estado` enum('REGISTRADO','EN_REVISION','RESUELTO','CERRADO') NOT NULL DEFAULT 'REGISTRADO',
  `id_responsable` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_reclamo`),
  KEY `fk_reclamos_pedido` (`id_pedido`),
  KEY `fk_reclamos_producto` (`id_producto`),
  KEY `fk_reclamos_responsable` (`id_responsable`),
  CONSTRAINT `fk_reclamos_pedido` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
  CONSTRAINT `fk_reclamos_producto` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `fk_reclamos_responsable` FOREIGN KEY (`id_responsable`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reglas_promocion` (
  `id_regla` int(11) NOT NULL AUTO_INCREMENT,
  `id_promocion` int(11) NOT NULL,
  `tipo_regla` enum('PRIORIDAD','EXCLUSION') NOT NULL,
  `id_promocion_relacionada` int(11) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_regla`),
  KEY `fk_reglas_promocion` (`id_promocion`),
  KEY `fk_reglas_promocion_relacionada` (`id_promocion_relacionada`),
  CONSTRAINT `fk_reglas_promocion` FOREIGN KEY (`id_promocion`) REFERENCES `promociones` (`id_promocion`),
  CONSTRAINT `fk_reglas_promocion_relacionada` FOREIGN KEY (`id_promocion_relacionada`) REFERENCES `promociones` (`id_promocion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rol_permisos` (
  `id_rol` int(11) NOT NULL,
  `id_permiso` int(11) NOT NULL,
  PRIMARY KEY (`id_rol`,`id_permiso`),
  KEY `fk_rol_permisos_permiso` (`id_permiso`),
  CONSTRAINT `fk_rol_permisos_permiso` FOREIGN KEY (`id_permiso`) REFERENCES `permisos` (`id_permiso`),
  CONSTRAINT `fk_rol_permisos_rol` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `roles` (
  `id_rol` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `uso_cupones` (
  `id_uso` int(11) NOT NULL AUTO_INCREMENT,
  `id_cupon` int(11) NOT NULL,
  `id_cliente` int(11) NOT NULL,
  `id_venta` int(11) NOT NULL,
  `fecha_hora` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id_uso`),
  KEY `fk_uso_cupones_cupon` (`id_cupon`),
  KEY `fk_uso_cupones_cliente` (`id_cliente`),
  KEY `fk_uso_cupones_venta` (`id_venta`),
  CONSTRAINT `fk_uso_cupones_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
  CONSTRAINT `fk_uso_cupones_cupon` FOREIGN KEY (`id_cupon`) REFERENCES `cupones` (`id_cupon`),
  CONSTRAINT `fk_uso_cupones_venta` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `usuario_roles` (
  `id_usuario` int(11) NOT NULL,
  `id_rol` int(11) NOT NULL,
  PRIMARY KEY (`id_usuario`,`id_rol`),
  KEY `fk_usuario_roles_rol` (`id_rol`),
  CONSTRAINT `fk_usuario_roles_rol` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`),
  CONSTRAINT `fk_usuario_roles_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `usuarios` (
  `id_usuario` int(11) NOT NULL AUTO_INCREMENT,
  `nombre_usuario` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `apellido` varchar(100) DEFAULT NULL,
  `activo` tinyint(1) DEFAULT 1,
  `fecha_creacion` datetime DEFAULT current_timestamp(),
  `ultimo_acceso` datetime DEFAULT NULL,
  `correo` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `nombre_usuario` (`nombre_usuario`),
  UNIQUE KEY `correo` (`correo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ventas` (
  `id_venta` int(11) NOT NULL AUTO_INCREMENT,
  `id_cliente` int(11) NOT NULL,
  `fecha_hora` datetime NOT NULL DEFAULT current_timestamp(),
  `canal` enum('LIVE','TIENDA') NOT NULL,
  `id_live` int(11) DEFAULT NULL,
  `id_pedido` int(11) DEFAULT NULL,
  `total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `estado` varchar(30) NOT NULL,
  PRIMARY KEY (`id_venta`),
  KEY `fk_ventas_cliente` (`id_cliente`),
  KEY `fk_ventas_live` (`id_live`),
  CONSTRAINT `fk_ventas_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
  CONSTRAINT `fk_ventas_live` FOREIGN KEY (`id_live`) REFERENCES `lives` (`id_live`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Compatibilidad con las versiones anteriores de la base del grupo.
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS correo VARCHAR(150) DEFAULT NULL;
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS ci INT DEFAULT NULL;
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS id_usuario INT DEFAULT NULL;
ALTER TABLE apartados ADD COLUMN IF NOT EXISTS cantidad INT DEFAULT NULL;
ALTER TABLE live_productos ADD COLUMN IF NOT EXISTS cantidad INT DEFAULT NULL;
ALTER TABLE pedidos ADD COLUMN IF NOT EXISTS descuento DECIMAL(10,2) NOT NULL DEFAULT 0;
ALTER TABLE pedidos ADD COLUMN IF NOT EXISTS id_horario INT DEFAULT NULL;
ALTER TABLE pedidos ADD COLUMN IF NOT EXISTS nombre_retira VARCHAR(50) DEFAULT NULL;
ALTER TABLE pedidos ADD COLUMN IF NOT EXISTS ci_retira INT DEFAULT NULL;
ALTER TABLE promocion_productos ADD COLUMN IF NOT EXISTS cantidad_requerida INT NOT NULL DEFAULT 1;
ALTER TABLE pedidos MODIFY estado ENUM('PENDIENTE','CONFIRMADO','PREPARACION','ENVIADO','ENTREGADO','LISTO_PARA_RECOGER','CANCELADO') NOT NULL DEFAULT 'PENDIENTE';
-- Completa la columna que usa el inicio de sesión.
ALTER TABLE live_productos ADD UNIQUE INDEX IF NOT EXISTS uk_live_producto (id_live,id_producto);
ALTER TABLE detalle_carrito ADD UNIQUE INDEX IF NOT EXISTS uk_carrito_producto (id_carrito,id_producto);
UPDATE ventas SET estado='CONFIRMADA' WHERE estado='Y';
UPDATE ventas SET id_pedido=NULL WHERE id_pedido=0;
DROP VIEW IF EXISTS vw_catalogo_productos;
DROP FUNCTION IF EXISTS f_stock_disponible;
DELIMITER //
CREATE FUNCTION f_stock_disponible(p_id_producto INT) RETURNS INT
READS SQL DATA NOT DETERMINISTIC
BEGIN
    DECLARE existencias INT DEFAULT 0;
    DECLARE asignadas INT DEFAULT 0;
    SELECT COALESCE(SUM(CASE WHEN tipo_movimiento = 'ENTRADA' THEN cantidad ELSE -cantidad END),0)
      INTO existencias FROM movimientos_stock WHERE id_producto = p_id_producto;
    SELECT COALESCE(SUM(lp.cantidad),0) INTO asignadas
      FROM live_productos lp JOIN lives l ON l.id_live = lp.id_live
      WHERE lp.id_producto = p_id_producto AND l.estado IN ('PROGRAMADO','EN_CURSO')
        AND TIMESTAMP(l.fecha,l.hora_fin) > NOW();
    RETURN GREATEST(existencias - asignadas, 0);
END//
DELIMITER ;
CREATE VIEW vw_catalogo_productos AS
SELECT id_producto, nombre AS nombre_prod, precio_venta AS precio,
       f_stock_disponible(id_producto) AS cantidad,
       CASE WHEN f_stock_disponible(id_producto) > 0 THEN 'Disponible' ELSE 'Vacio' END AS disponibilidad
FROM productos WHERE activo = 1;
DELIMITER //
CREATE TRIGGER IF NOT EXISTS auditoria_sin_edicion BEFORE UPDATE ON auditoria
FOR EACH ROW BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La auditoría no se puede modificar'; END//
CREATE TRIGGER IF NOT EXISTS auditoria_sin_borrado BEFORE DELETE ON auditoria
FOR EACH ROW BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La auditoría no se puede eliminar'; END//
DELIMITER ;
INSERT IGNORE INTO parametros_sistema (nombre,valor,descripcion,tipo_dato) VALUES
('TIEMPO_APARTADO','15','Minutos de reserva por defecto','INTEGER'),
('COSTO_ENVIO','10','Costo de entrega en punto y horario','DECIMAL'),
('DIAS_DEPOSITO','30','Días máximos en depósito','INTEGER');

-- Las ventas históricas de lives abiertos aún no generaron salida en la versión anterior.
INSERT INTO movimientos_stock (id_producto,tipo_movimiento,cantidad,motivo,id_usuario)
SELECT dv.id_producto,'SALIDA',dv.cantidad,CONCAT('Migración venta ',v.id_venta),u.id_usuario
FROM ventas v JOIN detalle_ventas dv ON v.id_venta=dv.id_venta
JOIN lives l ON l.id_live=v.id_live JOIN usuarios u ON u.id_usuario=l.id_anfitrion
WHERE l.estado='EN_CURSO' AND NOT EXISTS (
 SELECT 1 FROM movimientos_stock ms WHERE ms.id_producto=dv.id_producto
 AND ms.motivo IN (CONCAT('Migración venta ',v.id_venta),CONCAT('Venta #',v.id_venta)));

SET FOREIGN_KEY_CHECKS=1;

-- Mantener los roles originales; no cambiar asignaciones existentes.
INSERT INTO roles(nombre,descripcion) SELECT 'ALMACEN','Encargado de inventario y logística' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='ALMACEN');
INSERT INTO roles(nombre,descripcion) SELECT 'ANFITRION','Anfitrión o moderador de lives' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='ANFITRION');
INSERT INTO roles(nombre,descripcion) SELECT 'TIENDA','Encargado de tienda y atención al cliente' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='TIENDA');
INSERT INTO roles(nombre,descripcion) SELECT 'COMERCIAL','Encargado de promociones y reportes' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='COMERCIAL');
INSERT INTO roles(nombre,descripcion) SELECT 'ADMINISTRADOR','Administrador del sistema' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='ADMINISTRADOR');
INSERT INTO roles(nombre,descripcion) SELECT 'Cliente','Realiza compras en tienda y lives' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='Cliente');
