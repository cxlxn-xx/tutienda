package ar.com.tienda.controller;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleNotFound(IllegalArgumentException ex, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, HttpServletRequest req, Model model) {
        log.error("Error procesando {} {}: {}", req.getMethod(), req.getRequestURI(),
                ex.getMessage(), ex);
        model.addAttribute("status", 500);
        model.addAttribute("message", "Ocurrió un error inesperado.");
        return "error";
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public String handleFileSize(org.springframework.web.multipart.MaxUploadSizeExceededException ex, Model model) {
        model.addAttribute("status", 500);
        model.addAttribute("message", "El archivo es demasiado grande. Máximo 5 MB.");
        return "error/500";
    }
}
