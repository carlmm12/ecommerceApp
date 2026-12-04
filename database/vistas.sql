-- Reporte de productos activos

CREATE OR REPLACE VIEW vw_productos_activos AS
SELECT
    p.id,
    p.codigo,
    p.nombre,
    p.descripcion,
    p.categoria,
    p.precio,
    i.cantidad,
    p.fecha_creacion
FROM productos p
         INNER JOIN inventarios i
                    ON i.producto_id = p.id
WHERE p.activo = TRUE;


-- Reporte de los 5 productos mas vendidos

CREATE OR REPLACE VIEW vw_productos_mas_vendidos AS
SELECT
    p.id,
    p.codigo,
    p.nombre,
    p.categoria,
    SUM(d.cantidad) AS unidades_vendidas,
    SUM(d.cantidad * d.precio_unitario) AS valor_ventas
FROM productos p
         INNER JOIN detalle_ordenes d
                    ON d.producto_id = p.id
         INNER JOIN ordenes o
                    ON o.id = d.orden_id
WHERE o.estado = 'COMPLETADA'
GROUP BY
    p.id,
    p.codigo,
    p.nombre,
    p.categoria
ORDER BY unidades_vendidas DESC, p.id ASC
    LIMIT 5;

-- Reporte de los 5 clientes mas frecuentes

CREATE OR REPLACE VIEW vw_clientes_frecuentes AS
SELECT
    u.id,
    u.nombre,
    u.correo,
    COUNT(o.id) AS total_compras,
    SUM(o.total) AS total_gastado
FROM usuarios u
         INNER JOIN ordenes o
                    ON o.usuario_id = u.id
WHERE o.estado = 'COMPLETADA'
  AND u.rol = 'CLIENTE'
GROUP BY
    u.id,
    u.nombre,
    u.correo
ORDER BY total_compras DESC, u.id ASC
    LIMIT 5;