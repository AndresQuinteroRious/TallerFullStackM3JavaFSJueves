package com.devsenior.llavemaestra.service;

import com.devsenior.llavemaestra.dto.HerramientaResponse;
import com.devsenior.llavemaestra.exception.RecursoNoEncontradoException;
import com.devsenior.llavemaestra.model.Herramienta;
import com.devsenior.llavemaestra.repository.HerramientaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HerramientaService {

    private final HerramientaRepository herramientaRepository;

    public HerramientaService(HerramientaRepository herramientaRepository) {
        this.herramientaRepository = herramientaRepository;
    }

    public List<HerramientaResponse> listar(boolean incluirInactivas) {
        List<Herramienta> lista = incluirInactivas
                ? herramientaRepository.findAllByOrderByIdAsc()
                : herramientaRepository.findByActivaTrueOrderByIdAsc();
        return lista.stream().map(HerramientaResponse::from).toList();
    }

    public HerramientaResponse obtenerPorId(Long id) {
        Herramienta herramienta = herramientaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Herramienta no encontrada"));
        return HerramientaResponse.from(herramienta);
    }

    public HerramientaResponse cambiarEstado(Long id, boolean activa) {
        Herramienta herramienta = herramientaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Herramienta no encontrada"));
        herramienta.setActiva(activa);
        return HerramientaResponse.from(herramientaRepository.save(herramienta));
    }
}
