package com.skillswap.services;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.skillswap.dto.UserProfileResponse;
import com.skillswap.entities.User;
import com.skillswap.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    
    private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;
    
    
    private final JwtService jwtService;
    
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
    
    
    public UserProfileResponse getLoggedInUser() {
    	String email = SecurityContextHolder
    			.getContext()
    			.getAuthentication()
    			.getName();
    	
    	// Fetch the user from database
    	User user = userRepository.findByEmail(email)
    			.orElseThrow(() -> new ResponseStatusException(
    					HttpStatus.NOT_FOUND, "User With Perticular Email Not Found"));
    	
    	
    	//Get the data of logged in user with the help of created UserProfileResponse DTO
    	
    	return new UserProfileResponse(
    			user.getId(),
    			user.getName(),
    			user.getEmail(),
    			user.getBio(),
    			user.getLocation(),
    			user.getCreatedAt()
    			);
    }
    
}	