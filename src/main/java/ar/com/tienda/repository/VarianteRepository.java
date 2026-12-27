package ar.com.tienda.repository;

import ar.com.tienda.modelo.Variante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VarianteRepository extends JpaRepository<Variante, Long> {
    @Query("""
        select v from Variante v
        where v.producto.id = :productoId
          and v.talle = :talle
          and v.color = :color
    """)
    Optional<Variante> findByProductoAndTalleAndColor(
            @Param("productoId") Long productoId,
            @Param("talle") String talle,
            @Param("color") String color);
}


