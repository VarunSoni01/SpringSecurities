package com.example.SpringSecurities.repository;

import com.example.SpringSecurities.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<Users, Integer> {

    Users findByUserName(String username);
}
