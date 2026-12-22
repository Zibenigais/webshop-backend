#!/bin/sh
# Runs once, the first time the database container is created.
# Creates one database per service, plus one test database for each.
# Tables are created by Spring Data JPA in each service.
set -e

psql -v ON_ERROR_STOP=1 -v product_password="$PRODUCT_DB_PASSWORD" \
     --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
-- Main Service: same user as the main database, separate test data
CREATE DATABASE webshop_test OWNER webshop_user;

-- Product Service: its own user, its own databases
CREATE USER product_user WITH PASSWORD :'product_password';
CREATE DATABASE productdb OWNER product_user;
CREATE DATABASE productdb_test OWNER product_user;
SQL
