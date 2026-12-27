package com.techstore.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.techstore.controller.ProdutoController;
import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import com.techstore.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testa as regras de acesso de verdade, passando pelo filtro de segurança:
 * ler o catálogo é público, mas alterar exige ADMIN.
 */
@WebMvcTest(ProdutoController.class)
@Import({SecurityConfig.class, RespostaErroSeguranca.class, JwtService.class, UsuarioDetailsService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=segredo-de-teste-com-mais-de-trinta-e-dois-caracteres",
        "app.jwt.expiracao-minutos=60"
})
class SegurancaCatalogoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ProdutoService produtoService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String token(Papel papel) {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@techstore.com");
        usuario.setPapel(papel);
        return jwtService.gerarToken(usuario);
    }

    @Test
    void listarProdutosEhPublico() throws Exception {
        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk());
    }

    @Test
    void excluirSemTokenRetorna401() throws Exception {
        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void excluirComTokenInvalidoRetorna401() throws Exception {
        mockMvc.perform(delete("/api/produtos/1").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void excluirComoUserRetorna403() throws Exception {
        mockMvc.perform(delete("/api/produtos/1").header("Authorization", "Bearer " + token(Papel.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void excluirComoAdminRetorna204() throws Exception {
        mockMvc.perform(delete("/api/produtos/1").header("Authorization", "Bearer " + token(Papel.ADMIN)))
                .andExpect(status().isNoContent());
    }
}
