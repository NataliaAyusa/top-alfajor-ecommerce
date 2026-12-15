package com.alfajores.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alfajores.backend.model.Alfajor;

@Repository
public interface AlfajorRepository extends JpaRepository<Alfajor, Long> {

    // Trae alfajores + marca + categoría en UNA sola consulta
    @Override
    @EntityGraph(attributePaths = {"marca", "categoria"})
    List<Alfajor> findAll();
}