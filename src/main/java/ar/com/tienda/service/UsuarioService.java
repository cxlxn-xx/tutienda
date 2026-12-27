package ar.com.tienda.service;

import ar.com.tienda.config.CustomLoginFailureHandler;
import ar.com.tienda.modelo.Rol;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    public static final String TERMINOS_VERSION = "v1.0-2025";
    private final NotificacionService notificacion;
    private final RateLimitService rateLimitService;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (rateLimitService.isLoginBlocked(email)) {
            throw new UsernameNotFoundException("Demasiados intentos. Probá en unos minutos.");
        }
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
        return User.builder()
                .username(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRol().name())
                .build();
    }

    public Usuario registrar(String nombre, String email, String password) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email.toLowerCase().trim());
        u.setPassword(passwordEncoder.encode(password));
        u.setRol(Rol.CLIENTE);
        u.setTerminosVersion(TERMINOS_VERSION);
        u.setTerminosFecha(LocalDateTime.now());
        Usuario saved = usuarioRepository.save(u);
        notificacion.bienvenida(saved);
        return saved;
    }

    public Optional<Usuario> porEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
    private final TiendaService tiendaService; // agregar como campo

    @Transactional
    public Usuario registrarVendedor(String nombre, String email, String password,
                                     String slug, String nombreTienda, String descripcion,
                                     String whatsapp) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El email ya está registrado.");
        }
        if (!tiendaService.slugDisponible(slug)) {
            throw new IllegalArgumentException("El slug ya está en uso.");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email.toLowerCase().trim());
        u.setPassword(passwordEncoder.encode(password));
        u.setRol(Rol.VENDEDOR);
        u = usuarioRepository.save(u);
        tiendaService.crear(slug, nombreTienda, descripcion, whatsapp, u);
        notificacion.bienvenida(u);
        return u;
    }
    public long countVendedores() {
        return usuarioRepository.countByRol(Rol.VENDEDOR);
    }
}
