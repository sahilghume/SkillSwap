package com.skillswap.controller;

import org.springframework.beans.factory.annotation.Autowired;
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
	public String loginUser(@RequestBody User user) {
		return userService.loginUser(user);
	}

}
