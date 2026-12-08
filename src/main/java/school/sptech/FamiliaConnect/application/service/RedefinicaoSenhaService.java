package school.sptech.FamiliaConnect.application.service;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import school.sptech.FamiliaConnect.application.ports.in.RedefinicaoSenhaUseCase;
import school.sptech.FamiliaConnect.application.ports.out.RedefinicaoSenhaPortOut;
import school.sptech.FamiliaConnect.domain.entity.Funcionario;
import school.sptech.FamiliaConnect.domain.exception.TokenRedefinicaoInvalidoException;
import school.sptech.FamiliaConnect.infraestructure.persistence.repository.FuncionarioRepository;
import school.sptech.FamiliaConnect.infraestructure.producer.dto.RedefinicaoSenhaMensagemDto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RedefinicaoSenhaService implements RedefinicaoSenhaUseCase {

    private static final Logger log = LoggerFactory.getLogger(RedefinicaoSenhaService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String MSG_TOKEN_INVALIDO = "Token de redefinição de senha inválido ou expirado";

    private final FuncionarioRepository funcionarioRepository;
    private final RedefinicaoSenhaPortOut redefinicaoSenhaPortOut;
    private final RedisService redisService;
    private final PasswordEncoder passwordEncoder;
    private final String urlRedefinicao;
    private final long expiracaoMinutos;

    public RedefinicaoSenhaService(FuncionarioRepository funcionarioRepository,
                                   RedefinicaoSenhaPortOut redefinicaoSenhaPortOut,
                                   RedisService redisService,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.reset-senha.url-front}") String urlRedefinicao,
                                   @Value("${app.reset-senha.expiracao-minutos}") long expiracaoMinutos) {
        this.funcionarioRepository = funcionarioRepository;
        this.redefinicaoSenhaPortOut = redefinicaoSenhaPortOut;
        this.redisService = redisService;
        this.passwordEncoder = passwordEncoder;
        this.urlRedefinicao = urlRedefinicao;
        this.expiracaoMinutos = expiracaoMinutos;
    }

    // Sempre retorna sem erro, exista ou não o e-mail: o endpoint responde igual nos dois casos
    // para não revelar quais e-mails estão cadastrados (user enumeration).
    @Override
    public void solicitarRedefinicao(String email) {
        if (email == null || email.isBlank()) {
            return;
        }

        // Só bloqueia quem foi explicitamente desativado (ativo = false).
        Optional<Funcionario> funcionarioOpt = funcionarioRepository.findByEmail(email.trim().toLowerCase())
                .filter(funcionario -> !Boolean.FALSE.equals(funcionario.getAtivo()));

        if (funcionarioOpt.isEmpty()) {
            log.info("[solicitarRedefinicao] Nenhum funcionário ativo encontrado para o e-mail informado");
            return;
        }

        Funcionario funcionario = funcionarioOpt.get();

        String token = gerarToken();
        redisService.salvarTokenRedefinicaoSenha(hash(token), funcionario.getId(), Duration.ofMinutes(expiracaoMinutos));

        String link = urlRedefinicao + (urlRedefinicao.contains("?") ? "&" : "?") + "token=" + token;
        RedefinicaoSenhaMensagemDto mensagem = new RedefinicaoSenhaMensagemDto(
                funcionario.getNome(),
                funcionario.getEmail(),
                link,
                expiracaoMinutos);

        try {
            redefinicaoSenhaPortOut.enviar(mensagem);
        } catch (RuntimeException e) {
            // Não propaga: um erro 500 só para e-mails existentes também revelaria quais e-mails estão cadastrados.
            log.error("[solicitarRedefinicao] Falha ao publicar a mensagem de redefinição de senha no RabbitMQ", e);
        }
    }

    @Override
    @Transactional
    public void redefinirSenha(String token, String novaSenha) {
        // O token é de uso único: getAndDelete no Redis lê e apaga na mesma operação.
        Integer idFuncionario = redisService.consumirTokenRedefinicaoSenha(hash(token))
                .orElseThrow(() -> new TokenRedefinicaoInvalidoException(MSG_TOKEN_INVALIDO));

        Funcionario funcionario = funcionarioRepository.findById(idFuncionario)
                .filter(f -> !Boolean.FALSE.equals(f.getAtivo()))
                .orElseThrow(() -> new TokenRedefinicaoInvalidoException(MSG_TOKEN_INVALIDO));

        funcionario.setSenha(passwordEncoder.encode(novaSenha));
        funcionarioRepository.save(funcionario);
    }

    // Token aleatório de 256 bits, URL-safe (pode ir direto na query string do link).
    private static String gerarToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // No Redis fica só o hash do token: quem tiver acesso ao Redis não consegue usar os tokens ainda válidos.
    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
