#!/bin/bash
SQL_HOST="sqlserver"
SQL_USER="sa"
SQL_PASS="Chn@2024Secure!"

echo "Esperando a que SQL Server inicie en $SQL_HOST..."
sleep 10

for i in {1..30}; do
    /opt/mssql-tools18/bin/sqlcmd -S "$SQL_HOST" -U "$SQL_USER" -P "$SQL_PASS" -C -N -d master -Q "SELECT 1" > /dev/null 2>&1
    if [ $? -eq 0 ]; then
        echo "SQL Server disponible. Creando base de datos..."
        /opt/mssql-tools18/bin/sqlcmd -S "$SQL_HOST" -U "$SQL_USER" -P "$SQL_PASS" -C -N -d master -Q "
            IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'chn_prestamos')
            BEGIN
                CREATE DATABASE chn_prestamos;
                PRINT 'Base de datos chn_prestamos creada exitosamente.';
            END
            ELSE
                PRINT 'Base de datos chn_prestamos ya existe.';
        "
        echo "Inicializacion completada."
        exit 0
    fi
    echo "Intento $i: SQL Server no disponible, reintentando en 3s..."
    sleep 3
done

echo "ERROR: SQL Server no respondio despues de 90 segundos."
exit 1
