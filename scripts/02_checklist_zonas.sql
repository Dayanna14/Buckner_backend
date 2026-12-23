-- Checklist de limpieza de cada zona (sacado de los videos de Dayana, 23/12/2026)
-- Se puede correr más de una vez: solo agrega lo que falta y deja todos los puntos como obligatorios.
-- Todos los puntos son obligatorios.
begin;

-- Lavandería
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Desempolvar toda la lavandería (repisas y superficies)', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Desempolvar toda la lavandería (repisas y superficies)');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Recoger la ropa suelta y ponerla en las tinas', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Recoger la ropa suelta y ponerla en las tinas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la lavadora por dentro y por fuera, y sacarle la pelusa', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la lavadora por dentro y por fuera, y sacarle la pelusa');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Ordenar y limpiar las tinas', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Ordenar y limpiar las tinas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Ordenar y limpiar el lavadero', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Ordenar y limpiar el lavadero');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Ordenar el tendal según la lista de lavado', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Ordenar el tendal según la lista de lavado');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Barrer y trapear el piso', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Barrer y trapear el piso');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Vaciar el tacho de basura', true, z.id_zona from zona z
where z.nombre = 'Lavandería' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Vaciar el tacho de basura');

-- Escalera y baño
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Escalera: limpiar la barandilla de los 3 pisos', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Escalera: limpiar la barandilla de los 3 pisos');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Escalera: barrer, trapear y pulir los escalones de madera', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Escalera: barrer, trapear y pulir los escalones de madera');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Escalera: limpiar los zócalos y rincones', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Escalera: limpiar los zócalos y rincones');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpiar el espejo', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpiar el espejo');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpiar el lavabo y el caño', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpiar el lavabo y el caño');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpiar el inodoro por dentro y por fuera', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpiar el inodoro por dentro y por fuera');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: vaciar y limpiar el tacho de basura', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: vaciar y limpiar el tacho de basura');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: reponer el papel higiénico', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: reponer el papel higiénico');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpiar la ventana', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpiar la ventana');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpiar el aromatizante y reponerlo si se acabó', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpiar el aromatizante y reponerlo si se acabó');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: limpieza general de repisas y muebles', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: limpieza general de repisas y muebles');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Baño: barrer y trapear el piso', true, z.id_zona from zona z
where z.nombre = 'Escalera y baño' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Baño: barrer y trapear el piso');

-- Ventanas
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar las 5 ventanas por dentro y por fuera', true, z.id_zona from zona z
where z.nombre = 'Ventanas' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar las 5 ventanas por dentro y por fuera');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la mampara', true, z.id_zona from zona z
where z.nombre = 'Ventanas' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la mampara');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar los marcos y los rieles', true, z.id_zona from zona z
where z.nombre = 'Ventanas' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar los marcos y los rieles');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Sacudir y acomodar las cortinas', true, z.id_zona from zona z
where z.nombre = 'Ventanas' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Sacudir y acomodar las cortinas');

-- Oficina
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el escritorio y los muebles', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el escritorio y los muebles');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar los cuadros y el periódico mural', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar los cuadros y el periódico mural');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Desempolvar el sillón', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Desempolvar el sillón');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el estante de libros', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el estante de libros');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar las computadoras y las máquinas', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar las computadoras y las máquinas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Barrer y trapear el piso', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Barrer y trapear el piso');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Pulir el piso de madera, con cuidado', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Pulir el piso de madera, con cuidado');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Vaciar el tacho de basura', true, z.id_zona from zona z
where z.nombre = 'Oficina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Vaciar el tacho de basura');

-- Sala y comedor
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la tele y su mueble, sin dejar objetos dentro', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la tele y su mueble, sin dejar objetos dentro');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la mesa de centro y las mesitas', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la mesa de centro y las mesitas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar los sillones y acomodar sus fundas y las de las almohadas', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar los sillones y acomodar sus fundas y las de las almohadas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el cuadro y el espejo', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el cuadro y el espejo');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la impresora y el parlante', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la impresora y el parlante');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Lavar las fundas de las sillas del comedor', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Lavar las fundas de las sillas del comedor');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar o lavar el mantel', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar o lavar el mantel');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Barrer, trapear y pulir el piso de madera', true, z.id_zona from zona z
where z.nombre = 'Sala y comedor' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Barrer, trapear y pulir el piso de madera');

-- Patio interno y externo
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio interno: limpiar las sillas de plástico y echarles el spray de mantenimiento', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio interno: limpiar las sillas de plástico y echarles el spray de mantenimiento');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio interno: sacar la mala hierba del jardín', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio interno: sacar la mala hierba del jardín');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio interno: cuidar y regar las plantas', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio interno: cuidar y regar las plantas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio interno: barrer y trapear o baldear el piso', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio interno: barrer y trapear o baldear el piso');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: hacer jardinería en las plantas', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: hacer jardinería en las plantas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: desempolvar las sillas, la bicicleta, las puertas y el portón', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: desempolvar las sillas, la bicicleta, las puertas y el portón');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: echar el líquido especial para madera', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: echar el líquido especial para madera');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: lavar las escobas, los recogedores y los baldes', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: lavar las escobas, los recogedores y los baldes');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: sacar la basura de reciclaje', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: sacar la basura de reciclaje');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: barrer, baldear y trapear el piso, y dejarlo seco', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: barrer, baldear y trapear el piso, y dejarlo seco');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: limpiar la puerta de reja de la entrada', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: limpiar la puerta de reja de la entrada');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Patio externo: barrer la vereda de afuera', true, z.id_zona from zona z
where z.nombre = 'Patio interno y externo' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Patio externo: barrer la vereda de afuera');

-- Cocina
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el mueble del microondas y todos los artefactos', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el mueble del microondas y todos los artefactos');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar y ordenar los cajones', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar y ordenar los cajones');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Mover el mueble y limpiar detrás', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Mover el mueble y limpiar detrás');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar la refrigeradora por dentro, con todo lo que tiene', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar la refrigeradora por dentro, con todo lo que tiene');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar detrás de la refrigeradora', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar detrás de la refrigeradora');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Ordenar y limpiar el almacén de abajo', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Ordenar y limpiar el almacén de abajo');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Lavar los cucharones y utensilios de los cajones', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Lavar los cucharones y utensilios de los cajones');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Reposteros: sacar todo, limpiar y quitar la grasa, puertas de vidrio sin rastros', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Reposteros: sacar todo, limpiar y quitar la grasa, puertas de vidrio sin rastros');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Quitar la grasa a los frascos de condimentos y a sus tapas', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Quitar la grasa a los frascos de condimentos y a sus tapas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Quitar la grasa de la cocina y las hornillas', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Quitar la grasa de la cocina y las hornillas');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el horno y las sartenes de abajo', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el horno y las sartenes de abajo');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Quitar la grasa a la arrocera', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Quitar la grasa a la arrocera');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Ordenar y limpiar el mueble de las ollas y fuentes', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Ordenar y limpiar el mueble de las ollas y fuentes');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Dejar el lavadero limpio, sin platos ni objetos', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Dejar el lavadero limpio, sin platos ni objetos');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Limpiar el verdulero', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Limpiar el verdulero');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Barrer y trapear el piso, sacando lo que está pegado', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Barrer y trapear el piso, sacando lo que está pegado');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Quitar la grasa de las mayólicas y la pared de la cocina', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Quitar la grasa de las mayólicas y la pared de la cocina');
insert into item_revision_zona (activo, descripcion, obligatorio, id_zona)
select true, 'Vaciar y limpiar el tacho de basura', true, z.id_zona from zona z
where z.nombre = 'Cocina' and not exists (select 1 from item_revision_zona i where i.id_zona = z.id_zona and i.descripcion = 'Vaciar y limpiar el tacho de basura');

update item_revision_zona set obligatorio = true where obligatorio = false;

commit;
