package com.techstore.service;

import com.techstore.dto.ProdutoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.Favorito;
import com.techstore.model.Produto;
import com.techstore.model.Usuario;
import com.techstore.repository.FavoritoRepository;
import com.techstore.repository.ProdutoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final UsuarioLogado usuarioLogado;
    private final FavoritoRepository favoritoRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        return favoritoRepository.findByUsuarioIdOrderByIdAsc(usuario.getId()).stream()
                .map(favorito -> ProdutoMapper.paraResponse(favorito.getProduto()))
                .toList();
    }

    /** Idempotente: favoritar duas vezes o mesmo produto não cria duplicata nem dá erro. */
    @Transactional
    public void adicionar(String email, Long produtoId) {
        Usuario usuario = usuarioLogado.buscar(email);
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto %d não encontrado.".formatted(produtoId)));

        if (!favoritoRepository.existsByUsuarioIdAndProdutoId(usuario.getId(), produtoId)) {
            Favorito favorito = new Favorito();
            favorito.setUsuario(usuario);
            favorito.setProduto(produto);
            favoritoRepository.save(favorito);
        }
    }

    /** Idempotente: remover quem não está favoritado também não dá erro. */
    @Transactional
    public void remover(String email, Long produtoId) {
        Usuario usuario = usuarioLogado.buscar(email);
        favoritoRepository.findByUsuarioIdAndProdutoId(usuario.getId(), produtoId)
                .ifPresent(favoritoRepository::delete);
    }
}
