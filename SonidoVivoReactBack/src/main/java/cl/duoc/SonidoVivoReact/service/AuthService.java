package cl.duoc.SonidoVivoReact.service;

import cl.duoc.SonidoVivoReact.dto.AuthResponseDTO;
import cl.duoc.SonidoVivoReact.dto.ClienteResponseDTO;
import cl.duoc.SonidoVivoReact.dto.LoginRequestDTO;
import cl.duoc.SonidoVivoReact.dto.RegistroRequestDTO;
import cl.duoc.SonidoVivoReact.exception.BadRequestException;
import cl.duoc.SonidoVivoReact.exception.ConflictException;
import cl.duoc.SonidoVivoReact.model.Cliente;
import cl.duoc.SonidoVivoReact.model.RolUsuario;
import cl.duoc.SonidoVivoReact.model.Usuario;
import cl.duoc.SonidoVivoReact.repository.ClienteRepository;
import cl.duoc.SonidoVivoReact.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final ClienteService clienteService;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public AuthService(UsuarioRepository usuarioRepository,
                      ClienteRepository clienteRepository,
                      ClienteService clienteService,
                      PasswordEncoder passwordEncoder,
                      JwtEncoder jwtEncoder,
                      @Value("${security.jwt.expiration-seconds}") long expirationSeconds) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.clienteService = clienteService;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    @Transactional
    public AuthResponseDTO registrar(RegistroRequestDTO request) {
        String email = normalizarEmail(request.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictException("El correo ya tiene una cuenta registrada.");
        }

        boolean emailPerteneceAlPerfil = request.getCliente().getEmails().stream()
                .map(AuthService::normalizarEmail)
                .anyMatch(email::equals);
        if (!emailPerteneceAlPerfil) {
            throw new BadRequestException("El correo de acceso debe estar incluido en los correos del perfil.");
        }

        ClienteResponseDTO perfil = clienteService.registrarCliente(request.getCliente());
        Cliente cliente = clienteRepository.getReferenceById(perfil.id());

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(RolUsuario.CLIENT);
        usuario.setCliente(cliente);
        usuarioRepository.save(usuario);

        return crearToken(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO iniciarSesion(LoginRequestDTO request) {
        String email = normalizarEmail(request.getEmail());
        Usuario usuario = usuarioRepository.findByEmail(email)
                .filter(cuenta -> passwordEncoder.matches(request.getPassword(), cuenta.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos."));
        return crearToken(usuario);
    }

    private AuthResponseDTO crearToken(Usuario usuario) {
        Instant ahora = Instant.now();
        // El token identifica al usuario y aporta el rol y clienteId para autorizar las compras.
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("sonido-vivo")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(expirationSeconds))
                .subject(usuario.getEmail())
                .claim("role", usuario.getRol().name());
        Long clienteId = usuario.getCliente() == null ? null : usuario.getCliente().getId();
        if (clienteId != null) {
            claims.claim("clienteId", clienteId);
        }
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims.build())).getTokenValue();
        return new AuthResponseDTO(token, "Bearer", expirationSeconds, usuario.getEmail(),
                usuario.getRol().name(), clienteId);
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
