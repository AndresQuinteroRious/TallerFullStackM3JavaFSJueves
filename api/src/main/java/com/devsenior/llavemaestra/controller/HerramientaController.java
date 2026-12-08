package com.devsenior.llavemaestra.controller;

import com.devsenior.llavemaestra.dto.EstadoHerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaResponse;
import com.devsenior.llavemaestra.model.Permiso;
import com.devsenior.llavemaestra.service.HerramientaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/herramientas")
public class HerramientaController {

    private final HerramientaService herramientaService;

    public HerramientaController(HerramientaService herramientaService) {
        this.herramientaService = herramientaService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('HERRAMIENTAS_VER')")
    public ResponseEntity<List<HerramientaResponse>> listar(Authentication authentication) {
        boolean puedeGestionar = authentication.getAuthorities().stream()
                .anyMatch(a -> Permiso.HERRAMIENTAS_GESTIONAR.name().equals(a.getAuthority()));
        return ResponseEntity.ok(herramientaService.listar(puedeGestionar));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_VER')")
    public ResponseEntity<HerramientaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(herramientaService.obtenerPorId(id));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    public ResponseEntity<HerramientaResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody EstadoHerramientaRequest request
    ) {
        return ResponseEntity.ok(herramientaService.cambiarEstado(id, request.activa()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    public ResponseEntity<HerramientaResponse> crear(@Valid @RequestBody HerramientaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(herramientaService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    public ResponseEntity<HerramientaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HerramientaRequest request
    ) {
        return ResponseEntity.ok(herramientaService.actualizar(id, request));
    }
}
