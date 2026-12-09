package school.sptech.FamiliaConnect.infraestructure.persistence.repository.grafana;

import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.FamiliaConnect.domain.entity.Entrega;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

public interface EntregaMetricasRepository extends Repository<Entrega, Integer> {

    @Query(value = """
            SELECT COUNT(DISTINCT p.familia_id) AS valor FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE (e.data_entrega BETWEEN :inicio AND :fim)
            """, nativeQuery = true)
    List<Map<String, Object>> painel2(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COALESCE(ROUND(100 * COUNT(DISTINCT p.familia_id) / NULLIF((SELECT COUNT(*) FROM familia), 0), 1), 0) AS valor FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE (e.data_entrega BETWEEN :inicio AND :fim)
            """, nativeQuery = true)
    List<Map<String, Object>> painel4(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COUNT(*) AS valor FROM entrega e WHERE (e.data_entrega BETWEEN :inicio AND :fim)
            """, nativeQuery = true)
    List<Map<String, Object>> painel3(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT CAST(DATE_FORMAT(e.data_entrega, '%Y-%m-01') AS DATETIME) AS time,
                   COUNT(*) AS 'Itens entregues',
                   COUNT(DISTINCT p.familia_id) AS 'Famílias atendidas'
            FROM entrega e
            JOIN pessoa p ON p.id = e.pessoa_id
            WHERE e.data_entrega >= DATE_FORMAT(:inicio, '%Y-%m-01') AND e.data_entrega <= :fim
            GROUP BY 1
            ORDER BY 1
            """, nativeQuery = true)
    List<Map<String, Object>> painel5(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
             SELECT
                    pr.nome AS 'Produto',
                    COUNT(*) AS 'Itens entregues'
                FROM entrega e
                JOIN produto pr ON pr.id = e.produto_id
                WHERE e.data_entrega BETWEEN :inicio AND :fim
                GROUP BY pr.id, pr.nome
                ORDER BY COUNT(*) DESC
                LIMIT 10
            """, nativeQuery = true)
    List<Map<String, Object>> painel7(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT fu.nome AS 'Funcionário', COUNT(*) AS 'Itens entregues'
            FROM entrega e
            JOIN funcionario fu ON fu.id = e.funcionario_id
            WHERE (e.data_entrega BETWEEN :inicio AND :fim)
            GROUP BY fu.id, fu.nome
            ORDER BY 2 DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Map<String, Object>> painel13(@Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COUNT(*) AS valor FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE p.familia_id=:familiaId AND e.data_entrega BETWEEN :inicio AND :fim
            """, nativeQuery = true)
    List<Map<String, Object>> painel15(@Param("familiaId") Long familiaId, @Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT COUNT(*) AS valor FROM pessoa WHERE familia_id=:familiaId
            """, nativeQuery = true)
    List<Map<String, Object>> painel16(@Param("familiaId") Long familiaId);

    @Query(value = """
            SELECT DATEDIFF(CURDATE(), MAX(e.data_entrega)) AS valor FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id WHERE p.familia_id=:familiaId
            """, nativeQuery = true)
    List<Map<String, Object>> painel17(@Param("familiaId") Long familiaId);

    @Query(value = """
            SELECT pr.nome AS 'Produto', COUNT(*) AS 'Quantidade recebida' FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id JOIN produto pr ON pr.id=e.produto_id WHERE p.familia_id=:familiaId AND e.data_entrega BETWEEN :inicio AND :fim GROUP BY pr.id, pr.nome ORDER BY 2 DESC LIMIT 10
            """, nativeQuery = true)
    List<Map<String, Object>> painel18(@Param("familiaId") Long familiaId, @Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

    @Query(value = """
            SELECT e.data_entrega AS 'Data', pr.nome AS 'Produto', fu.nome AS 'Funcionário' FROM entrega e JOIN pessoa p ON p.id=e.pessoa_id JOIN produto pr ON pr.id=e.produto_id LEFT JOIN funcionario fu ON fu.id=e.funcionario_id WHERE p.familia_id=:familiaId AND e.data_entrega BETWEEN :inicio AND :fim ORDER BY e.data_entrega DESC LIMIT 30
            """, nativeQuery = true)
    List<Map<String, Object>> painel19(@Param("familiaId") Long familiaId, @Param("inicio") Timestamp inicio, @Param("fim") Timestamp fim);

}
