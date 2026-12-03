package com.stockflow.service;

import com.stockflow.dto.CreateUserRequest;
import com.stockflow.dto.UpdateUserRequest;
import com.stockflow.dto.UserResponse;
import com.stockflow.entity.User;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.DuplicateResourceException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.RefreshTokenRepository;
import com.stockflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Transactional
    public UserResponse create(CreateUserRequest request){
        String email = request.getEmail().trim().toLowerCase();
        if(userRepository.existsByEmail(email)){
            throw new DuplicateResourceException("User already exists with email: "+email);
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(request.getRole());

        User savedUser = userRepository.saveAndFlush(user);
        log.info("Created user {} with role {}",savedUser.getEmail(),savedUser.getRole());
        return toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAll(Pageable pageable){
        Pageable sorted = PageRequest.of(pageable.getPageNumber(),pageable.getPageSize(), Sort.by("email"));
        return userRepository.findAll(sorted).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id){
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request,String currentEmail){
        User user = findOrThrow(id);

        if(user.getRole() != request.getRole()){
            if(user.getEmail().equals(currentEmail)){
                throw new BadRequestException("You cannot change your own role");
            }
            refreshTokenRepository.revokeAllForUser(user.getId(), Instant.now());
        }

        user.setFullName(request.getFullName().trim());
        user.setRole(request.getRole());
        log.info("Updated user {} (role {})",user.getEmail(),user.getRole());
        return toResponse(userRepository.saveAndFlush(user));
    }

    @Transactional
    public UserResponse setActive(UUID id,boolean active,String currentEmail){
        User user = findOrThrow(id);

        if(!active){
            if(user.getEmail().equals(currentEmail)){
                throw new BadRequestException("You cannot deactivate your own account");
            }
            refreshTokenRepository.revokeAllForUser(user.getId(),Instant.now());
        }

        user.setActive(active);
        log.info("User {} active={}",user.getEmail(),active);
        return toResponse(userRepository.saveAndFlush(user));
    }

    private User findOrThrow(UUID id){
        return userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+id));
    }

    private UserResponse toResponse(User user){
        return modelMapper.map(user, UserResponse.class);
    }
}
