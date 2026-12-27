package ar.com.tienda.repository;

import ar.com.tienda.modelo.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Query(value =     """
        select p from Producto p
        where lower(p.nombre) like lower(concat('%', :q, '%'))
          and (:categoriaId is null or p.categoria.id = :categoriaId)
          and (:talle is null or exists (
                select 1 from Variante v where v.producto = p
                  and v.talle = :talle and v.stock > 0))
        order by p.nombre
    """, countQuery = """
        select count(p) from Producto p
        where lower(p.nombre) like lower(concat('%', :q, '%'))
          and (:categoriaId is null or p.categoria.id = :categoriaId)
          and (:talle is null or exists (
                select 1 from Variante v where v.producto = p
                  and v.talle = :talle and v.stock > 0))
    """)
    Page<Producto> buscar(@Param("q") String q,
                          @Param("categoriaId") Long categoriaId,
                          @Param("talle") String talle,
                          Pageable pageable);

    @Query("select distinct v.talle from Variante v where v.stock > 0 order by v.talle")
    List<String> tallesDisponibles();

    List<Producto> findTop8ByOrderByIdDesc();
    @Query(value = """
    select p from Producto p
    where p.tienda.id = :tiendaId
      and lower(p.nombre) like lower(concat('%', :q, '%'))
      and (:categoriaId is null or p.categoria.id = :categoriaId)
      and (:talle is null or exists (
            select 1 from Variante v where v.producto = p
              and v.talle = :talle and v.stock > 0))
    order by p.nombre
""", countQuery = """
    select count(p) from Producto p
    where p.tienda.id = :tiendaId
      and lower(p.nombre) like lower(concat('%', :q, '%'))
      and (:categoriaId is null or p.categoria.id = :categoriaId)
      and (:talle is null or exists (
            select 1 from Variante v where v.producto = p
              and v.talle = :talle and v.stock > 0))
""")
    Page<Producto> buscarEnTienda(@Param("tiendaId") Long tiendaId,
                                  @Param("q") String q,
                                  @Param("categoriaId") Long categoriaId,
                                  @Param("talle") String talle,
                                  Pageable pageable);

    List<Producto> findByTiendaIdOrderByIdDesc(Long tiendaId);

    List<Producto> findByTiendaId(Long tiendaId);

    @Query("select distinct v.talle from Variante v where v.stock > 0 and v.producto.tienda.id = :tiendaId order by v.talle")
    List<String> tallesDisponiblesDeTienda(@Param("tiendaId") Long tiendaId);
}
