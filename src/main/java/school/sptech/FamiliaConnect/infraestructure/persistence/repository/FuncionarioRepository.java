package school.sptech.FamiliaConnect.infraestructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import school.sptech.FamiliaConnect.domain.entity.Funcionario;
import school.sptech.FamiliaConnect.domain.entity.Produto;

import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Integer> {

    Optional<Funcionario> findByCpf(String cpf);

    Page<Funcionario> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    Boolean existsByCpf(String cpf);

    Boolean existsByCpfAndIdNot(String cpf, Integer id);

    Optional<Funcionario> findByEmail(String email);

    Boolean existsByEmail(String email);

    Boolean existsByEmailAndIdNot(String email, Integer id);

    List<Funcionario> findAllByAtivoTrue();

    Page<Funcionario> findByAtivoTrueAndNomeContainingIgnoreCase(String nome, Pageable pageable);
}
