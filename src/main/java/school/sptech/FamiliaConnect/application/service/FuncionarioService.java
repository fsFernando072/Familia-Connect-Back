package school.sptech.FamiliaConnect.application.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import school.sptech.FamiliaConnect.application.ports.in.FuncionarioUseCase;
import school.sptech.FamiliaConnect.domain.entity.*;
import school.sptech.FamiliaConnect.domain.exception.EntidadeJaCadastradaException;
import school.sptech.FamiliaConnect.infraestructure.config.GerenciadorTokenJwt;
import school.sptech.FamiliaConnect.application.ports.in.ArquivoUseCase;
import school.sptech.FamiliaConnect.infraestructure.web.dto.funcionario.FuncionarioTokenDto;
import school.sptech.FamiliaConnect.domain.exception.EntidadeNaoEncontradaException;
import school.sptech.FamiliaConnect.infraestructure.web.mapper.ArquivoMapper;
import school.sptech.FamiliaConnect.infraestructure.web.mapper.FuncionarioMapper;
import school.sptech.FamiliaConnect.infraestructure.persistence.repository.CargoRepository;
import school.sptech.FamiliaConnect.infraestructure.persistence.repository.FuncionarioRepository;

import java.util.Optional;

@Service
public class FuncionarioService implements FuncionarioUseCase {

    // Variáveis de instância ------------------------------------------------------------------------------------------

    private final FuncionarioRepository funcionarioRepository;
    private final CargoRepository cargoRepository;
    private final GerenciadorTokenJwt gerenciadorTokenJwt;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final ArquivoUseCase arquivoUseCase;
    private final CategoriaArquivoService categoriaArquivoService;
    private final ValidadorImagem validadorImagem;

    // Construtores ----------------------------------------------------------------------------------------------------

    public FuncionarioService(FuncionarioRepository funcionarioRepository, CargoRepository cargoRepository, GerenciadorTokenJwt gerenciadorTokenJwt, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, ArquivoUseCase arquivoUseCase, CategoriaArquivoService categoriaArquivoService, ValidadorImagem validadorImagem) {
        this.funcionarioRepository = funcionarioRepository;
        this.cargoRepository = cargoRepository;
        this.gerenciadorTokenJwt = gerenciadorTokenJwt;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.arquivoUseCase = arquivoUseCase;
        this.categoriaArquivoService = categoriaArquivoService;
        this.validadorImagem = validadorImagem;
    }


    // Funções ---------------------------------------------------------------------------------------------------------

    public Page<Funcionario> listar(String nome, Pageable pageable){

        String termoPesquisa = nome != null ? nome : "";

        return funcionarioRepository.findByAtivoTrueAndNomeContainingIgnoreCase(termoPesquisa, pageable);

    }

    public Funcionario listarPorId(Integer id){

        Optional<Funcionario> funcionario = funcionarioRepository.findById(id);

        if(funcionario.isEmpty()){
            throw new EntidadeNaoEncontradaException("Funcionário não encontrado pelo id");
        }

        return funcionario.get();

    }

    @Transactional
    public Funcionario salvar(Funcionario funcionario, MultipartFile foto){

        Cargo cargo = cargoRepository.findById(funcionario.getCargo().getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Cargo não encontrado pelo id"));

        if (funcionarioRepository.existsByCpf(funcionario.getCpf())) {
            throw new EntidadeJaCadastradaException("Já existe um funcionário com este cpf");
        }

        String email = normalizarEmail(funcionario.getEmail());
        if (email != null && funcionarioRepository.existsByEmail(email)) {
            throw new EntidadeJaCadastradaException("Já existe um funcionário com este e-mail");
        }
        funcionario.setEmail(email);

        funcionario.setCargo(cargo);
        funcionario.setAtivo(true);
        funcionario.setFoto(resolverFotoFuncionario(foto, null));

        String senhaCriptografada = passwordEncoder.encode(funcionario.getSenha());
        funcionario.setSenha(senhaCriptografada);

        return funcionarioRepository.save(funcionario);

    }

    @Transactional
    public Funcionario atualizar(Integer id, Funcionario funcionario, MultipartFile foto){

        Cargo cargo = cargoRepository.findById(funcionario.getCargo().getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Cargo não encontrado pelo id"));

        if (funcionarioRepository.existsByCpfAndIdNot(funcionario.getCpf(), id)) {
            throw new EntidadeJaCadastradaException("Já existe um funcionário com este cpf");
        }

        Funcionario funcionarioExistente = funcionarioRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Funcionário não encontrado pelo id"));

        String email = normalizarEmail(funcionario.getEmail());
        if (email == null) {
            // Não enviou e-mail: mantém o atual para não apagar o e-mail já cadastrado.
            email = funcionarioExistente.getEmail();
        } else if (funcionarioRepository.existsByEmailAndIdNot(email, id)) {
            throw new EntidadeJaCadastradaException("Já existe um funcionário com este e-mail");
        }
        funcionario.setEmail(email);

        if (funcionario.getSenha() == null || funcionario.getSenha().isEmpty()) {
            funcionario.setSenha(funcionarioExistente.getSenha());
        } else {
            String senhaCriptografada = passwordEncoder.encode(funcionario.getSenha());
            funcionario.setSenha(senhaCriptografada);
        }

        funcionario.setId(id);
        funcionario.setCargo(cargo);
        funcionario.setFoto(resolverFotoFuncionario(foto, funcionarioExistente.getFoto()));
        return funcionarioRepository.save(funcionario);

    }

    // Envia a foto recebida para a "parte de arquivos" (ArquivoService), já na categoria FUNCIONARIOS,
    // e retorna a referência ao Arquivo salvo (antes retornava uma URL em String).
    // Se nenhuma foto nova for enviada, mantém a referência atual (fotoAtual).
    private Arquivo resolverFotoFuncionario(MultipartFile foto, Arquivo fotoAtual) {

        if (foto == null || foto.isEmpty()) {
            return fotoAtual;
        }

        validadorImagem.validarAvatar(foto);

        CategoriaArquivo categoria = categoriaArquivoService.buscarPorNome("funcionarios");
        Arquivo novo = arquivoUseCase.salvar(ArquivoMapper.toEntity(foto, categoria));
        if (fotoAtual != null) {
            arquivoUseCase.deletarPorId(fotoAtual.getId());
        }

        return novo;
    }

    private String normalizarEmail(String email) {
        return (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
    }

    @Transactional
    public void deletar(Integer id) {
        if (!funcionarioRepository.existsById(id)) {
            throw new EntidadeNaoEncontradaException("O funcionário com o id não foi encontrado");
        }

        Funcionario funcionario = listarPorId(id);

        funcionario.setAtivo(false);
        funcionarioRepository.save(funcionario);
    }

    public FuncionarioTokenDto autenticar(Funcionario usuario) {

        //envelopando credenciais do usuário para futura autenticação.
        final UsernamePasswordAuthenticationToken credentials = new UsernamePasswordAuthenticationToken(
                usuario.getCpf(), usuario.getSenha());

        //Beleza, usuário existe la no banco, e agr está autenticado, com payload e roles / authorities (era pra ter)
        final Authentication authentication = this.authenticationManager.authenticate(credentials);

        //pega todos os dados do usuário autenticado (incluindo o ID) para gerar o token
        Funcionario usuarioAutenticado =
                funcionarioRepository.findByCpf(usuario.getCpf())
                        .orElseThrow(
                                () -> new ResponseStatusException(404, "CPF do usuário não cadastrado", null)
                        );

        //fala pro contexto do spring/jwt que é esse o usuário autenticado no momento da req (para validações no fluxo mais pra frente)
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //gera token.
        final String token = gerenciadorTokenJwt.generateToken(authentication);

        return FuncionarioMapper.of(usuarioAutenticado, token);
    }
}
