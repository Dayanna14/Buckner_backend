-- =====================================================================
-- RedBeca: VACIAR TODA LA BASE (Neon)
-- Borra TODOS los datos de TODAS las tablas y reinicia los id en 1.
-- No borra las tablas (la estructura la mantiene el backend).
-- NO SE PUEDE DESHACER. Correr solo una vez, antes de 01 y 02.
-- Orden: 00_reiniciar_base.sql -> 01_datos_iniciales.sql -> privado/02_casa_diciembre_2026.sql
-- =====================================================================
DO $$
DECLARE
    tablas text;
BEGIN
    SELECT string_agg(format('%I.%I', schemaname, tablename), ', ')
      INTO tablas
      FROM pg_tables
     WHERE schemaname = 'public';
    IF tablas IS NOT NULL THEN
        EXECUTE 'TRUNCATE TABLE ' || tablas || ' RESTART IDENTITY CASCADE';
    END IF;
END $$;

-- Revisión: todas las tablas deben quedar en 0
SELECT 'users' AS tabla, count(*) FROM users
UNION ALL SELECT 'zona', count(*) FROM zona
UNION ALL SELECT 'plato', count(*) FROM plato
UNION ALL SELECT 'turno', count(*) FROM turno;
