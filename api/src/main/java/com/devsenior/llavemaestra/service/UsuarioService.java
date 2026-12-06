package com.devsenior.llavemaestra.service;

import com.devsenior.llavemaestra.dto.UsuarioResponse;
import com.devsenior.llavemaestra.exception.RecursoNoEncontradoException;
import com.devsenior.llavemaestra.exception.ReglaNegocioException;
import com.devsenior.llavemaestra.model.Usuario;
import com.devsenior.llavemaestra.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByIdAsc().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse cambiarEstado(Long id, boolean activo, String emailActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (!activo && usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new ReglaNegocioException("No puedes bloquear tu propia cuenta");
        }

        usuario.setActivo(activo);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
