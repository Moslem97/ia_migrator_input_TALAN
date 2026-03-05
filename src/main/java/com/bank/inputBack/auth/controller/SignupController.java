package com.bank.inputBack.auth.controller;

import com.bank.inputBack.auth.dto.SignupRequest;
import com.bank.inputBack.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/signup")
public class SignupController {

    private final AuthService authService;

    public SignupController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/p1")
    public ResponseEntity<String> signUp(@RequestBody SignupRequest signupRequest) {
        boolean isUserCreated = authService.createUser(signupRequest);
        if (isUserCreated) {
            return ResponseEntity.status(HttpStatus.CREATED).body("user created");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("user not created");
        }
    }

}
