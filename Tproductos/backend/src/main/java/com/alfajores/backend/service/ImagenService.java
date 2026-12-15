package com.alfajores.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class ImagenService {

    private static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final String CARPETA = "top-alfajor";

    // new Cloudinary() lee solo la variable de entorno CLOUDINARY_URL
    private final Cloudinary cloudinary = new Cloudinary();

    public String subir(MultipartFile archivo) throws IOException {
        if (System.getenv("CLOUDINARY_URL") == null || System.getenv("CLOUDINARY_URL").isBlank()) {
            throw new IllegalStateException("El servicio de imágenes no está configurado.");
        }

        validar(archivo);
        byte[] bytes = archivo.getBytes();
        validarFirma(bytes);

        Map<?, ?> resultado = cloudinary.uploader().upload(bytes, ObjectUtils.asMap(
                "folder", CARPETA,
                "resource_type", "image"
        ));

        String publicId = (String) resultado.get("public_id");

        // Devuelve la dirección de una versión achicada y liviana
        return cloudinary.url()
                .secure(true)
                .transformation(new Transformation()
                        .width(600).crop("limit")
                        .quality("auto").fetchFormat("auto"))
                .generate(publicId);
    }

    private void validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Elegí una imagen para subir.");
        }
        if (archivo.getSize() > TAMANO_MAXIMO_BYTES) {
            throw new IllegalArgumentException("La imagen supera el máximo de 5 MB.");
        }
        String tipo = archivo.getContentType();
        boolean tipoValido = "image/jpeg".equals(tipo)
                || "image/png".equals(tipo)
                || "image/webp".equals(tipo);
        if (!tipoValido) {
            throw new IllegalArgumentException("Formato no permitido. Usá JPG, PNG o WebP.");
        }
    }

    // El tipo declarado lo manda el cliente y puede mentir; acá se mira el contenido real.
    private void validarFirma(byte[] b) {
        boolean jpeg = b.length > 3
                && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        boolean png = b.length > 8
                && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
        boolean webp = b.length > 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
        if (!(jpeg || png || webp)) {
            throw new IllegalArgumentException("El archivo no parece una imagen válida.");
        }
    }
}