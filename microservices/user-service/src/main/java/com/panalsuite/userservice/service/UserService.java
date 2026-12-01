package com.panalsuite.userservice.service;

import com.panalsuite.userservice.dto.LoginRequest;
import com.panalsuite.userservice.dto.UserRequest;
import com.panalsuite.userservice.dto.UserResponse;
import com.panalsuite.userservice.model.AppUser;
import com.panalsuite.userservice.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Business logic of the users microservice. */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Returns the user when email and password match; otherwise 401 Unauthorized. */
    public UserResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(found -> found.getPassword().equals(request.password()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return UserResponse.from(user);
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse findById(Long id) {
        return UserResponse.from(getOrThrow(id));
    }

    public UserResponse create(UserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        AppUser user = new AppUser(email, request.name().trim(), request.role(), request.password());
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse update(Long id, UserRequest request) {
        AppUser user = getOrThrow(id);
        user.setEmail(request.email().trim().toLowerCase());
        user.setName(request.name().trim());
        user.setRole(request.role());
        user.setPassword(request.password());
        return UserResponse.from(userRepository.save(user));
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw notFound(id);
        }
        userRepository.deleteById(id);
    }

    private AppUser getOrThrow(Long id) {
        return userRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe");
    }
}
