package com.techstore.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.techstore.controller.CarrinhoController;
import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import com.techstore.service.CarrinhoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** As rotas de /api/me exigem login: qualquer usuário autenticado entra, ninguém sem token. */
@WebMvcTest(CarrinhoController.class)
@Import({SecurityConfig.class, RespostaErroSeguranca.class, JwtService.class, UsuarioDetailsService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=segredo-de-teste-com-mais-de-trinta-e-dois-caracteres",
        "app.jwt.expiracao-minutos=60"
})
class SegurancaContaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CarrinhoService carrinhoService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String token(Papel papel) {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@techstore.com");
        usuario.setPapel(papel);
        return jwtService.gerarToken(usuario);
    }

    @Test
    void carrinhoSemTokenRetorna401() throws Exception {
        mockMvc.perform(get("/api/me/carrinho"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void carrinhoComTokenDeUsuarioComumRetorna200() throws Exception {
        mockMvc.perform(get("/api/me/carrinho").header("Authorization", "Bearer " + token(Papel.USER)))
                .andExpect(status().isOk());
    }
}
