package school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public class FuncionarioRequestDto {

    @Schema(description = "Nome do funcionário")
    @NotBlank(message = "Nome do funcionário pe obrigatório")
    @Size(min = 3, max = 100, message = "O tamanho do nome do funcionário deve estar entre 3 e 100")
    private String nome;

    @Schema(description = "CPF do funcionário")
    @NotBlank(message = "CPF do funcionário é obrigatório")
    @CPF(message = "CPF tem que ser válido")
    private String cpf;

    @Schema(description = "E-mail do funcionário (usado para redefinir a senha)")
    @NotBlank(message = "E-mail do funcionário é obrigatório")
    @Email(message = "E-mail do funcionário deve ser válido")
    @Size(max = 150, message = "O e-mail do funcionário deve ter no máximo 150 caracteres")
    private String email;

    @Schema(description = "Senha do funcionário")
    @NotBlank(message = "Senha do funcionário tem que ser obrigatória")
    @Size(min = 8, max = 100, message = "O tamanho da senha do funcionário deve estar entre 8 e 100")
    private String senha;

    @Schema(description = "ID do cargo do funcionário")
    @NotNull(message = "ID do cargo do funcionário é obrigatório")
    @Positive(message = "ID do cargo do funcionário tem que ser positivo")
    private Integer cargoId;

    public FuncionarioRequestDto() {
    }

    public FuncionarioRequestDto(String nome, String cpf, String senha, Integer cargoId) {
        this.nome = nome;
        this.cpf = cpf;
        this.senha = senha;
        this.cargoId = cargoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Integer getCargoId() {
        return cargoId;
    }

    public void setCargoId(Integer cargoId) {
        this.cargoId = cargoId;
    }
}
