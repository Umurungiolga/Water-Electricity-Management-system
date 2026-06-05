package com.wasac.billing.service;

import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.User;
import com.wasac.billing.domain.enums.Role;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.user.UserResponse;
import com.wasac.billing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setStatus(Long id, Status status) {
        User user = get(id);
        user.setStatus(status);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse setRoles(Long id, Set<Role> roles) {
        User user = get(id);
        user.setRoles(roles);
        return UserResponse.from(userRepository.save(user));
    }

    private User get(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
