package school.sptech.FamiliaConnect.application.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import school.sptech.FamiliaConnect.infraestructure.persistence.repository.grafana.EntregaMetricasRepository;
import school.sptech.FamiliaConnect.infraestructure.persistence.repository.grafana.FamiliaMetricasRepository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Service
public class GrafanaMetricasService {
    private final FamiliaMetricasRepository familias;
    private final EntregaMetricasRepository entregas;

    public GrafanaMetricasService(FamiliaMetricasRepository familias, EntregaMetricasRepository entregas) {
        this.familias = familias;
        this.entregas = entregas;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> consultar(String id, Long from, Long to, Long familiaId) {
        long fim = to == null ? System.currentTimeMillis() : to;
        long inicio = from == null ? fim - 180L * 24 * 60 * 60 * 1000 : from;
        if (inicio > fim || fim - inicio > 5L * 365 * 24 * 60 * 60 * 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido");
        }

        if (id == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Painel não encontrado");
        }

        Timestamp dataInicio = new Timestamp(inicio);
        Timestamp dataFim = new Timestamp(fim);
        switch (id) {
            case "1":
                return familias.painel1();
            case "2":
                return entregas.painel2(dataInicio, dataFim);
            case "3":
                return entregas.painel3(dataInicio, dataFim);
            case "4":
                return entregas.painel4(dataInicio, dataFim);
            case "5":
                return entregas.painel5(dataInicio, dataFim);
            case "6":
                return familias.painel6();
            case "7":
                return entregas.painel7(dataInicio, dataFim);
            case "8":
                return familias.painel8(dataInicio, dataFim);
            case "9":
                return familias.painel9(dataInicio, dataFim);
            case "10":
                return familias.painel10();
            case "11":
                return familias.painel11(dataInicio, dataFim);
            case "12":
                return familias.painel12();
            case "13":
                return entregas.painel13(dataInicio, dataFim);
            case "14":
                return familias.painel14(dataInicio, dataFim);
            case "15":
                validarFamilia(familiaId);
                return entregas.painel15(familiaId, dataInicio, dataFim);
            case "16":
                validarFamilia(familiaId);
                return entregas.painel16(familiaId);
            case "17":
                validarFamilia(familiaId);
                return entregas.painel17(familiaId);
            case "18":
                validarFamilia(familiaId);
                return entregas.painel18(familiaId, dataInicio, dataFim);
            case "19":
                validarFamilia(familiaId);
                return entregas.painel19(familiaId, dataInicio, dataFim);
            default:
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Painel não encontrado"
                );
        }
    }

    private void validarFamilia(Long familiaId) {
        if (familiaId == null || familiaId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Família inválida");
        }
    }
}
