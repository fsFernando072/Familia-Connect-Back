package school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EsqueciSenhaRequestDto {

    @Schema(description = "E-mail cadastrado do funcionário", example = "funcionario@email.com")
    @NotBlank(message = "E-mail do funcionário é obrigatório")
    @Email(message = "E-mail do funcionário deve ser válido")
    private String email;

    public EsqueciSenhaRequestDto() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
