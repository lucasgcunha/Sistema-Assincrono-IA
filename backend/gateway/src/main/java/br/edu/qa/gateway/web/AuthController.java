package br.edu.qa.gateway.web;

import br.edu.qa.gateway.domain.Usuario;
import br.edu.qa.gateway.domain.UsuarioRepository;
import br.edu.qa.gateway.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record Credenciais(@Email @NotBlank String email, @NotBlank @Size(min = 6) String senha) {}
    public record TokenResponse(String token) {}

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios; this.encoder = encoder; this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody Credenciais c) {
        if (usuarios.findByEmail(c.email()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        Usuario u = usuarios.save(new Usuario(c.email(), encoder.encode(c.senha())));
        return ResponseEntity.status(HttpStatus.CREATED).body(new TokenResponse(jwt.gerar(u.getId(), u.getEmail())));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody Credenciais c) {
        return usuarios.findByEmail(c.email())
                .filter(u -> encoder.matches(c.senha(), u.getSenhaHash()))
                .map(u -> ResponseEntity.ok(new TokenResponse(jwt.gerar(u.getId(), u.getEmail()))))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
