CREATE TABLE  IF NOT EXISTS  solicitud(
                           id SERIAL PRIMARY KEY,
                           documento BIGINT NOT NULL,
                           monto NUMERIC(15,2) NOT NULL,
                           estado VARCHAR(50) NOT NULL,
                           plazo VARCHAR(50) NOT NULL,
                           tipo_prestamo VARCHAR(50) NOT NULL,
                           fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
