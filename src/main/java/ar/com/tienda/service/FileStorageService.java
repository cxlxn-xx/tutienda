package ar.com.tienda.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path root = Paths.get("uploads");
    private final Cloudinary cloudinary;
    private final boolean cloudinaryReady;

    public FileStorageService(ObjectProvider<Cloudinary> provider,
                              @Value("${cloudinary.cloud-name:}") String cloudName) {
        Cloudinary c = provider.getIfAvailable();
        this.cloudinary = c;
        this.cloudinaryReady = (c != null && cloudName != null && !cloudName.isBlank());
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear carpeta uploads", e);
        }
    }

    public String guardar(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.')).toLowerCase();
        }
        if (!ext.matches("\\.(png|jpg|jpeg|gif|webp)")) {
            throw new IllegalArgumentException("Formato de imagen no permitido.");
        }

        // 1) Si hay Cloudinary configurado, subir ahí
        if (cloudinaryReady) {
            try {
                Map<?, ?> res = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap("folder", "tutienda", "resource_type", "image"));
                Object secureUrl = res.get("secure_url");
                if (secureUrl != null) return secureUrl.toString();
                Object url = res.get("url");
                if (url != null) return url.toString();
                throw new RuntimeException("Cloudinary no devolvió URL");
            } catch (Exception e) {
                throw new RuntimeException("No se pudo subir la imagen a Cloudinary: " + e.getMessage(), e);
            }
        }

        // 2) Fallback local: /uploads/uuid.ext
        String nombre = UUID.randomUUID() + ext;
        try {
            Files.copy(file.getInputStream(), root.resolve(nombre),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la imagen", e);
        }
        return "/uploads/" + nombre;
    }
}