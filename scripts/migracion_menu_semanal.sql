-- Ejecutar UNA sola vez en BD_Buckner (pgAdmin > Query Tool) ANTES de arrancar el backend.
-- Motivo: plato_menu ahora apunta a menu_semanal y se elimina menu_mensual.
-- OJO: borra los platos que estaban asignados a menús mensuales,
-- porque no se pueden convertir solos a semanas.

DELETE FROM plato_menu;
ALTER TABLE plato_menu DROP COLUMN IF EXISTS id_menu;
DROP TABLE IF EXISTS menu_mensual;

-- Al arrancar, Hibernate (ddl-auto=update) crea menu_semanal y la nueva columna id_menu en plato_menu.
