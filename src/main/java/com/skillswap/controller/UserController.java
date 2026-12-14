package com.skillswap.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entities.User;
import com.skillswap.services.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@PostMapping("/register")
	public String registerUser(@Valid @RequestBody User user) {
		return userService.registerUser(user);
	}
	
	@PostMapping("/login")
	public Map<String, String> loginUser(@RequestBody User user) {
		return userService.loginUser(user);
	}
	
	@GetMapping("/profile")
	public String getProfile() {
	    return "Welcome! You are authenticated using JWT.";
	}

}
