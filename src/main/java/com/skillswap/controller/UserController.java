package com.skillswap.controller;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.skillswap.entities.User;
import com.skillswap.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
	
	
	private final UserService userService;
	
	@PostMapping("/register")
	public String registerUser(@Valid @RequestBody User user) {
		return userService.registerUser(user);
	}
	
	
	
	@PostMapping("/login")
	public Map<String, String> loginUser(@RequestBody User user) {
		return userService.loginUser(user);
	}
	
	
	
	@GetMapping("/profile")
	public Map<String , Object> getProfile(Authentication authentication) {
		
		String email = authentication.getName();
		
	    return userService.getUserProfile(email);
	}
	
	
	
	@PutMapping("/profile")
	public String updateUserProfile(@RequestBody User updateUser,Authentication authentication) {
		String email = authentication.getName();
		
		return userService.updateUserProfile(email, updateUser);
	}
	
	
	
	@PostMapping("/logout")
	public String logout() {
		return "Logout successful";
	}
	

}
