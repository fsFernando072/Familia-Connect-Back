package school.sptech.FamiliaConnect.infraestructure.persistence.repository.grafana;

import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.FamiliaConnect.domain.entity.Familia;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

public interface FamiliaMetricasRepository extends Repository<Familia, Integer> {

    @Query(value = """
            SELECT COUNT(*) AS valor FROM familia
            """, nativeQuery = true)
    List<Map<String, Object>> painel1();

    @Query(value = """
            SELECT COUNT(*) AS valor FROM familia WHERE possui_prioridade = 1
            """, nativeQuery = true)
    List<Map<String, Object>> painel10();

    @Query(value = """
            SELECT COALESCE(NULLIF(TRIM(en.bairro), ''), 'Não informado') AS 'Bairro', COUNT(*) AS 'Famílias'
            FROM familia f
            JOIN endereco en ON en.id = f.endereco_id
            GROUP BY 1
            ORDER BY 2 DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Map<String, Object>> painel6();

    @Query(value = """
            SELECT COUNT(*) AS valor FROM familia f WHERE NOT EXISTS (SELECT 1 FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE p.familia_id=f.id AND (e.data_entrega BETWEEN :inicio AND :fim))
            """, nativeQuery = true)
    List<Map<String, Object>> painel9(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT IF(x.atendida=1, 'Atendidas', 'Sem atendimento') AS 'Situação', COUNT(*) AS 'Famílias' FROM (SELECT f.id, EXISTS (SELECT 1 FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE p.familia_id=f.id AND (e.data_entrega BETWEEN :inicio AND :fim)) AS atendida FROM familia f) x GROUP BY x.atendida ORDER BY x.atendida DESC
            """, nativeQuery = true)
    List<Map<String, Object>> painel8(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COALESCE(NULLIF(TRIM(GROUP_CONCAT(DISTINCT CASE WHEN p.is_responsavel = 1 THEN p.nome END SEPARATOR ', ')), ''), CONCAT('Família #', f.id)) AS 'Família',
                   ROUND(DATEDIFF(CURDATE(), MAX(e.data_entrega)) / 30.44, 1) AS 'Meses sem entrega'
            FROM familia f
            LEFT JOIN pessoa p ON p.familia_id = f.id
            LEFT JOIN entrega e ON e.pessoa_id = p.id
            GROUP BY f.id
            HAVING MAX(e.data_entrega) IS NOT NULL
            ORDER BY MAX(e.data_entrega) ASC, f.id ASC
            LIMIT 5
            """, nativeQuery = true)
    List<Map<String, Object>> painel12();

    @Query(value = """
            SELECT f.id AS 'ID',
                   COALESCE(NULLIF(TRIM(GROUP_CONCAT(DISTINCT CASE WHEN p.is_responsavel = 1 THEN p.nome END SEPARATOR ', ')), ''), CONCAT('Família #', f.id)) AS 'Família',
                   DATE_FORMAT(MAX(e.data_entrega), '%d/%m/%Y') AS 'Última entrega',
                   CASE WHEN MAX(e.data_entrega) IS NULL THEN 'Nunca recebeu'
                        WHEN MAX(CASE WHEN e.data_entrega BETWEEN :inicio AND :fim THEN 1 ELSE 0 END) = 1 THEN 'Atendida no período'
                        ELSE 'Sem atendimento no período' END AS 'Situação',
                   CASE WHEN MAX(e.data_entrega) IS NULL THEN NULL
                        ELSE ROUND(DATEDIFF(CURDATE(), MAX(e.data_entrega)) / 30.44, 1) END AS 'Meses sem entrega'
            FROM familia f
            LEFT JOIN pessoa p ON p.familia_id = f.id
            LEFT JOIN entrega e ON e.pessoa_id = p.id
            WHERE f.possui_prioridade = 1
            GROUP BY f.id
            ORDER BY CASE WHEN MAX(CASE WHEN e.data_entrega BETWEEN :inicio AND :fim THEN 1 ELSE 0 END) = 1 THEN 1 ELSE 0 END ASC,
                     MAX(e.data_entrega) IS NOT NULL ASC,
                     MAX(e.data_entrega) ASC,
                     f.id ASC
            """, nativeQuery = true)
    List<Map<String, Object>> painel14(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COUNT(*) AS valor
            FROM familia f
            WHERE f.possui_prioridade = 1
              AND NOT EXISTS (
                  SELECT 1 FROM pessoa p
                  JOIN entrega e ON e.pessoa_id = p.id
                  WHERE p.familia_id = f.id
                    AND e.data_entrega BETWEEN :inicio AND :fim
              )
            """, nativeQuery = true)
    List<Map<String, Object>> painel11(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

}
