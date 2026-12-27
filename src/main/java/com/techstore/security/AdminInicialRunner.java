package com.techstore.security;

import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro ADMIN ao iniciar, usando as variáveis ADMIN_EMAIL e ADMIN_SENHA.
 * Assim nenhuma senha de administrador fica escrita no código ou no GitHub.
 */
@Component
@RequiredArgsConstructor
public class AdminInicialRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicialRunner.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.senha:}")
    private String adminSenha;

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail.isBlank() || adminSenha.isBlank()) {
            log.info("Admin inicial não configurado (defina ADMIN_EMAIL e ADMIN_SENHA para criá-lo).");
            return;
        }
        if (adminSenha.length() < 8) {
            log.warn("ADMIN_SENHA precisa ter pelo menos 8 caracteres. Admin não criado.");
            return;
        }

        String email = adminEmail.trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            log.info("Admin inicial já existe: {}", email);
            return;
        }

        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setEmail(email);
        admin.setSenha(passwordEncoder.encode(adminSenha));
        admin.setPapel(Papel.ADMIN);
        // A tabela exige estes campos; para a conta técnica de admin usamos valores fixos.
        admin.setCpf("000.000.000-00");
        admin.setDataNascimento(LocalDate.of(2000, 1, 1));
        admin.setTelefone("0000000000");
        usuarioRepository.save(admin);

        log.info("Admin inicial criado: {}", email);
    }
}
