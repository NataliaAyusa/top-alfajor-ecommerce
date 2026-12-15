package com.alfajores.backend.service;

import com.alfajores.backend.dto.ItemCompraDTO;
import com.alfajores.backend.model.Alfajor;
import com.alfajores.backend.model.DetalleVenta;
import com.alfajores.backend.model.Venta;
import com.alfajores.backend.repository.AlfajorRepository;
import com.alfajores.backend.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private AlfajorRepository alfajorRepository;

    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    @Transactional
    public Venta registrarVenta(List<ItemCompraDTO> itemsDto) {
        if (itemsDto == null || itemsDto.isEmpty()) {
            throw new RuntimeException("El carrito está vacío.");
        }

        Venta nuevaVenta = new Venta();
        double totalCalculado = 0.0;
        List<DetalleVenta> detalles = new ArrayList<>();

        for (ItemCompraDTO itemDto : itemsDto) {
            if (itemDto.getCantidad() == null || itemDto.getCantidad() <= 0) {
                throw new RuntimeException("La cantidad debe ser mayor a cero.");
            }

            Alfajor alfajor = alfajorRepository.findById(itemDto.getAlfajorId())
                    .orElseThrow(() -> new RuntimeException("Alfajor no encontrado (ID: " + itemDto.getAlfajorId() + ")"));

            if (alfajor.getStock() < itemDto.getCantidad()) {
                throw new RuntimeException("No hay stock suficiente para: " + alfajor.getNombre());
            }

            alfajor.setStock(alfajor.getStock() - itemDto.getCantidad());
            alfajorRepository.save(alfajor);

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(nuevaVenta);
            detalle.setAlfajor(alfajor);
            detalle.setCantidad(itemDto.getCantidad());
            detalle.setPrecioUnitario(alfajor.getPrecio());

            detalles.add(detalle);
            totalCalculado += alfajor.getPrecio() * itemDto.getCantidad();
        }

        nuevaVenta.setTotalCompra(totalCalculado);
        nuevaVenta.setFecha(LocalDateTime.now());
        nuevaVenta.setDetalles(detalles);

        return ventaRepository.save(nuevaVenta);
    }
}