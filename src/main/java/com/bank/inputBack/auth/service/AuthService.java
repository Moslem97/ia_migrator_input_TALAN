package com.bank.inputBack.auth.service;

import com.bank.inputBack.auth.dto.SignupRequest;
import com.bank.inputBack.auth.entity.User;
import com.bank.inputBack.auth.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements IAuthService{
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;


    @Override
    public boolean createUser(SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail()))
        {
            return false;
        }
        User user=new User();
        BeanUtils.copyProperties(signupRequest,user);
        String hash=passwordEncoder.encode(user.getPassword());
        user.setPassword(hash);
        userRepository.save(user);
        return true;
    }
}
