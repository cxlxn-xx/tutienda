package ar.com.tienda.service;

import ar.com.tienda.modelo.Plan;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.repository.TiendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TiendaService {

    private final TiendaRepository tiendaRepository;

    public List<Tienda> listarActivas() {
        return tiendaRepository.findByActivaTrueOrderByNombreAsc();
    }

    public List<Tienda> listarTodas() {
        return tiendaRepository.findAll();
    }

    public Tienda porSlug(String slug) {
        return tiendaRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Tienda inexistente: " + slug));
    }

    public Tienda obtener(Long id) {
        return tiendaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tienda inexistente: " + id));
    }

    public Tienda porDueno(Long usuarioId) {
        return tiendaRepository.findByDuenoId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No tenés tienda asignada."));
    }

    public boolean slugDisponible(String slug) {
        return slug != null && !slug.isBlank() && !tiendaRepository.existsBySlug(slug);
    }

    public String generarSlug(String nombre) {
        String base = (nombre == null) ? "tienda" : nombre
                .toLowerCase()
                .replaceAll("[áàäâ]", "a")
                .replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i")
                .replaceAll("[óòöô]", "o")
                .replaceAll("[úùüû]", "u")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
        if (base.isBlank()) base = "tienda";
        String slug = base;
        int i = 1;
        while (tiendaRepository.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }
        return slug;
    }

    public Tienda crear(String slug, String nombre, String descripcion, String whatsapp, Usuario dueno) {
        if (!slugDisponible(slug)) {
            throw new IllegalArgumentException("El slug '" + slug + "' ya está en uso.");
        }
        Tienda t = new Tienda();
        t.setSlug(slug);
        t.setNombre(nombre);
        t.setDescripcion(descripcion);
        t.setWhatsapp(whatsapp);
        t.setDueno(dueno);
        t.setPlan(Plan.FREE);
        return tiendaRepository.save(t);
    }

    public Tienda guardar(Tienda tienda) {
        return tiendaRepository.save(tienda);
    }
    public java.util.Optional<Tienda> porDuenoOptional(Long usuarioId) {
        return tiendaRepository.findByDuenoId(usuarioId);
    }
}