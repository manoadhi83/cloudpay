package com.cloudpay.digitalwallet.users.service;

import com.cloudpay.digitalwallet.users.dto.UserRegistrationRequest;
import com.cloudpay.digitalwallet.users.dto.UserRegistrationResponse;
import com.cloudpay.digitalwallet.users.entity.User;
import com.cloudpay.digitalwallet.users.entity.UserStatus;
import com.cloudpay.digitalwallet.users.exception.DuplicateUserException;
import com.cloudpay.digitalwallet.users.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserRegistrationResponse register(UserRegistrationRequest request) {
        validateDuplicateUser(request);
        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User();
        user.setUsername(request.username());
        user.setPhoneNumber(request.phoneNumber());
        user.setEmail(request.email());
        user.setPassword(passwordHash);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);
        return new UserRegistrationResponse(savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getStatus());
    }

    private void validateDuplicateUser(UserRegistrationRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUserException("Duplicate Username");
        }

        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateUserException("Duplicate Phone Number");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateUserException("Duplicate Email");
        }
    }
}
