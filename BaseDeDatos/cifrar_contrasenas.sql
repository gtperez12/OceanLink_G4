
USE mibasededatos;

SET SQL_SAFE_UPDATES = 0;

UPDATE USUARIO
SET password = SHA2(password, 256)
WHERE CHAR_LENGTH(password) <> 64;

SET SQL_SAFE_UPDATES = 1;

SELECT correo, CHAR_LENGTH(password) AS largo FROM USUARIO;
