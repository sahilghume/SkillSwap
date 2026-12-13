package com.skillswap.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.skillswap.entities.User;
import com.skillswap.repositories.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public String registerUser(User user) {

    	if(userRepository.existsByEmail(user.getEmail())) {
    		return "Email is already registered ";
    	}
    	
    	user.setPassword(passwordEncoder.encode(user.getPassword()));
    	userRepository.save(user);
    	
    	return "User registered successfully";
 
    }
    
    
    public String loginUser(User user) {
    	
    	User existingUser = userRepository.findByEmail(user.getEmail()).orElse(null);
    	
    	if (existingUser == null) {
    		return "Invalid email or password";
    	}
    	
    	if(!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
    		return "Invalid Password";
    	}
    	
    	return "Login Successfull";
    }
    
}	