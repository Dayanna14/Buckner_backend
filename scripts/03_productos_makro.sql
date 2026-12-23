-- Productos de la compra mensual en Makro (sacados de las listas de 2025-2026) y de aseo personal.
-- Se puede correr más de una vez: si un producto ya existe (mismo nombre), no lo duplica.
begin;

-- 1) Lo que compra la delegada para la casa (57 productos)
insert into producto (activo, categoria, nombre, stock_estimado, unidad) values
(true, 'Lácteos', 'Leche sin lactosa', 0, 'L'),
(true, 'Lácteos', 'Leche en bolsa', 0, 'unidad'),
(true, 'Lácteos', 'Leche de soya', 0, 'unidad'),
(true, 'Lácteos', 'Leche condensada', 0, 'lata'),
(true, 'Lácteos', 'Leche chocolatada', 0, 'unidad'),
(true, 'Lácteos', 'Yogur griego natural', 0, 'unidad'),
(true, 'Lácteos', 'Yogur griego de sabores', 0, 'unidad'),
(true, 'Lácteos', 'Queso parmesano rallado', 0, 'g'),
(true, 'Abarrotes', 'Mermelada', 0, 'unidad'),
(true, 'Abarrotes', 'Quinua', 0, 'kg'),
(true, 'Abarrotes', 'Avena entera', 0, 'kg'),
(true, 'Abarrotes', 'Avena molida', 0, 'kg'),
(true, 'Abarrotes', 'Maicena', 0, 'paquete'),
(true, 'Abarrotes', 'Fideos para sopa', 0, 'paquete'),
(true, 'Abarrotes', 'Cereal de desayuno', 0, 'paquete'),
(true, 'Abarrotes', 'Chía', 0, 'g'),
(true, 'Abarrotes', 'Linaza', 0, 'g'),
(true, 'Abarrotes', 'Salsa de tomate (Pomarola)', 0, 'unidad'),
(true, 'Abarrotes', 'Kétchup', 0, 'g'),
(true, 'Abarrotes', 'Miel', 0, 'unidad'),
(true, 'Abarrotes', 'Cacao en polvo', 0, 'g'),
(true, 'Abarrotes', 'Páprika', 0, 'g'),
(true, 'Abarrotes', 'Cúrcuma', 0, 'g'),
(true, 'Abarrotes', 'Canela en polvo', 0, 'g'),
(true, 'Abarrotes', 'Canela entera', 0, 'sobre'),
(true, 'Abarrotes', 'Pop corn', 0, 'paquete'),
(true, 'Abarrotes', 'Gelatina', 0, 'sobre'),
(true, 'Abarrotes', 'Flan / mazamorra', 0, 'sobre'),
(true, 'Abarrotes', 'Café instantáneo', 0, 'unidad'),
(true, 'Abarrotes', 'Té verde filtrante', 0, 'paquete'),
(true, 'Panadería', 'Pan de molde', 0, 'paquete'),
(true, 'Carnes', 'Hot dog', 0, 'paquete'),
(true, 'Carnes', 'Chorizo', 0, 'paquete'),
(true, 'Carnes', 'Cecina', 0, 'kg'),
(true, 'Carnes', 'Pavita (pierna)', 0, 'kg'),
(true, 'Carnes', 'Pulpa de cerdo', 0, 'kg'),
(true, 'Carnes', 'Costilla de cerdo', 0, 'kg'),
(true, 'Carnes', 'Bondiola', 0, 'kg'),
(true, 'Carnes', 'Chicharrón de prensa', 0, 'kg'),
(true, 'Carnes', 'Hamburguesas', 0, 'paquete'),
(true, 'Carnes', 'Alitas BBQ', 0, 'kg'),
(true, 'Carnes', 'Pollo broaster', 0, 'kg'),
(true, 'Carnes', 'Pescado bonito', 0, 'kg'),
(true, 'Carnes', 'Pollo entero', 0, 'unidad'),
(true, 'Bebidas', 'Frugos', 0, 'paquete'),
(true, 'Frutas', 'Frutas congeladas', 0, 'kg'),
(true, 'Limpieza', 'Suavizante', 0, 'L'),
(true, 'Limpieza', 'Quita grasa', 0, 'unidad'),
(true, 'Limpieza', 'Servilletas', 0, 'paquete'),
(true, 'Limpieza', 'Esponja metálica', 0, 'unidad'),
(true, 'Limpieza', 'Bicarbonato', 0, 'kg'),
(true, 'Limpieza', 'Limpiador de baño en spray', 0, 'unidad'),
(true, 'Limpieza', 'Cera autobrillante', 0, 'L'),
(true, 'Limpieza', 'Silicona', 0, 'unidad'),
(true, 'Limpieza', 'Bolsas medianas para táperes', 0, 'paquete'),
(true, 'Limpieza', 'Bolsas transparentes 3x10', 0, 'paquete'),
(true, 'Limpieza', 'Pato para baño', 0, 'unidad')
on conflict (nombre) do nothing;

-- 2) Aseo personal genérico, para que cada chica arme su lista (10 productos; el jabón de tocador ya existía)
insert into producto (activo, categoria, nombre, stock_estimado, unidad) values
(true, 'Aseo personal', 'Shampoo', 0, 'unidad'),
(true, 'Aseo personal', 'Acondicionador', 0, 'unidad'),
(true, 'Aseo personal', 'Jabón facial', 0, 'unidad'),
(true, 'Aseo personal', 'Cepillo de dientes', 0, 'unidad'),
(true, 'Aseo personal', 'Pasta dental', 0, 'unidad'),
(true, 'Aseo personal', 'Desodorante', 0, 'unidad'),
(true, 'Aseo personal', 'Afeitadora', 0, 'unidad'),
(true, 'Aseo personal', 'Toallas higiénicas de día', 0, 'paquete'),
(true, 'Aseo personal', 'Toallas higiénicas de noche', 0, 'paquete'),
(true, 'Aseo personal', 'Hisopos', 0, 'paquete')
on conflict (nombre) do nothing;

commit;

select categoria, count(*) from producto group by categoria order by categoria;
