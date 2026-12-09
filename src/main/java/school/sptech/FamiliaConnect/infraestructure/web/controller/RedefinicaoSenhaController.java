package school.sptech.FamiliaConnect.infraestructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import school.sptech.FamiliaConnect.application.ports.in.RedefinicaoSenhaUseCase;
import school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario.EsqueciSenhaRequestDto;
import school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario.RedefinirSenhaRequestDto;

import java.util.Map;

@Tag(name = "Redefinição de senha", description = "Recuperação de senha dos funcionários por e-mail")
@RestController
@RequestMapping("/funcionarios/senha")
public class RedefinicaoSenhaController {

    // Variáveis de instância ------------------------------------------------------------------------------------------

    private final RedefinicaoSenhaUseCase redefinicaoSenhaUseCase;

    // Construtores ----------------------------------------------------------------------------------------------------

    public RedefinicaoSenhaController(RedefinicaoSenhaUseCase redefinicaoSenhaUseCase) {
        this.redefinicaoSenhaUseCase = redefinicaoSenhaUseCase;
    }

    // Endpoints -------------------------------------------------------------------------------------------------------

    @Operation(
            summary = "Solicitar redefinição de senha",
            description = "Recebe o e-mail do funcionário e, se ele estiver cadastrado, enfileira no RabbitMQ o envio de um " +
                    "e-mail com o link de redefinição. A resposta é sempre a mesma, exista ou não o e-mail, " +
                    "para não revelar quais e-mails estão cadastrados"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Solicitação recebida"),
            @ApiResponse(responseCode = "400", description = "E-mail ausente ou inválido")
    })
    @PostMapping("/esqueci")
    public ResponseEntity<Map<String, String>> solicitarRedefinicao(
            @Valid @RequestBody EsqueciSenhaRequestDto requestDto
    ) {

        redefinicaoSenhaUseCase.solicitarRedefinicao(requestDto.getEmail());

        return ResponseEntity.accepted().body(Map.of(
                "message", "Se o e-mail estiver cadastrado, você receberá as instruções para redefinir a senha."));
    }

    @Operation(
            summary = "Redefinir senha",
            description = "Define a nova senha do funcionário a partir do token recebido por e-mail. O token é de uso único e expira"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Senha redefinida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Token inválido/expirado ou nova senha inválida")
    })
    @PostMapping("/redefinir")
    public ResponseEntity<Void> redefinirSenha(
            @Valid @RequestBody RedefinirSenhaRequestDto requestDto
    ) {

        redefinicaoSenhaUseCase.redefinirSenha(requestDto.getToken(), requestDto.getNovaSenha());

        return ResponseEntity.noContent().build();
    }
}
