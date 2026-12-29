package com.techstore.service;

import com.techstore.dto.EnderecoRequest;
import com.techstore.dto.EnderecoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.Usuario;
import com.techstore.repository.EnderecoEntregaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnderecoService {

    private final UsuarioLogado usuarioLogado;
    private final EnderecoEntregaRepository repository;

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listar(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        return repository.findByUsuarioIdOrderByIdAsc(usuario.getId()).stream().map(this::paraResponse).toList();
    }

    @Transactional
    public EnderecoResponse criar(String email, EnderecoRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);
        EnderecoEntrega endereco = new EnderecoEntrega();
        endereco.setUsuario(usuario);
        preencher(endereco, request);
        return paraResponse(repository.save(endereco));
    }

    @Transactional
    public EnderecoResponse atualizar(String email, Long id, EnderecoRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);
        EnderecoEntrega endereco = buscarDoUsuario(id, usuario);
        preencher(endereco, request);
        return paraResponse(repository.save(endereco));
    }

    @Transactional
    public void excluir(String email, Long id) {
        Usuario usuario = usuarioLogado.buscar(email);
        EnderecoEntrega endereco = buscarDoUsuario(id, usuario);
        repository.delete(endereco);
        // Endereço já usado em um pedido não pode ser apagado: vira HTTP 409.
        repository.flush();
    }

    // Endereço de outro usuário recebe o mesmo 404 de um id que não existe:
    // assim a API não revela quais ids pertencem a outras pessoas.
    private EnderecoEntrega buscarDoUsuario(Long id, Usuario usuario) {
        return repository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço %d não encontrado.".formatted(id)));
    }

    private void preencher(EnderecoEntrega endereco, EnderecoRequest request) {
        endereco.setCep(request.cep());
        endereco.setCidade(request.cidade());
        endereco.setRua(request.rua());
        endereco.setNumero(request.numero());
        endereco.setComplemento(request.complemento());
        endereco.setBairro(request.bairro());
        endereco.setEstado(request.estado());
    }

    private EnderecoResponse paraResponse(EnderecoEntrega endereco) {
        return new EnderecoResponse(
                endereco.getId(),
                endereco.getCep(),
                endereco.getCidade(),
                endereco.getRua(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getEstado());
    }
}
