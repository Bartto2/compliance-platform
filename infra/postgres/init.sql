-- Una base de datos y un usuario por servicio: ningún servicio puede leer las tablas de otro.
create user company with password 'company';
create database company_db owner company;

create user compliance with password 'compliance';
create database compliance_db owner compliance;

create user keycloak with password 'keycloak';
create database keycloak_db owner keycloak;

-- btree_gist hace falta para la restricción EXCLUDE de rule_version (versiones sin solapes).
\connect compliance_db
create extension if not exists btree_gist;
