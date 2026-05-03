package com.example.lms.service;

import com.example.lms.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("usersService")
public class UsersService {

    private final UsersRepository repository;

    @Autowired
    private UsersRepository usersRepository;

    public UsersService(UsersRepository repository) {
        this.repository = repository;
    }
}
