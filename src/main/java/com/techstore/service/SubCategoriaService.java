package com.techstore.service;

import com.techstore.dto.SubCategoriaRequest;
import com.techstore.dto.SubCategoriaResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.SubCategoria;
import com.techstore.repository.SubCategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubCategoriaService {

    private final SubCategoriaRepository repository;

    @Transactional(readOnly = true)
    public List<SubCategoriaResponse> listar() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public SubCategoriaResponse buscar(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public SubCategoriaResponse criar(SubCategoriaRequest request) {
        SubCategoria subCategoria = new SubCategoria();
        subCategoria.setNome(request.nome());
        subCategoria.setDescricao(request.descricao());
        return paraResponse(repository.save(subCategoria));
    }

    @Transactional
    public SubCategoriaResponse atualizar(Long id, SubCategoriaRequest request) {
        SubCategoria subCategoria = buscarEntidade(id);
        subCategoria.setNome(request.nome());
        subCategoria.setDescricao(request.descricao());
        return paraResponse(repository.save(subCategoria));
    }

    @Transactional
    public void excluir(Long id) {
        SubCategoria subCategoria = buscarEntidade(id);
        repository.delete(subCategoria);
        repository.flush();
    }

    private SubCategoria buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Subcategoria %d não encontrada.".formatted(id)));
    }

    private SubCategoriaResponse paraResponse(SubCategoria subCategoria) {
        return new SubCategoriaResponse(subCategoria.getId(), subCategoria.getNome(), subCategoria.getDescricao());
    }
}
