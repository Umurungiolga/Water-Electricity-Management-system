package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Customer;
import com.wasac.billing.domain.User;
import com.wasac.billing.domain.enums.Role;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.auth.AuthResponse;
import com.wasac.billing.dto.auth.LoginRequest;
import com.wasac.billing.dto.auth.SignupRequest;
import com.wasac.billing.repository.CustomerRepository;
import com.wasac.billing.repository.UserRepository;
import com.wasac.billing.security.JwtService;
import com.wasac.billing.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("A user with this email already exists");
        }

        Set<Role> roles = (request.roles() == null || request.roles().isEmpty())
                ? new HashSet<>(Set.of(Role.ROLE_CUSTOMER))
                : new HashSet<>(request.roles());

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email().toLowerCase())
                .countryCode(request.countryCode() == null || request.countryCode().isBlank() ? "+250" : request.countryCode())
                .phoneNumber(request.phoneNumber())
                .password(passwordEncoder.encode(request.password()))
                .status(Status.ACTIVE)
                .roles(roles)
                .build();

        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));
            user.setCustomer(customer);
        }

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal);
        Set<String> roleNames = user.getRoles().stream().map(Enum::name).collect(Collectors.toSet());
        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), user.getFullName(), roleNames);
    }
}
