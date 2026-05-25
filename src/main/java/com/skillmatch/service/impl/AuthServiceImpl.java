package com.skillmatch.service.impl;

import com.skillmatch.dto.request.LoginRequest;
import com.skillmatch.dto.request.RefreshTokenRequest;
import com.skillmatch.dto.request.RegisterRequest;
import com.skillmatch.dto.response.AuthResponse;
import com.skillmatch.event.UsuarioRegistradoEvent;
import com.skillmatch.exception.DuplicateResourceException;
import com.skillmatch.exception.InvalidTokenException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.exception.TokenExpiredException;
import com.skillmatch.exception.UnauthorizedException;
import com.skillmatch.model.entity.RefreshToken;
import com.skillmatch.model.entity.Role;
import com.skillmatch.model.entity.User;
import com.skillmatch.model.enums.TipoUsuario;
import com.skillmatch.repository.RefreshTokenRepository;
import com.skillmatch.repository.RoleRepository;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.security.JwtTokenProvider;
import com.skillmatch.service.AuthService;
import com.skillmatch.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final ApplicationEventPublisher eventPublisher;
    private final EmpresaService empresaService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("El email ya está registrado: " + request.getEmail());
        }

        TipoUsuario tipo = TipoUsuario.valueOf(request.getTipo().toUpperCase());

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .tipo(tipo)
                .build();

        String roleName = tipo == TipoUsuario.EMPRESA ? "ROLE_EMPRESA" : "ROLE_USER";
        Role role = roleRepository.findByNombre(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "nombre", roleName));
        user.setRoles(Set.of(role));

        user = userRepository.save(user);

        if (tipo == TipoUsuario.EMPRESA) {
            empresaService.createEmpresaPerfil(user, request);
        }

        CustomUserDetails userDetails = new CustomUserDetails(user);
        refreshTokenRepository.revokeByUserId(user.getId());

        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshTokenStr = createRefreshToken(user);

        eventPublisher.publishEvent(new UsuarioRegistradoEvent(this, user.getId(), user.getEmail(), user.getNombre(), user.getTipo().name()));

        log.info("Usuario registrado exitosamente: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .userId(user.getId())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .tipo(user.getTipo().name())
                .roles(user.getRoles().stream().map(Role::getNombre).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getId()));

        refreshTokenRepository.revokeByUserId(user.getId());

        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshTokenStr = createRefreshToken(user);

        log.info("Usuario autenticado: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .userId(user.getId())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .tipo(user.getTipo().name())
                .roles(user.getRoles().stream().map(Role::getNombre).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidTokenException("Refresh token no encontrado"));

        if (refreshToken.getRevoked()) {
            throw new InvalidTokenException("Refresh token ya fue revocado");
        }

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException("Refresh token ha expirado");
        }

        User user = refreshToken.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(userDetails);

        log.info("Token refrescado para usuario: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .userId(user.getId())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .tipo(user.getTipo().name())
                .roles(user.getRoles().stream().map(Role::getNombre).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public void logout(Long userId) {
        refreshTokenRepository.revokeByUserId(userId);
        log.info("Sesión cerrada para usuario: {}", userId);
    }

    private String createRefreshToken(User user) {
        String tokenStr = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenStr)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
        return tokenStr;
    }
}
