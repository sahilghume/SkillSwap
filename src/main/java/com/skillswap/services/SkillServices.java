package com.skillswap.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.entities.Skill;
import com.skillswap.repositories.SkillRepository;
import com.skillswap.repositories.UserSkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SkillServices {
	private final SkillRepository skillRepository;
	private final UserSkillRepository userSkillRepository;
	
	 public Skill addSkill(Skill skill) {

	        // Check duplicate skill name
	        if (skillRepository.existsBySkillNameIgnoreCase(
	                skill.getSkillName())) {

	            throw new RuntimeException("Skill already exists");
	        }

	        // Save skill into database
	        return skillRepository.save(skill);
	    }
	 
	 //Method to get all the skills
	 public List<Skill> getAllSkills() {
		    return skillRepository.findAll();
		}
	 
	 //Method for finding the skill by id
	 public Skill getSkillById(Long id) {
		    return skillRepository.findById(id)
		            .orElseThrow(() -> new ResourceNotFoundException ("Skill not found"));
		}
	 
	 
	 @Transactional
	 public Skill updateSkill(Long id, Skill updatedSkill) {

	     Skill existingSkill = skillRepository.findById(id)
	             .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

	     if (skillRepository.existsBySkillNameIgnoreCase(updatedSkill.getSkillName())
	             && !existingSkill.getSkillName().equalsIgnoreCase(updatedSkill.getSkillName())) {
	         throw new ResourceNotFoundException ("Skill already exists");
	     }

	     existingSkill.setSkillName(updatedSkill.getSkillName());
	     existingSkill.setDescription(updatedSkill.getDescription());

	     return skillRepository.save(existingSkill);
	 }
	 
	 @Transactional
	 public void deleteSkill(Long id) {

	     Skill skill = skillRepository.findById(id)
	             .orElseThrow(() -> new RuntimeException("Skill not found"));

	     if (userSkillRepository.existsBySkillId(id)) {
	         throw new ResourceNotFoundException(
	                 "Cannot delete this skill because it is being used by users."
	         );
	     }

	     skillRepository.delete(skill);
	 }
}
