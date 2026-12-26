package com.techstore.service;

import com.techstore.dto.FormaPagamentoRequest;
import com.techstore.dto.FormaPagamentoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.FormaPagamento;
import com.techstore.repository.FormaPagamentoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FormaPagamentoService {

    private final FormaPagamentoRepository repository;

    @Transactional(readOnly = true)
    public List<FormaPagamentoResponse> listar() {
        return repository.findAll().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public FormaPagamentoResponse buscar(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public FormaPagamentoResponse criar(FormaPagamentoRequest request) {
        FormaPagamento forma = new FormaPagamento();
        forma.setNome(request.nome());
        return paraResponse(repository.save(forma));
    }

    @Transactional
    public FormaPagamentoResponse atualizar(Long id, FormaPagamentoRequest request) {
        FormaPagamento forma = buscarEntidade(id);
        forma.setNome(request.nome());
        return paraResponse(repository.save(forma));
    }

    @Transactional
    public void excluir(Long id) {
        FormaPagamento forma = buscarEntidade(id);
        repository.delete(forma);
        repository.flush();
    }

    private FormaPagamento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Forma de pagamento %d não encontrada.".formatted(id)));
    }

    private FormaPagamentoResponse paraResponse(FormaPagamento forma) {
        return new FormaPagamentoResponse(forma.getId(), forma.getNome());
    }
}
