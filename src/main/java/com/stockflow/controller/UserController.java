package com.stockflow.controller;

import com.stockflow.dto.CreateUserRequest;
import com.stockflow.dto.UpdateUserRequest;
import com.stockflow.dto.UserResponse;
import com.stockflow.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUSer(@Valid @RequestBody CreateUserRequest createUserRequest){
        return userService.create(createUserRequest);
    }

    @GetMapping
    public PagedModel<UserResponse> getAll(@PageableDefault(size = 20)Pageable pageable){
        return new PagedModel<>(userService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable UUID id){
        return userService.getById(id);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable UUID id,@Valid @RequestBody UpdateUserRequest request,
                               @AuthenticationPrincipal Jwt jwt){
        return userService.updateUser(id,request, jwt.getSubject());
    }

    @PatchMapping("/{id}/activate")
    public UserResponse activate(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return userService.setActive(id, true, jwt.getSubject());
    }

    @PatchMapping("/{id}/deactivate")
    public UserResponse deactivate(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return userService.setActive(id, false, jwt.getSubject());
    }
}
