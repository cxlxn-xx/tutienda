package ar.com.tienda.repository;
import ar.com.tienda.modelo.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TiendaRepository extends JpaRepository<Tienda, Long> {
    Optional<Tienda> findBySlug(String slug);
    List<Tienda> findByActivaTrueOrderByNombreAsc();
    boolean existsBySlug(String slug);
    Optional<Tienda> findByDuenoId(Long usuarioId);
}
