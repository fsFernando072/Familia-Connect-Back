package school.sptech.FamiliaConnect.application.ports.in;

public interface RedefinicaoSenhaUseCase {

    void solicitarRedefinicao(String email);
    void redefinirSenha(String token, String novaSenha);

}
