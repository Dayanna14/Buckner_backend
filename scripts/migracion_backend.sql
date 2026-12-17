-- =====================================================================
-- Migración de BD_Buckner para el modelo de datos actualizado (capítulo 14)
-- Ejecutar en pgAdmin > Query Tool, sobre BD_Buckner.
-- =====================================================================

-- ---------------------------------------------------------------------
-- PASO 1: ejecutar ANTES de arrancar el backend por primera vez
-- ---------------------------------------------------------------------

-- 1.1 Menú semanal: plato_menu deja de apuntar a menu_mensual.
--     OJO: borra los platos asignados a menús mensuales (no se convierten solos a semanas).
DELETE FROM plato_menu;
ALTER TABLE plato_menu DROP COLUMN IF EXISTS id_menu;
DROP TABLE IF EXISTS menu_mensual;

-- 1.2 Dinero numeric(10,2) y cantidades numeric(10,3) (BigDecimal en Java)
ALTER TABLE comprobante       ALTER COLUMN total                TYPE numeric(10,2);
ALTER TABLE comprobante       ALTER COLUMN monto_recibido       TYPE numeric(10,2);
ALTER TABLE comprobante       ALTER COLUMN vuelto_recibido      TYPE numeric(10,2);
ALTER TABLE item_lista_compra ALTER COLUMN precio_unitario      TYPE numeric(10,2);
ALTER TABLE item_lista_compra ALTER COLUMN cantidad             TYPE numeric(10,3);
ALTER TABLE ingrediente_plato ALTER COLUMN cantidad_por_persona TYPE numeric(10,3);
ALTER TABLE producto          ALTER COLUMN stock_estimado       TYPE numeric(10,3);
ALTER TABLE producto          ALTER COLUMN consumo_diario       TYPE numeric(10,3);

-- 1.3 Antes de los nombres únicos: estas consultas deben devolver 0 filas.
--     Si devuelven algo, corrige o renombra los duplicados antes de arrancar.
SELECT lower(nombre), count(*) FROM plato    GROUP BY lower(nombre) HAVING count(*) > 1;
SELECT lower(nombre), count(*) FROM producto GROUP BY lower(nombre) HAVING count(*) > 1;
SELECT id_lista, id_producto, count(*) FROM item_lista_compra GROUP BY id_lista, id_producto HAVING count(*) > 1;

-- 1.4 Reglas que también protege la base de datos (además de Spring Boot)
ALTER TABLE item_lista_compra ADD CONSTRAINT ck_item_cantidad     CHECK (cantidad > 0);
ALTER TABLE item_lista_compra ADD CONSTRAINT ck_item_precio       CHECK (precio_unitario IS NULL OR precio_unitario >= 0);
ALTER TABLE ingrediente_plato ADD CONSTRAINT ck_ingrediente_cant  CHECK (cantidad_por_persona > 0);
ALTER TABLE comprobante       ADD CONSTRAINT ck_comprobante_total CHECK (total > 0);
ALTER TABLE producto          ADD CONSTRAINT ck_producto_stock    CHECK (stock_estimado >= 0);
ALTER TABLE periodo_delegada  ADD CONSTRAINT ck_periodo_fechas    CHECK (fecha_fin >= fecha_inicio);

-- ---------------------------------------------------------------------
-- PASO 2: ejecutar DESPUÉS de arrancar el backend una vez
--         (Hibernate ya creó version_receta, gasto, movimiento_inventario, etc.)
-- ---------------------------------------------------------------------

-- 2.1 Cada plato que ya tenía ingredientes recibe su versión 1 de receta
INSERT INTO version_receta (id_plato, version, fecha_inicio, estado)
SELECT DISTINCT ip.id_plato, 1, CURRENT_DATE, 'VIGENTE'
FROM ingrediente_plato ip
WHERE NOT EXISTS (SELECT 1 FROM version_receta v WHERE v.id_plato = ip.id_plato);

UPDATE ingrediente_plato ip
SET id_version = v.id_version
FROM version_receta v
WHERE v.id_plato = ip.id_plato AND v.version = 1 AND ip.id_version IS NULL;

-- 2.1b El ingrediente ya no guarda el plato: se obtiene desde su versión.
--      id_version pasa a ser obligatorio.
ALTER TABLE ingrediente_plato DROP COLUMN IF EXISTS id_plato;
ALTER TABLE ingrediente_plato ALTER COLUMN id_version SET NOT NULL;

-- 2.1c Un plato no puede repetir el número de versión
--      (Hibernate la crea al arrancar; esta línea es por si no la creó)
ALTER TABLE version_receta DROP CONSTRAINT IF EXISTS uk_version_plato;
ALTER TABLE version_receta ADD CONSTRAINT uk_version_plato UNIQUE (id_plato, version);

-- 2.1d plato_menu guarda la versión de receta usada en el menú
UPDATE plato_menu pm
SET id_version = v.id_version
FROM version_receta v
WHERE v.id_plato = pm.id_plato AND v.estado = 'VIGENTE' AND pm.id_version IS NULL;
-- Si esta consulta devuelve filas, esos platos no tienen receta: regístrala o borra esas filas
SELECT * FROM plato_menu WHERE id_version IS NULL;
ALTER TABLE plato_menu ALTER COLUMN id_version SET NOT NULL;

-- 2.1f plato_menu ya no guarda id_plato: el plato se obtiene desde version_receta
--      (así la versión siempre pertenece al plato correcto)
ALTER TABLE plato_menu DROP COLUMN IF EXISTS id_plato;

-- 2.1e Cantidades en numeric(10,3) también en columnas nuevas
--      (por si se crearon como double en una corrida anterior)
ALTER TABLE producto              ALTER COLUMN stock_minimo      TYPE numeric(10,3);
ALTER TABLE movimiento_inventario ALTER COLUMN cantidad          TYPE numeric(10,3);
ALTER TABLE inventario_detalle    ALTER COLUMN cantidad_estimada TYPE numeric(10,3);
ALTER TABLE inventario_detalle    ALTER COLUMN cantidad_contada  TYPE numeric(10,3);
ALTER TABLE inventario_detalle    ALTER COLUMN diferencia        TYPE numeric(10,3);

-- 2.2 Reglas en las tablas nuevas
ALTER TABLE producto              ADD CONSTRAINT ck_producto_otros   CHECK ((stock_minimo IS NULL OR stock_minimo >= 0) AND (consumo_diario IS NULL OR consumo_diario >= 0));
ALTER TABLE movimiento_inventario ADD CONSTRAINT ck_mov_cantidad     CHECK (cantidad > 0);
ALTER TABLE inventario_detalle    ADD CONSTRAINT ck_inv_contada      CHECK (cantidad_contada >= 0);
ALTER TABLE gasto                 ADD CONSTRAINT ck_gasto_monto      CHECK (monto > 0);
ALTER TABLE entrega_dinero        ADD CONSTRAINT ck_entrega_monto    CHECK (monto > 0);
ALTER TABLE rendicion_compra      ADD CONSTRAINT ck_rendicion_montos CHECK (total_recibido >= 0 AND total_gastado >= 0);
ALTER TABLE grupo_limpieza        ADD CONSTRAINT ck_grupo_fechas     CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio);
ALTER TABLE cargo_institucional   ADD CONSTRAINT ck_cargo_fechas     CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio);
ALTER TABLE menu_semanal          ADD CONSTRAINT ck_menu_fechas      CHECK (fecha_fin >= fecha_inicio);

-- ============================================================
-- PASO 3 (opcional): una sola rendición por lista de compra
-- El backend ya lo impide para registros nuevos. Esta restricción lo asegura también en la base.
-- 3.1 Revisar primero si hay listas con más de una rendición (debe salir vacío):
SELECT id_lista, COUNT(*) AS rendiciones FROM rendicion_compra GROUP BY id_lista HAVING COUNT(*) > 1;
-- 3.2 Si salen filas, decidir cuál rendición se conserva y corregir la otra antes de seguir.
-- 3.3 Agregar la restricción:
-- ALTER TABLE rendicion_compra ADD CONSTRAINT uk_rendicion_lista UNIQUE (id_lista);
