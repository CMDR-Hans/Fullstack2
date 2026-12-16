CREATE TABLE cliente_telefonos_invalidos_migracion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    telefono VARCHAR(16) NOT NULL,
    migrado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_cliente_telefonos_invalidos_cliente_id (cliente_id)
) ENGINE=InnoDB;

INSERT INTO cliente_telefonos_invalidos_migracion (cliente_id, telefono)
SELECT cliente_id, telefono
FROM cliente_telefonos
WHERE telefono NOT REGEXP '^[+][1-9][0-9]{7,14}$';

DELETE FROM cliente_telefonos
WHERE telefono NOT REGEXP '^[+][1-9][0-9]{7,14}$';

ALTER TABLE cliente_telefonos
    ADD CONSTRAINT ck_cliente_telefonos_e164
    CHECK (telefono REGEXP '^[+][1-9][0-9]{7,14}$');