package school.sptech.FamiliaConnect.application.ports.out;

public interface EmailPortOut {

    void enviar(String destinatario, String assunto, String corpo);
}
