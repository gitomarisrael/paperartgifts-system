package com.paperartgifts.backend.shared;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    // Sube una imagen a Cloudinary y retorna la URL segura (HTTPS) donde quedó almacenada.
    // MultipartFile es el tipo que Spring usa para archivos enviados en formularios multipart.
    // La URL retornada es la que guardamos en la columna imagen_url de la tabla productos.
    public String uploadImage(MultipartFile file) throws IOException {

        // file.getBytes() convierte el archivo a un arreglo de bytes para enviarlo a Cloudinary
        // "folder" organiza las imágenes dentro de tu cuenta de Cloudinary
        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("folder", "paperartgifts/productos")
        );

        // Cloudinary retorna un Map con muchos datos (id, url, formato, tamaño, etc.)
        // "secure_url" es la URL en HTTPS — siempre preferimos HTTPS sobre "url" (HTTP)
        return (String) uploadResult.get("secure_url");
    }

    // Elimina una imagen de Cloudinary usando su public_id.
    // El public_id se extrae de la URL: paperartgifts/productos/nombre_archivo
    // Se llama cuando se edita un producto y se reemplaza la imagen anterior.
    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}
