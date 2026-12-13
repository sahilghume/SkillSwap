package com.skillswap.services;

import java.util.Map;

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
    
    @Autowired
    private JwtService jwtService;
    
    public String registerUser(User user) {

    	if(userRepository.existsByEmail(user.getEmail())) {
    		return "Email is already registered ";
    	}
    	
    	user.setPassword(passwordEncoder.encode(user.getPassword()));
    	userRepository.save(user);
    	
    	return "User registered successfully";
 
    }
    
    
    public Map<String, String> loginUser(User user) {
    	
    	User existingUser = userRepository.findByEmail(user.getEmail()).orElse(null);
    	
    	if (existingUser == null) {
    		return Map.of("message","Invalid email or password");
    	}
    	
    	if(!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
    		return Map.of("message","Invalid password");
    	}
    	
    	String token = jwtService.generateToken(existingUser.getEmail());
    	
    	return Map.of("message","Login successful",
    			"toker",token);
    }
    
}	