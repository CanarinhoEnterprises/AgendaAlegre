package br.ufes.reserva_espacos.service;


import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.ufes.reserva_espacos.dto.usuariodto.CadastroUsuarioDTO;
import br.ufes.reserva_espacos.dto.usuariodto.UsuarioResponseDTO;
import br.ufes.reserva_espacos.entity.Administrador;
import br.ufes.reserva_espacos.entity.Solicitante;
import br.ufes.reserva_espacos.entity.Usuario;
import br.ufes.reserva_espacos.repositories.AdministradorRepository;
import br.ufes.reserva_espacos.repositories.SolicitanteRepository;
import br.ufes.reserva_espacos.repositories.UsuarioRepository;
import jakarta.transaction.Transactional;

@Service
public class UsuarioService {
    
    
    private static final Pattern SENHA_FORTE_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{10,}$");

    private final UsuarioRepository usuarioRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          SolicitanteRepository solicitanteRepository,
                          AdministradorRepository administradorRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(CadastroUsuarioDTO dto) {

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já cadastrado.");
        }

        if (solicitanteRepository.existsByCpfCnpj(dto.getCpfCnpj())) {
            throw new RuntimeException("CPF/CNPJ já cadastrado.");
        }

        validarSenhaForte(dto.getSenha());

        Usuario usuario = new Usuario();

        usuario.setNome(dto.getNome());
        usuario.setTelefone(dto.getTelefone());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));

        usuario = usuarioRepository.save(usuario);


        //Todo usuario já é solicitante
        Solicitante solicitante = new Solicitante();

        solicitante.setUsuario(usuario);
        solicitante.setTipoPessoa(dto.getTipoPessoa());
        solicitante.setCpfCnpj(dto.getCpfCnpj());

        solicitanteRepository.save(solicitante);


        return UsuarioResponseDTO.from(usuario);
    }

    public List<UsuarioResponseDTO> listar(){
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponseDTO::from)
                .toList();
    }

    public UsuarioResponseDTO buscarPorId(Integer id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        return UsuarioResponseDTO.from(usuario);
    }

    @Transactional
    public void excluir(Integer id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        Optional<Solicitante> solicitante = solicitanteRepository.findByUsuario(usuario);
        solicitante.ifPresent(solicitanteRepository::delete);

        Optional<Administrador> administrador = administradorRepository.findByUsuario(usuario);
        administrador.ifPresent(administradorRepository::delete);

        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado.");
        }

        usuarioRepository.deleteById(id);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Integer id, Usuario dados) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        if (!usuario.getEmail().equals(dados.getEmail())
                && usuarioRepository.existsByEmail(dados.getEmail())) {
            throw new RuntimeException("Email já cadastrado.");
        }

        usuario.setNome(dados.getNome());
        usuario.setTelefone(dados.getTelefone());
        usuario.setEmail(dados.getEmail());
        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            validarSenhaForte(dados.getSenha());
            usuario.setSenha(passwordEncoder.encode(dados.getSenha()));
        }

        return UsuarioResponseDTO.from(usuarioRepository.save(usuario));
    }

    private void validarSenhaForte(String senha) {
        if (senha == null || !SENHA_FORTE_PATTERN.matcher(senha).matches()) {
            throw new RuntimeException(
                    "A senha deve ter pelo menos 10 caracteres, incluindo 1 número, 1 letra maiúscula, 1 letra minúscula e 1 caractere especial.");
        }
    }
}
