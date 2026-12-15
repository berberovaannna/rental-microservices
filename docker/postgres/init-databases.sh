#!/bin/bash
set -e

# Этот скрипт выполняется один раз при первом запуске контейнера postgres
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE property_db;
    CREATE DATABASE booking_db;
    CREATE DATABASE payment_db;
    CREATE DATABASE contract_db;
    CREATE DATABASE review_db;
    CREATE DATABASE notification_db;
EOSQL