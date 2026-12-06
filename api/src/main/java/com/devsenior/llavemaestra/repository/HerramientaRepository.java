package com.devsenior.llavemaestra.repository;

import com.devsenior.llavemaestra.model.Herramienta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HerramientaRepository extends JpaRepository<Herramienta, Long> {

    List<Herramienta> findByActivaTrueOrderByIdAsc();

    List<Herramienta> findAllByOrderByIdAsc();
}
