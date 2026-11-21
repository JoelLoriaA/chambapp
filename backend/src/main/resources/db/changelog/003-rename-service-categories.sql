-- Rename the applied category schema to the project conventions.
ALTER TABLE categoria_servicio RENAME TO service_categories;

ALTER TABLE service_categories RENAME COLUMN nombre TO name;
ALTER TABLE service_categories RENAME COLUMN tarifa_minima TO min_fee;
ALTER TABLE service_categories RENAME COLUMN tarifa_maxima TO max_fee;
ALTER TABLE service_categories RENAME COLUMN porcentaje_comision TO commission_percentage;
ALTER TABLE service_categories RENAME COLUMN activa TO active;

ALTER TABLE service_categories RENAME CONSTRAINT pk_categoria_servicio TO pk_service_categories;
ALTER TABLE service_categories RENAME CONSTRAINT uq_categoria_servicio_nombre TO uq_service_categories_name;
ALTER TABLE service_categories RENAME CONSTRAINT ck_categoria_servicio_tarifa_minima TO ck_service_categories_min_fee;
ALTER TABLE service_categories RENAME CONSTRAINT ck_categoria_servicio_rango_tarifa TO ck_service_categories_fee_range;
ALTER TABLE service_categories RENAME CONSTRAINT ck_categoria_servicio_porcentaje_comision TO ck_service_categories_commission_percentage;
