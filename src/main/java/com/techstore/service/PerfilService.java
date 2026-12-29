package com.techstore.service;

import com.techstore.dto.AlterarSenhaRequest;
import com.techstore.dto.PerfilRequest;
import com.techstore.dto.PerfilResponse;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioLogado usuarioLogado;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PerfilResponse buscar(String email) {
        return paraResponse(usuarioLogado.buscar(email));
    }

    @Transactional
    public PerfilResponse atualizar(String email, PerfilRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);
        usuario.setNome(request.nome());
        usuario.setTelefone(request.telefone());
        usuario.setGenero(request.genero());
        usuario.setDataNascimento(request.dataNascimento());
        return paraResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void alterarSenha(String email, AlterarSenhaRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);

        // Exigir a senha atual protege a conta caso alguém use um token roubado.
        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenha())) {
            throw new RegraDeNegocioException("A senha atual está incorreta.");
        }

        usuario.setSenha(passwordEncoder.encode(request.novaSenha()));
        usuarioRepository.save(usuario);
    }

    private PerfilResponse paraResponse(Usuario usuario) {
        return new PerfilResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.getDataNascimento(),
                usuario.getTelefone(),
                usuario.getGenero(),
                usuario.getPapel());
    }
}
