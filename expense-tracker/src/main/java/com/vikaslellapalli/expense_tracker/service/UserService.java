package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.entity.User;
import com.vikaslellapalli.expense_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    @Transactional
    public User createUser(String name, String email){
        if(userRepository.findByEmail(email).isPresent()){
            throw new IllegalArgumentException("Email is already Registered");
        }
        return userRepository.save(new User(name, email));
    }

    @Transactional(readOnly = true)
    public List<User> getAll() {
        return userRepository.findAll();
    }
}
