package com.example.SpringSecurities.service;

import com.example.SpringSecurities.entity.Users;
import com.example.SpringSecurities.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Users register(Users user){
        userRepository.save(user);
        return user;
    }
}
