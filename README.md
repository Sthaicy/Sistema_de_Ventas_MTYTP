# Sistema de Ventas — NetBeans

Aplicación Java Swing integrada. Se abre desde **NetBeans**, con **JDK 21** y **MariaDB 10.11 o posterior**. HeidiSQL se utiliza para preparar la base de datos. Las bibliotecas MySQL Connector/J 9.4.0 y JCalendar 1.4 están incluidas en `Modulos/lib`.

## Carpetas del proyecto

```text
Sistema_de_Ventas_MTYTP/
├── README.md
├── config.properties
├── base_datos/
│   ├── 01_crear_o_actualizar.sql
│   └── 02_datos_prueba.sql
├── Modulos/                 ← abrir en NetBeans
├── modulo_01/src/           ← inventario
├── modulo_02/src/           ← lives
├── modulo_03/src/           ← tienda, clientes y pedidos
├── modulo_04/src/           ← promociones, pago y reportes
└── modulo_05/src/           ← acceso, administración e integración
```

Descargar o clonar **todo el repositorio**. No copiar solamente `Modulos`: utiliza las fuentes de las cinco carpetas vecinas.

## Instalación desde cero

1. Instalar los requisitos e iniciar el motor de MariaDB. Mantenerlo iniciado mientras se use el programa.
2. Abrir HeidiSQL y conectarse al servidor local con el usuario y contraseña de MariaDB.
3. Ejecutar **completo `base_datos/01_crear_o_actualizar.sql`**. Crea `inventario_logistica`, sus tablas, roles, columnas, parámetros iniciales, función de stock, vista y disparadores de auditoría.
4. Ejecutar **completo `base_datos/02_datos_prueba.sql`**, después del `01`, para disponer de cuentas y productos de demostración. Incluye 12 proveedores, 120 cajas, 2400 productos y 90 ventas de los últimos dos meses, con ambos canales y las tres modalidades de entrega.
5. Ajustar `config.properties` y abrir el proyecto en NetBeans como se indica más abajo.

En HeidiSQL usar **Archivo → Ejecutar archivo SQL**, seleccionar el archivo y codificación **UTF-8**. Se ejecuta al aceptarlo. También se puede cargar el contenido en una pestaña de consulta y ejecutarlo completo con **F9**. Conservar las instrucciones `DELIMITER`. Esperar a que cada archivo termine sin errores antes de continuar.

El `02` es para una base vacía o de demostración. **No mezclarlo con los datos reales del grupo**: usa identificadores fijos para cajas, productos y ventas. Puede repetirse sobre su propia base de demostración; conserva los registros existentes y no reinicia fechas ni repone productos vendidos. Para comenzar otra demostración desde cero, usar una base vacía después de respaldar lo que se quiera conservar.

## Si ya tienes una base anterior o una instalación parcial

1. Respaldar `inventario_logistica` desde HeidiSQL mediante la exportación SQL de **estructura y datos**.
2. Ejecutar completo **`base_datos/01_crear_o_actualizar.sql`**. Es el mismo archivo de una instalación nueva: crea lo que falta y actualiza las versiones anteriores del grupo. No elimina tablas, usuarios ni contraseñas.
3. Incluye las columnas `usuarios.correo`, `clientes.id_usuario`, datos de retiro, cantidades y descuentos, los estados de pedidos, el cálculo de stock y los movimientos pendientes de ventas antiguas de lives abiertos.
4. Si tienes datos reales, **no ejecutar el `02`**. Continuar con las cuentas habituales. Si estás reparando una base exclusivamente de demostración donde la carga quedó incompleta, ejecutar el `02` actualizado después del `01`.
5. Cerrar las pestañas antiguas de los SQL en HeidiSQL y abrir los archivos de este repositorio para evitar ejecutar versiones anteriores.

El `01` puede repetirse. Las advertencias de columna o índice ya existente son esperables. Ante un **error**, detenerse y revisar el mensaje. Por ejemplo, registros duplicados de un producto en un mismo live o carrito deben revisarse antes de crear su índice único; el script no los borra automáticamente.

**Estos dos archivos sustituyen los antiguos scripts separados de instalación, actualización, demostración y reparación. No ejecutar además los antiguos `03`, `04`, `05` o `06`.**

## Configurar la conexión

Editar **`config.properties` en la raíz**, fuera de `Modulos`:

```properties
db.host=localhost
db.port=3306
db.nombre=inventario_logistica
db.usuario=root
db.password=
```

Es la conexión original: `root` con contraseña vacía. Si HeidiSQL usa otra contraseña o puerto, escribir esos mismos datos aquí, sin comillas. Los scripts no crean ni cambian la contraseña de MariaDB.

`root` es la cuenta de conexión a la base. Para entrar en el formulario del programa se usan las cuentas de aplicación de la tabla siguiente.

## Usuarios y roles originales

En una base nueva el `02` crea estas cuentas, con los **nombres anteriores** y contraseña **`Grupo2026`**:

| Usuario | Rol | Acceso |
|---|---|---|
| `Almacen01` | ALMACEN | Proveedores, cajas, categorías, productos y movimientos de stock. |
| `Anfitrion01` | ANFITRION | Programación y gestión de lives, catálogo asignado, seguimiento de ventas y apartados. |
| `Tienda01` | TIENDA | Clientes, pedidos, estados, cancelaciones, historial y gestión de entregas disponible. |
| `Comercial01` | COMERCIAL | **Promociones**, **Cupones**, **Reglas de Promociones** y **Reportes y comprobantes**. |
| `Admin01` | ADMINISTRADOR | Cuentas y asignación de roles, parámetros y entregas, auditoría, inventario, pedidos, promociones y reportes. Las categorías se administran desde inventario. |
| `Cliente01` | Cliente | Catálogo, carrito, compra con pago simulado, participación en lives e historial de compras. |

Los roles siguen como antes: no existe un rol separado llamado «Promociones». Para gestionar promociones entrar con **`Comercial01`**; también hay acceso desde el menú de administrador.

Si una cuenta con ese nombre ya existía, **se conserva su contraseña y su estado de activación**. `Grupo2026` corresponde a las cuentas nuevas creadas por el `02`. El `01` tampoco restablece contraseñas. Las cuentas existentes se gestionan desde la administración de cuentas.

El `02` vincula `Cliente01` con un registro de cliente para comprar. El cupón de ejemplo es **`BIENVENIDA10`**, con mínimo de Bs 20 y un uso por cliente. El live de ejemplo corresponde al día en que se cargan los datos; después el anfitrión debe programar otro live.

La tabla describe los accesos de las funciones existentes; no significa que todos los pendientes de las diapositivas estén implementados. Por ejemplo, reclamos, clasificación automática de clientes y varias direcciones siguen requiriendo trabajo en sus módulos.

## Abrir y ejecutar en NetBeans

1. **Archivo → Abrir proyecto**: seleccionar **`Modulos`**, conservando las carpetas vecinas y `config.properties`.
2. Clic derecho sobre el proyecto → **Propiedades → Bibliotecas / Libraries**: seleccionar **JDK 21**. Si falta, añadirlo desde **Herramientas → Plataformas Java**.
3. En **Fuentes / Sources**, comprobar nivel de código **21**. En **Compilar / Compiling**, mantener desactivada **Compile on Save**.
4. Si hay bibliotecas faltantes, seleccionarlas desde `Modulos/lib`.
5. En **Ejecutar / Run**, comprobar clase principal **`inicioSesion.LoginUsuario`**. Mantener el directorio de trabajo predeterminado, la carpeta `Modulos`: desde allí se encuentra `../config.properties`.
6. Clic derecho en el proyecto → **Clean and Build / Limpiar y construir**. Esperar **BUILD SUCCESSFUL**.
7. Con MariaDB iniciado, clic derecho → **Run / Ejecutar**. También se puede establecer como proyecto principal y usar **F6**. No ejecutar un formulario suelto con Shift+F6: el inicio de sesión establece el rol y el cliente necesarios.
8. Entrar con una cuenta de la tabla. Para cambiar de rol, cerrar sesión y entrar con otra cuenta.

Después de preparar la instalación, basta con iniciar MariaDB y ejecutar el proyecto. No ejecutar los SQL cada vez.

## Formularios y reportes

Los formularios originales mantienen su diseño general y los accesos de integración. Los nuevos de **pago y reportes** están en `modulo_04/src/vista`; **pedidos**, en `modulo_03/src/TiendaVirtual`; **parámetros y auditoría**, en `modulo_05/src/Admin`. Cada uno tiene `.java` y `.form` para editarlo desde **Design** en NetBeans.

En reportes: elegir fechas, categoría, canal y tipo; pulsar **Consultar**. Para comprobantes o cierres, escribir el número de venta o live y pulsar el botón correspondiente. **Guardar reporte** genera HTML; abrirlo en un navegador y usar **Imprimir → Guardar como PDF** si se necesita PDF.

## Errores frecuentes

| Mensaje | Qué revisar |
|---|---|
| `Access denied for user...` | Credenciales en `config.properties`; deben permitir conectarse desde HeidiSQL al mismo servidor. |
| `Unknown database` | Ejecutar el `01` y comprobar `db.nombre`. |
| `Unknown column correo`, `id_usuario` u otra columna anterior | Ejecutar completo el `01` actual; repetir el `02` solo si es una base de demostración. |
| Conexión rechazada | Motor de MariaDB iniciado, servidor y puerto correctos. |
| Usuario o contraseña incorrectos en el formulario | Cuenta de aplicación correcta; las contraseñas existentes se conservan al actualizar. |
| No tiene cliente asociado | Cuenta vinculada mediante `clientes.id_usuario`; en la base nueva se prepara `Cliente01`. |
| `class file has wrong version` | JDK 21 y Clean and Build. NetBeans y otros editores deben compilar en carpetas distintas. |
| No se encuentra `config.properties` | Conservarlo en la raíz y usar el directorio de trabajo predeterminado de `Modulos`. |

## Verificación

Se compiló con JDK 21. Los SQL se comprobaron en una instancia temporal de MariaDB: instalación nueva con datos de prueba y actualización de las dos versiones anteriores disponibles. Se repitió la actualización y se comprobó que conserva las contraseñas existentes. Los auxiliares de verificación permanecen fuera del repositorio.
