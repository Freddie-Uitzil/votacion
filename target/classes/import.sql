INSERT INTO distrito (name) VALUES ('Norte'), ('Centro');

INSERT INTO corredor (name, ubicacion, distrito_id)
VALUES
    ('Corredor 1', 'Ubicación A', 1),
    ('Corredor 2', 'Ubicación B', 2);

INSERT INTO proyectos (name, ubicacion, tipo, distrito_id)
VALUES
    ('Parque Infantil', 'Colonia A', 'PARQUE', 1),
    ('Cancha Deportiva', 'Colonia B', 'ESPACIO_PUBLICO', 2);

INSERT INTO ciudadano (nombre, apellido, curp, birthDate, ubicacion, distrito_id, type)
VALUES
    ('Juan', 'Pérez', 'CURP123456789012', '1990-01-01', 'Centro', 1, 'VOTANTE'),
    ('Ana', 'López', 'CURP987654321098', '1995-05-10', 'Norte', 2, 'VOTANTE');
