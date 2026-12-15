package com.skillswap.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skillswap.dto.SkillMatchResponse;
import com.skillswap.dto.UserSkillResponse;
import com.skillswap.entities.SkillType;
import com.skillswap.entities.UserSkill;
import com.skillswap.services.UserSkillsServices;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user-skills")
@RequiredArgsConstructor
public class UserSkillController {
	
	private final UserSkillsServices userSkillServices;
	
	@PostMapping("/add/{skillId}")
	public String addUserSkill(@PathVariable Long skillId ,
			@RequestParam SkillType skillType,
		@RequestParam Integer  proficiencyLevel,
		Authentication authentication
		) {
	String email = authentication.getName();
	
	return userSkillServices.addUserSkill(email, skillId, skillType,  proficiencyLevel);
	}
	
	@GetMapping("/my-skills")
	public List<UserSkillResponse> getMySkills(
	        Authentication authentication) {

	    String email = authentication.getName();

	    return userSkillServices.getMySkills(email);
	}
	
	@PutMapping("/update/{userSkillId}")
	public String updateProficiency(
	        @PathVariable Long userSkillId,
	        @RequestParam Integer proficiencyLevel,
	        Authentication authentication) {

	    String email = authentication.getName();

	    return userSkillServices.updateProficiency(
	            email, userSkillId, proficiencyLevel);
	}
	
	@DeleteMapping("/remove/{userSkillId}")
	public String removeUserSkill(
	        @PathVariable Long userSkillId,
	        Authentication authentication) {

	    String email = authentication.getName();

	    return userSkillServices.removeUserSkill(email, userSkillId);
	}
	
	@GetMapping("/matches")
	public List<SkillMatchResponse> findMatches(
	        Authentication authentication) {

	    String email = authentication.getName();

	    return userSkillServices.findMatches(email);
	}

}
