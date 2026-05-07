package com.frontreact.service;

import com.frontreact.exception.ConflictException;
import com.frontreact.exception.NotFoundException;
import com.frontreact.api.request.CreateUserRequest;
import com.frontreact.api.request.LoginUserRequest;
import com.frontreact.api.request.UpdateUserRequest;
import com.frontreact.api.response.UserResponse;
import com.frontreact.domain.entity.User;
import com.frontreact.domain.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final IdProvider idProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final DomainValidator domainValidator;

    public UserService(UserRepository userRepository, IdProvider idProvider, DomainValidator domainValidator) {
        this.userRepository = userRepository;
        this.idProvider = idProvider;
        this.domainValidator = domainValidator;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(String id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found"));
        return toResponse(user);
    }

    public UserResponse create(CreateUserRequest request) {
        String normalizedEmail = normalize(request.email());
        if (userRepository.existsByEmailNormalized(normalizedEmail)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        long seq = idProvider.nextSequence(IdConstants.SEQ_USER);
        user.setId(IdConstants.format(IdConstants.PREF_USE, seq));
        user.setEmail(request.email().trim());
        user.setEmailNormalized(normalizedEmail);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse authenticate(LoginUserRequest request) {
        User user = userRepository.findByEmailNormalized(normalize(request.email()))
            .orElseThrow(() -> new NotFoundException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new NotFoundException("Invalid credentials");
        }

        return toResponse(user);
    }

    public UserResponse update(String id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found"));

        String normalizedEmail = normalize(request.email());
        if (userRepository.existsByEmailNormalizedAndIdNot(normalizedEmail, id)) {
            throw new ConflictException("Email is already registered");
        }

        user.setEmail(request.email().trim());
        user.setEmailNormalized(normalizedEmail);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        return toResponse(userRepository.save(user));
    }

    public void delete(String id) {
        domainValidator.requireUserExists(id);
        userRepository.deleteById(id);
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
