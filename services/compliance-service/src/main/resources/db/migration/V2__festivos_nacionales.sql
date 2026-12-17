-- Festivos nacionales que no se pueden sustituir. Comprobar cada año con la resolución del BOE
-- que publica la Dirección General de Trabajo, y añadir los autonómicos y locales en migraciones nuevas.
insert into holiday(day, region_code, name) values
    ('2026-12-08', 'ES', 'Inmaculada Concepción'),
    ('2026-12-25', 'ES', 'Natividad del Señor'),
    ('2027-01-01', 'ES', 'Año Nuevo'),
    ('2027-01-06', 'ES', 'Epifanía del Señor'),
    ('2027-03-26', 'ES', 'Viernes Santo'),
    ('2027-05-01', 'ES', 'Fiesta del Trabajo'),
    ('2027-08-15', 'ES', 'Asunción de la Virgen'),
    ('2027-10-12', 'ES', 'Fiesta Nacional de España'),
    ('2027-11-01', 'ES', 'Todos los Santos'),
    ('2027-12-06', 'ES', 'Día de la Constitución'),
    ('2027-12-08', 'ES', 'Inmaculada Concepción'),
    ('2027-12-25', 'ES', 'Natividad del Señor');
