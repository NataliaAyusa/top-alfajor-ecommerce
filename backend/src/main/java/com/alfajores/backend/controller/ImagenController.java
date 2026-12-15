package com.alfajores.backend.controller;

import com.alfajores.backend.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/imagenes")
public class ImagenController {

    @Autowired
    private ImagenService imagenService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subir(@RequestParam("archivo") MultipartFile archivo) {
        try {
            String url = imagenService.subir(archivo);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            // El archivo no cumple las reglas (tamaño, formato, contenido)
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (IllegalStateException e) {
            // Falta configurar Cloudinary
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", e.getMessage()));
        } catch (Exception e) {
            // Falló la comunicación con Cloudinary
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("mensaje", "No se pudo subir la imagen. Probá de nuevo."));
        }
    }
}