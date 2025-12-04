package chinanko.chinanko.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import chinanko.chinanko.dto.UserLoginRequest;
import chinanko.chinanko.dto.UserRequest;
import chinanko.chinanko.dto.UserResponse;
import chinanko.chinanko.mapper.UserMapper;
import chinanko.chinanko.model.User;
import chinanko.chinanko.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder; // Inyección necesaria para encriptar

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    public List<UserResponse> findAll(int page, int pageSize) {
        PageRequest pageReq = PageRequest.of(page, pageSize);
        Page<User> users = userRepository.findAll(pageReq);
        return users.getContent().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse findById(Integer idUser) {
        User user = userRepository.findById(idUser).orElseThrow(() -> new RuntimeException("User not found"));
        return UserMapper.toResponse(user);
    }

    @Override
    public UserResponse create(UserRequest request) {
        // 1. Convertir DTO a Entidad
        User user = UserMapper.toEntity(request);
        
        // 2. Encriptar la contraseña que viene en texto plano
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // 3. Guardar el usuario con la contraseña ya encriptada
        User created = userRepository.save(user);
        
        return UserMapper.toResponse(created);
    }

    @Override
    public UserResponse update(Integer id, UserRequest request) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        existingUser.setNameUser(request.getNameUser());
        existingUser.setEmail(request.getEmail());
        
        // Nota: Si en el futuro decides actualizar la contraseña aquí, 
        // recuerda usar passwordEncoder.encode() también.
        
        User updatedUser = userRepository.save(existingUser);
        return UserMapper.toResponse(updatedUser);
    }

    @Override
    public List<UserResponse> getUserByName(String nameUser) {
        return userRepository.getUserByName(nameUser).stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    public Optional<UserResponse> getUserByEmail(String email) {
        return userRepository.getUserByEmail(email)
                .map(UserMapper::toResponse);
    }

    @Override
    public User authenticate(UserLoginRequest input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );
        return userRepository.getUserByEmail(input.getEmail())
                .orElseThrow();
    }
}