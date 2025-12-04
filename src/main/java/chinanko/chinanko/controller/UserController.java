package chinanko.chinanko.controller;

import java.net.URI;
import java.util.HashMap; // Importar
import java.util.List;
import java.util.Map;     // Importar
import java.util.Optional;
import java.util.stream.Collectors; // Importar

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority; // Importar
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import chinanko.chinanko.dto.UserLoginRequest;
import chinanko.chinanko.dto.UserLoginResponse;
import chinanko.chinanko.dto.UserRequest;
import chinanko.chinanko.dto.UserResponse;
import chinanko.chinanko.mapper.UserLoginMapper;
import chinanko.chinanko.model.User;
import chinanko.chinanko.service.JwtService;
import chinanko.chinanko.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;
    private final JwtService jwtService;

    // ... (Tus otros métodos GET, PUT, POST create se quedan IGUAL) ...
    // Solo pondré los métodos que no cambian resumidos para ahorrar espacio
    @GetMapping
    public List<UserResponse> findAll() { return service.findAll(); }

    @GetMapping(value = "pagination", params = { "page", "pageSize" })
    public List<UserResponse> findAll(@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return service.findAll(page, pageSize);
    }

    @GetMapping("/{idUser}")
    public UserResponse findById(@PathVariable("idUser") Integer idUser) { return service.findById(idUser); }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest req) {
        UserResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/v1/students/" + created.getIdUser())).body(created);
    }

    @PutMapping("/{idUser}")
    public UserResponse update(@PathVariable Integer idUser, @Valid @RequestBody UserRequest req) {
        return service.update(idUser, req);
    }

    @GetMapping("/search/{nameUser}")
    public List<UserResponse> getUserByName(@PathVariable String nameUser) { return service.getUserByName(nameUser); }

    @GetMapping("/search/{email}")
    public Optional<UserResponse> getUserByEmail(@PathVariable String email) { return service.getUserByEmail(email); }

    // --- AQUÍ ESTÁ EL CAMBIO CRÍTICO (LOGIN) ---
    @PostMapping("/login")
    public ResponseEntity<UserLoginResponse> authenticate(@RequestBody UserLoginRequest loginRequest) {
        // 1. Autenticar (verifica usuario y contraseña)
        User authenticatedUser = service.authenticate(loginRequest);
        
        // 2. Preparar respuesta básica
        UserLoginResponse userLoginResponse = UserLoginMapper.toResponse(authenticatedUser);

        // 3. EXTRAER ROLES PARA EL JWT
        // Creamos un mapa para los "extra claims"
        Map<String, Object> extraClaims = new HashMap<>();
        
        // Convertimos los roles (GrantedAuthority) a una lista de Strings
        List<String> roles = authenticatedUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        
        // Lo guardamos con la clave "roles" (esta es la clave que busca el otro microservicio)
        extraClaims.put("roles", roles);

        // 4. GENERAR TOKEN CON LOS ROLES
        // Usamos la sobrecarga del método que acepta extraClaims
        String jwtToken = jwtService.generateToken(extraClaims, authenticatedUser);
        
        // 5. Setear token y expiración
        userLoginResponse.setToken(jwtToken);
        userLoginResponse.setExpiresIn(jwtService.getExpirationTime());
        
        return ResponseEntity.ok(userLoginResponse);
    }
}