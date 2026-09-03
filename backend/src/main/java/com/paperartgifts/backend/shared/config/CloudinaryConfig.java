package com.paperartgifts.backend.shared.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    // Lee la URL de Cloudinary desde application.properties
    // Formato: cloudinary://api_key:api_secret@cloud_name
    // En dev usa el fallback definido en application.properties (no sube imágenes reales)
    // En prod Railway inyecta la variable de entorno CLOUDINARY_URL con las credenciales reales
    @Value("${cloudinary.url}")
    private String cloudinaryUrl;

    // @Bean registra el objeto Cloudinary en el contexto de Spring para que
    // CloudinaryService pueda inyectarlo con @Autowired o por constructor
    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(cloudinaryUrl);
    }
}
