package school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RedefinirSenhaRequestDto {

    @Schema(description = "Token recebido por e-mail")
    @NotBlank(message = "Token de redefinição é obrigatório")
    private String token;

    @Schema(description = "Nova senha do funcionário")
    @NotBlank(message = "Nova senha é obrigatória")
    @Size(min = 8, max = 100, message = "O tamanho da senha do funcionário deve estar entre 8 e 100")
    private String novaSenha;

    public RedefinirSenhaRequestDto() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNovaSenha() {
        return novaSenha;
    }

    public void setNovaSenha(String novaSenha) {
        this.novaSenha = novaSenha;
    }
}
