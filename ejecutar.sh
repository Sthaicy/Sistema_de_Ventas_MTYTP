#!/usr/bin/env bash
# Compila y ejecuta el sistema de ventas (sin necesidad de NetBeans).
# Uso:
#   ./ejecutar.sh              -> compila y abre el login
#   ./ejecutar.sh --solo-compile  -> solo compila
set -e
cd "$(dirname "$0")/Modulos"

CP="lib/mysql-connector-j-9.4.0.jar:lib/jcalendar-1.4.jar"
OUT="build/classes"
SOURCE_DIRS=(../modulo_01/src ../modulo_02/src ../modulo_03/src ../modulo_04/src ../modulo_05/src)
mkdir -p "$OUT"

echo ">> Compilando $(find "${SOURCE_DIRS[@]}" -name '*.java' | wc -l) archivos Java..."
find "${SOURCE_DIRS[@]}" -name '*.java' > /tmp/fuentes_sistema_ventas.txt
javac -encoding UTF-8 -nowarn -cp "$CP" -d "$OUT" @/tmp/fuentes_sistema_ventas.txt
echo ">> Compilacion OK."

if [ "$1" = "--solo-compile" ]; then
  exit 0
fi

echo ">> Ejecutando (clase principal: inicioSesion.LoginUsuario)..."
java -cp "$OUT:$CP" inicioSesion.LoginUsuario
