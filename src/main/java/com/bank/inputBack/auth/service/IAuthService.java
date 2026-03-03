package com.bank.inputBack.auth.service;

import com.bank.inputBack.auth.dto.SignupRequest;

public interface IAuthService {
    boolean createUser(SignupRequest signupRequest);
}
