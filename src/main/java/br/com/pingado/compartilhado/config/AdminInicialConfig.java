package br.com.pingado.compartilhado.config;

import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Cria o primeiro administrador ao subir a aplicação, se ainda não existir nenhum ADMIN.
 *
 * <p>Por que aqui e não no script SQL? Porque a senha precisa ser criptografada com BCrypt,
 * e assim ela vem de variável de ambiente ({@code PINGADO_ADMIN_EMAIL} / {@code PINGADO_ADMIN_SENHA})
 * em vez de ficar escrita no repositório.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInicialConfig implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PingadoProperties propriedades;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        PingadoProperties.Admin admin = propriedades.admin();
        if (admin == null || !StringUtils.hasText(admin.email()) || !StringUtils.hasText(admin.senha())) {
            return;
        }
        if (usuarioRepository.existsByPerfil(Perfil.ADMIN)) {
            return;
        }
        String email = admin.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            log.warn("Já existe um usuário com o e-mail {}, mas ele não é ADMIN. Admin inicial não criado.", email);
            return;
        }
        usuarioRepository.save(new Usuario(admin.nome(), email, passwordEncoder.encode(admin.senha()), null, Perfil.ADMIN));
        log.info("Administrador inicial criado: {}", email);
    }
}
