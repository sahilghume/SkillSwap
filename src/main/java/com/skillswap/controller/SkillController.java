package com.skillswap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.skillswap.entities.Skill;
import com.skillswap.services.SkillServices;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/skills")
public class SkillController {
	
	private final SkillServices skillServices;
	
	@PostMapping("/add")
	@Transactional
	public ResponseEntity<Skill> addSkill(
            @RequestBody Skill skill,
            Authentication authentication) {

        // Check logged-in user
        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Skill savedSkill = skillServices.addSkill(skill);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedSkill);
    }
	
	@GetMapping
	public ResponseEntity<List<Skill>> getAllSkills() {

	    List<Skill> skills = skillServices.getAllSkills();

	    return ResponseEntity.ok(skills);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Skill> getSkillById(@PathVariable Long id) {

	    Skill skill = skillServices.getSkillById(id);

	    return ResponseEntity.ok(skill);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Skill> updateSkill(
	        @PathVariable Long id,
	        @RequestBody Skill skill) {

	    Skill updatedSkill = skillServices.updateSkill(id, skill);

	    return ResponseEntity.ok(updatedSkill);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteSkill(@PathVariable Long id) {

	    skillServices.deleteSkill(id);

	    return ResponseEntity.noContent().build();
	}
	
}
