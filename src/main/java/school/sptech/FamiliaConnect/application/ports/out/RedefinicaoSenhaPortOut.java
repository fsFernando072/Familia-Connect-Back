package school.sptech.FamiliaConnect.application.ports.out;

import school.sptech.FamiliaConnect.infraestructure.producer.dto.RedefinicaoSenhaMensagemDto;

public interface RedefinicaoSenhaPortOut {

    void enviar(RedefinicaoSenhaMensagemDto mensagem);
}
