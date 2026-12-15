package com.skillswap.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.dto.SkillMatchResponse;
import com.skillswap.dto.UserSkillResponse;
import com.skillswap.entities.Skill;
import com.skillswap.entities.SkillType;
import com.skillswap.entities.User;
import com.skillswap.entities.UserSkill;
import com.skillswap.repositories.SkillRepository;
import com.skillswap.repositories.UserRepository;
import com.skillswap.repositories.UserSkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserSkillsServices {
	private final SkillRepository skillRepository;
	private final UserRepository userRepository;
	private final UserSkillRepository userSkillRepository;
	
	
	@Transactional
	public String addUserSkill(
	        String email,
	        Long skillId,
	        SkillType skillType,
	        Integer proficiencyLevel) {

	    //  Find the currently logged-in user
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User not found"));

	    //  Find the skill from the existing skills catalog
	    Skill skill = skillRepository.findById(skillId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("Skill not found"));

	    //  Validate proficiency level
	    if (proficiencyLevel == null ||
	            proficiencyLevel < 1 ||
	            proficiencyLevel > 5) {
	        throw new IllegalArgumentException(
	                "Proficiency level must be between 1 and 5");
	    }

	    //  Check for duplicate entry
	    if (userSkillRepository.existsByUserAndSkillAndSkillType(
	            user, skill, skillType)) {
	        throw new IllegalArgumentException(
	                "This skill is already added with the selected skill type");
	    }

	    //  Create UserSkill record
	    UserSkill userSkill = new UserSkill();

	    userSkill.setUser(user);
	    userSkill.setSkill(skill);
	    userSkill.setSkillType(skillType);
	    userSkill.setProficiencyLevel(proficiencyLevel);

	    userSkillRepository.save(userSkill);

	    return "User skill added successfully";
	}
	
	//add a method to get the skills of looged-in user
	public List<UserSkillResponse> getMySkills(String email) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User not found"));

	    return userSkillRepository.findByUser(user)
	            .stream()
	            .map(userSkill -> new UserSkillResponse(
	                    userSkill.getId(),
	                    userSkill.getSkill().getId(),
	                    userSkill.getSkill().getSkillName(),
	                    userSkill.getSkillType(),
	                    userSkill.getProficiencyLevel()
	            ))
	            .toList();
	}
	
	//add a method to update the proficiency level of teaching
	@Transactional
	public String updateProficiency(
	        String email,
	        Long userSkillId,
	        Integer proficiencyLevel) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User not found"));

	    UserSkill userSkill = userSkillRepository.findById(userSkillId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User skill not found"));

	    // Ensure the record belongs to the logged-in user
	    if (!userSkill.getUser().getId().equals(user.getId())) {
	        throw new IllegalArgumentException(
	                "You cannot update another user's skill");
	    }

	    // Validate proficiency
	    if (proficiencyLevel == null ||
	            proficiencyLevel < 1 ||
	            proficiencyLevel > 5) {
	        throw new IllegalArgumentException(
	                "Proficiency level must be between 1 and 5");
	    }

	    userSkill.setProficiencyLevel(proficiencyLevel);

	    userSkillRepository.save(userSkill);

	    return "Proficiency level updated successfully";
	}
	
	// add a method to remove the skill of user
	@Transactional
	public String removeUserSkill(String email, Long userSkillId) {

		//Check user present or not
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User not found"));

	    // check skill found or not
	    UserSkill userSkill = userSkillRepository.findById(userSkillId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User skill not found"));

	    // Check ownership
	    if (!userSkill.getUser().getId().equals(user.getId())) {
	        throw new IllegalArgumentException(
	                "You cannot delete another user's skill");
	    }

	    userSkillRepository.delete(userSkill);

	    return "User skill removed successfully";
	}
	
	@Transactional
	public List<SkillMatchResponse> findMatches(String email) {

	    //  Get logged-in user
	    User currentUser = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("User not found"));

	    //  Get logged-in user's TEACH and LEARN skills
	    List<UserSkill> myTeachSkills =
	            userSkillRepository.findByUserAndSkillType(
	                    currentUser, SkillType.TEACH);

	    List<UserSkill> myLearnSkills =
	            userSkillRepository.findByUserAndSkillType(
	                    currentUser, SkillType.LEARN);

	    List<SkillMatchResponse> matches = new ArrayList<>();

	    // Find users who can teach what I want to learn
	    for (UserSkill learnSkill : myLearnSkills) {

	        Skill skillToLearn = learnSkill.getSkill();

	        List<UserSkill> teachers =
	                userSkillRepository.findBySkillAndSkillType(
	                        skillToLearn, SkillType.TEACH);

	        //  Check each potential teacher
	        for (UserSkill teacher : teachers) {

	            User otherUser = teacher.getUser();

	            // Exclude logged-in user
	            if (otherUser.getId().equals(currentUser.getId())) {
	                continue;
	            }

	            //  Get other user's LEARN skills
	            List<UserSkill> theirLearnSkills =
	                    userSkillRepository.findByUserAndSkillType(
	                            otherUser, SkillType.LEARN);

	            //  Check reciprocal matching
	            for (UserSkill myTeach : myTeachSkills) {

	                for (UserSkill theirLearn : theirLearnSkills) {

	                    if (myTeach.getSkill().getId()
	                            .equals(theirLearn.getSkill().getId())) {

	                        matches.add(new SkillMatchResponse(
	                                otherUser.getId(),
	                                otherUser.getName(),
	                                otherUser.getEmail(),
	                                otherUser.getBio(),
	                                otherUser.getLocation(),
	                                skillToLearn.getSkillName(),
	                                myTeach.getSkill().getSkillName()
	                        ));
	                    }
	                }
	            }
	        }
	    }

	    return matches;
	}
}

