package school.sptech.FamiliaConnect.infraestructure.producer.dto;

public record RedefinicaoSenhaMensagemDto(
        String nome,
        String email,
        String linkRedefinicao,
        Long expiraEmMinutos
) {
}
