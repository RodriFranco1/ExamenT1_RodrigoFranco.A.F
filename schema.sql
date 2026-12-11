CREATE TABLE IF NOT EXISTS cliente (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nombre VARCHAR(80) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    fecha_alta DATE,
    persona_contacto VARCHAR(80) NOT NULL,
    telefono_contacto VARCHAR(20),
    ultima_cita DATE
    );

CREATE TABLE IF NOT EXISTS cita (
                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                    fecha DATE NOT NULL,
                                    motivo VARCHAR(100),
    importe DECIMAL(8,2) NOT NULL,
    cliente_id INT NOT NULL,
    CONSTRAINT fk_cita_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    );