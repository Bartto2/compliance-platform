-- Datos de demostración (solo con el perfil "demo"). El tenant coincide con el grupo "Clinica Demo" de Keycloak.
insert into tenant(id, name, plan) values
    ('0b5c8f6e-2f3a-4c1d-9e7a-5d4b3c2a1f00', 'Clínica Demo', 'PILOT');

insert into company(id, tenant_id, tax_id, legal_name, legal_form, sector_pack, cnae, region_code,
                    municipality_code, employees, attributes) values
    ('7c1e2d3f-4a5b-4c6d-8e9f-0a1b2c3d4e5f', '0b5c8f6e-2f3a-4c1d-9e7a-5d4b3c2a1f00', '12345678Z',
     'Clínica Podológica Demo', 'AUTONOMO', 'SANIDAD-CLINICAS', '8690', 'ES-AN', '14021', 2,
     '{"iva_exento": true, "tiene_radiologia": true, "genera_residuos_sanitarios": true,
       "local_alquilado": true, "profesionales_sanitarios": 2}');
