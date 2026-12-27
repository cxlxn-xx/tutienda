package ar.com.tienda.datos;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatosEnvio {
    private String nombreCompleto;
    private String telefono;
    private String emailContacto;
    private String provincia;
    private String ciudad;
    private String codigoPostal;
    private String direccionEnvio;
    private String notasEnvio;
}