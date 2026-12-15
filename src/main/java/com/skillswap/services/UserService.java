package com.skillswap.services;

import java.util.HashMap;
import java.util.Map;


//import org.springframework.http.HttpStatus;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
//import org.springframework.web.server.ResponseStatusException;

//import com.skillswap.dto.UserProfileResponse;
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
    
    
    public Map<String ,Object> getUserProfile(String email){
    	User user = userRepository.findByEmail(email)
    			.orElseThrow(()	 -> new RuntimeException("User not found"));
    	
    	Map<String ,Object> profile = new HashMap<>();
    	
    	profile.put("id", user.getId());
    	profile.put("name", user.getName());
        profile.put("email", user.getEmail());
        profile.put("bio", user.getBio());
        profile.put("location", user.getLocation());
        profile.put("createdAt", user.getCreatedAt());

        return profile;
    }
    
    
    public String updateUserProfile(String email, User updatedUser) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updatedUser.getName() != null) {
            user.setName(updatedUser.getName());
        }

        if (updatedUser.getBio() != null) {
            user.setBio(updatedUser.getBio());
        }

        if (updatedUser.getLocation() != null) {
            user.setLocation(updatedUser.getLocation());
        }

        userRepository.save(user);

        return "Profile updated successfully!";
    }
    
}	
    
 
    
