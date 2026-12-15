package com.alfajores.backend.service;

import com.alfajores.backend.model.Alfajor;
import com.alfajores.backend.repository.AlfajorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlfajorService {

    private static final String REGEX_TIPO_VALIDO = "^[\\p{L}\\s-]+$";

    @Autowired
    private AlfajorRepository alfajorRepository;

    public List<Alfajor> obtenerTodos() {
        return alfajorRepository.findAll();
    }

    public Alfajor buscarPorId(Long id) {
        return alfajorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("El alfajor con ID " + id + " no fue encontrado."));
    }

    public Alfajor guardarAlfajor(Alfajor alfajor) {
        validarDatos(alfajor);
        return alfajorRepository.save(alfajor);
    }

    public Alfajor actualizarAlfajor(Long id, Alfajor datosActualizados) {
        validarDatos(datosActualizados);
        Alfajor existente = buscarPorId(id);

        existente.setNombre(datosActualizados.getNombre());
        existente.setPrecio(datosActualizados.getPrecio());
        existente.setStock(datosActualizados.getStock());
        existente.setPesoGramos(datosActualizados.getPesoGramos());
        existente.setImagen(datosActualizados.getImagen());
        existente.setTipo(datosActualizados.getTipo());
        existente.setCategoria(datosActualizados.getCategoria());
        existente.setMarca(datosActualizados.getMarca());

        return alfajorRepository.save(existente);
    }

    public void eliminarAlfajor(Long id) {
        Alfajor alfajor = buscarPorId(id);
        alfajorRepository.delete(alfajor);
    }

    private void validarDatos(Alfajor alfajor) {
        if (alfajor == null) {
            throw new RuntimeException("Los datos del alfajor son obligatorios.");
        }
        if (alfajor.getPrecio() == null || alfajor.getPrecio() <= 0) {
            throw new RuntimeException("El precio del alfajor debe ser mayor a cero.");
        }
        if (alfajor.getStock() == null || alfajor.getStock() < 0) {
            throw new RuntimeException("El stock no puede ser negativo.");
        }
        if (alfajor.getPesoGramos() != null && alfajor.getPesoGramos() <= 0) {
            throw new RuntimeException("El peso en gramos debe ser mayor a cero.");
        }
        if (alfajor.getImagen() != null) {
            String imagenLimpia = alfajor.getImagen().trim();
            alfajor.setImagen(imagenLimpia.isEmpty() ? null : imagenLimpia);
        }
        if (alfajor.getTipo() != null) {
            String tipoLimpio = alfajor.getTipo().trim();
            if (tipoLimpio.isEmpty()) {
                throw new RuntimeException("El campo 'tipo' no puede estar vacío.");
            }
            if (tipoLimpio.matches(".*\\d.*") || !tipoLimpio.matches(REGEX_TIPO_VALIDO)) {
                throw new RuntimeException("El campo 'tipo' no puede contener números ni caracteres inválidos.");
            }
            alfajor.setTipo(tipoLimpio);
        }
    }
}