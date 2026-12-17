-- Datos de demostración (solo con el perfil "demo"). Cada cliente es un tenant con una empresa,
-- y su tenant coincide con el grupo del mismo nombre en Keycloak (infra/keycloak/realm-compliance.json).
insert into tenant(id, name, plan) values
    ('0b5c8f6e-2f3a-4c1d-9e7a-5d4b3c2a1f00', 'Talleres Hermanos Ruiz SL', 'PILOT'),
    ('1c6d9f7a-3a4b-4d2e-8f1a-6e5d4c3b2a10', 'Reformas Norte SL', 'PILOT'),
    ('2d7e0a8b-4b5c-4e3f-9a2b-7f6e5d4c3b21', 'Taberna El Patio SL', 'PILOT'),
    ('3e8f1b9c-5c6d-4f40-8b3c-807f6e5d4c32', 'Clínica Podológica Sur', 'PILOT');

insert into company(id, tenant_id, tax_id, legal_name, legal_form, sector_pack, cnae, region_code,
                    municipality_code, employees, attributes) values
    ('3f1a2b4c-5d6e-4f70-8a9b-0c1d2e3f4a5b', '0b5c8f6e-2f3a-4c1d-9e7a-5d4b3c2a1f00', 'B46000000', 'Talleres Hermanos Ruiz SL',
     'SL', 'TALLER-AUTOMOCION', '4520', 'ES-VC', '46250', 5,
     '{"genera_residuos_peligrosos": true, "tiene_extintores": true, "local_alquilado": true}'),
    ('6b7c8d9e-0f1a-4b2c-9d3e-4f5a6b7c8d9e', '1c6d9f7a-3a4b-4d2e-8f1a-6e5d4c3b2a10', 'B28000000', 'Reformas Norte SL',
     'SL', 'REFORMAS-CONSTRUCCION', '4399', 'ES-MD', '28079', 3,
     '{"subcontrata": true, "genera_rcd": true, "local_alquilado": false}'),
    ('9a8b7c6d-5e4f-4a3b-8c2d-1e0f9a8b7c6d', '2d7e0a8b-4b5c-4e3f-9a2b-7f6e5d4c3b21', 'B41000000', 'Taberna El Patio SL',
     'SL', 'HOSTELERIA', '5630', 'ES-AN', '41091', 4,
     '{"tiene_terraza": true, "pone_musica": true, "local_alquilado": true}'),
    ('7c1e2d3f-4a5b-4c6d-8e9f-0a1b2c3d4e5f', '3e8f1b9c-5c6d-4f40-8b3c-807f6e5d4c32', '12345678Z', 'Clínica Podológica Sur',
     'AUTONOMO', 'SANIDAD-CLINICAS', '8690', 'ES-AN', '14021', 2,
     '{"iva_exento": true, "tiene_radiologia": true, "genera_residuos_sanitarios": true, "local_alquilado": true, "profesionales_sanitarios": 2}');
