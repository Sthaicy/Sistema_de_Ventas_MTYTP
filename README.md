# Sistema de Ventas

Aplicación Swing para trabajar desde **NetBeans**, con JDK 21 y MariaDB.

## Abrir y ejecutar

1. Prepare la base de datos en HeidiSQL usando los scripts entregados por separado. Para actualizar la base anterior use `02_actualizacion.sql`; para una base nueva siga la guía PDF de instalación.
2. Ajuste `config.properties` con el servidor, puerto, base, usuario y contraseña de MariaDB.
3. Abra la carpeta **Modulos** como proyecto de NetBeans. Conserve junto a ella los directorios `modulo_01` a `modulo_05`.
4. Seleccione JDK 21, desactive Compile on Save y ejecute **Clean and Build**.
5. Con MariaDB iniciado, ejecute **Run Project (F6)**. La clase principal es `inicioSesion.LoginUsuario`.

Las bibliotecas necesarias se incluyen en `Modulos/lib`. Los formularios conservan sus archivos `.java` y `.form` para editarlos en la pestaña **Design**.

`config.properties` es necesario para ejecutar también desde NetBeans; no debe retirarse del proyecto.

Los documentos PDF y los scripts de base de datos se entregan aparte, en la carpeta `Material_Entrega_Sistema_Ventas`, fuera del repositorio. No se ejecutan automáticamente desde la aplicación. Las pruebas y los auxiliares de generación no forman parte del proyecto de NetBeans.
