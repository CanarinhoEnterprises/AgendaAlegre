package br.ufes.reserva_espacos.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.ufes.reserva_espacos.dto.LoginDTO;
import br.ufes.reserva_espacos.dto.LoginResponseDTO;
import br.ufes.reserva_espacos.entity.Usuario;
import br.ufes.reserva_espacos.repositories.AdministradorRepository;
import br.ufes.reserva_espacos.repositories.SolicitanteRepository;
import br.ufes.reserva_espacos.repositories.UsuarioRepository;
import br.ufes.reserva_espacos.security.JwtService;

@Service
public class AuthService {
    private static final int MAX_TENTATIVAS_SEM_BLOQUEIO = 10;
    private static final int MINUTOS_BLOQUEIO = 2;

    private static class TentativaLogin {
        int erros;
        LocalDateTime bloqueadoAte;
    }

    private final Map<String, TentativaLogin> tentativasPorEmail = new ConcurrentHashMap<>();

    private final UsuarioRepository usuarioRepository;
    private final AdministradorRepository administradorRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioRepository usuarioRepository,
            AdministradorRepository administradorRepository,
            SolicitanteRepository solicitanteRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.administradorRepository = administradorRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponseDTO login(LoginDTO dto) {
        String emailKey = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        verificarBloqueio(emailKey);

        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> {
                    registrarFalha(emailKey);
                    return new RuntimeException("Usuário não encontrado");
                });

        if (!passwordEncoder.matches(dto.getSenha(), usuario.getSenha())) {
            registrarFalha(emailKey);
            throw new RuntimeException("Senha incorreta");
        }

        tentativasPorEmail.remove(emailKey);

        //Sabend se lel é administrador
        String tipo;
        List<String> roles = new ArrayList<>();
        if (administradorRepository.findByUsuario(usuario).isPresent()) {
            roles.add("ADMINISTRADOR");
        }

        if (solicitanteRepository.findByUsuario(usuario).isPresent()) {
            roles.add("SOLICITANTE");
        }

        if (roles.isEmpty()) {
            throw new RuntimeException("Usuário sem perfil cadastrado.");
        }

        if (administradorRepository.findByUsuario(usuario).isPresent()) {
            tipo = "ADMINISTRADOR";
        } else if (solicitanteRepository.findByUsuario(usuario).isPresent()) {
            tipo = "SOLICITANTE";
        } else {
            throw new RuntimeException("Tipo de usuário inválido");
        }

        String token = jwtService.gerarToken(usuario.getEmail(),roles);

        return new LoginResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail(),
                tipo,
                token
        );
    }

    private void verificarBloqueio(String emailKey) {
        TentativaLogin tentativa = tentativasPorEmail.get(emailKey);
        if (tentativa != null && tentativa.bloqueadoAte != null) {
            if (LocalDateTime.now().isBefore(tentativa.bloqueadoAte)) {
                throw new RuntimeException(
                        "Login bloqueado temporariamente por excesso de tentativas. Tente novamente em alguns minutos.");
            }
            tentativasPorEmail.remove(emailKey);
        }
    }

    private void registrarFalha(String emailKey) {
        tentativasPorEmail.compute(emailKey, (k, atual) -> {
            TentativaLogin tentativa = atual != null ? atual : new TentativaLogin();
            tentativa.erros++;
            if (tentativa.erros > MAX_TENTATIVAS_SEM_BLOQUEIO) {
                tentativa.bloqueadoAte = LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEIO);
            }
            return tentativa;
        });
    }
}
