package com.techstore.service;

import com.techstore.dto.CartaoRequest;
import com.techstore.dto.CartaoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CartaoSalvo;
import com.techstore.model.Usuario;
import com.techstore.repository.CartaoSalvoRepository;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartaoService {

    private final UsuarioLogado usuarioLogado;
    private final CartaoSalvoRepository repository;

    @Transactional(readOnly = true)
    public List<CartaoResponse> listar(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        return repository.findByUsuarioIdOrderByIdAsc(usuario.getId()).stream().map(this::paraResponse).toList();
    }

    @Transactional
    public CartaoResponse criar(String email, CartaoRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);

        // O cartão vale até o fim do mês de validade.
        YearMonth validade = YearMonth.of(request.validadeAno(), request.validadeMes());
        if (validade.isBefore(YearMonth.now())) {
            throw new RegraDeNegocioException("O cartão está vencido.");
        }

        CartaoSalvo cartao = new CartaoSalvo();
        cartao.setUsuario(usuario);
        cartao.setNomeTitular(request.nomeTitular());
        cartao.setBandeira(request.bandeira());
        cartao.setUltimosQuatro(request.ultimosQuatro());
        cartao.setValidadeMes(request.validadeMes());
        cartao.setValidadeAno(request.validadeAno());
        return paraResponse(repository.save(cartao));
    }

    @Transactional
    public void excluir(String email, Long id) {
        Usuario usuario = usuarioLogado.buscar(email);
        CartaoSalvo cartao = repository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cartão %d não encontrado.".formatted(id)));
        repository.delete(cartao);
    }

    private CartaoResponse paraResponse(CartaoSalvo cartao) {
        return new CartaoResponse(
                cartao.getId(),
                cartao.getNomeTitular(),
                cartao.getBandeira(),
                cartao.getUltimosQuatro(),
                cartao.getValidadeMes(),
                cartao.getValidadeAno());
    }
}
