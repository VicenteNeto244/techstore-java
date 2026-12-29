package com.techstore.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.techstore.controller.DashboardController;
import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import com.techstore.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** O painel do administrador: sem login 401, usuário comum 403, somente ADMIN entra. */
@WebMvcTest(DashboardController.class)
@Import({SecurityConfig.class, RespostaErroSeguranca.class, JwtService.class, UsuarioDetailsService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=segredo-de-teste-com-mais-de-trinta-e-dois-caracteres",
        "app.jwt.expiracao-minutos=60"
})
class SegurancaAdminTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String token(Papel papel) {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@techstore.com");
        usuario.setPapel(papel);
        return jwtService.gerarToken(usuario);
    }

    @Test
    void dashboardSemTokenRetorna401() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dashboardComoUserRetorna403() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token(Papel.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void dashboardComoAdminRetorna200() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token(Papel.ADMIN)))
                .andExpect(status().isOk());
    }
}
