-- Plantilla de cuentas de presentacion local.
-- Copiar a seed-demo-users.sql, reemplazar ambos hashes y ejecutar
-- despues de que Flyway cree las tablas. No usar en produccion.

START TRANSACTION;

SET @admin_email = 'admin@sonidovivo.cl';
SET @admin_password_hash = 'REEMPLAZAR_HASH_BCRYPT_ADMIN';
SET @demo_email = 'prueba1@sonidovivo.cl';
SET @demo_password_hash = 'REEMPLAZAR_HASH_BCRYPT_CLIENT';

UPDATE usuarios
SET password_hash = @admin_password_hash
WHERE email = @admin_email;

INSERT INTO usuarios (email, password_hash, rol, cliente_id)
SELECT @admin_email, @admin_password_hash, 'ADMIN', NULL
WHERE NOT EXISTS (
    SELECT 1
    FROM usuarios
    WHERE email = @admin_email
);

INSERT INTO clientes (primer_nombre, segundo_nombre, primer_apellido, segundo_apellido)
SELECT 'Usuario', 'Prueba', 'Uno', NULL
WHERE NOT EXISTS (
    SELECT 1
    FROM cliente_emails
    WHERE email = @demo_email
);

SET @demo_cliente_id = COALESCE(
    (SELECT cliente_id FROM cliente_emails WHERE email = @demo_email LIMIT 1),
    NULLIF(LAST_INSERT_ID(), 0)
);

INSERT INTO cliente_emails (cliente_id, email)
SELECT @demo_cliente_id, @demo_email
WHERE @demo_cliente_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM cliente_emails
      WHERE email = @demo_email
  );

UPDATE usuarios
SET password_hash = @demo_password_hash
WHERE email = @demo_email;

INSERT INTO usuarios (email, password_hash, rol, cliente_id)
SELECT @demo_email, @demo_password_hash, 'CLIENT', @demo_cliente_id
WHERE @demo_cliente_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM usuarios
      WHERE email = @demo_email
  );

COMMIT;
