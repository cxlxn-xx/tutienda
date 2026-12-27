package ar.com.tienda.datos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistroVendedorForm {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Email(message = "Email inválido")
    @NotBlank(message = "El email es obligatorio")
    private String email;

    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    @NotBlank(message = "El nombre de la tienda es obligatorio")
    private String nombreTienda;

    @NotBlank(message = "El slug es obligatorio")
    @Pattern(regexp = "^[a-z0-9-]+$",
            message = "Solo minúsculas, números y guiones (sin espacios)")
    private String slug;

    @Size(max = 500)
    private String descripcion;

    @Size(max = 30)
    private String whatsapp;
}