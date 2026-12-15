package com.skillswap.dto;


import com.skillswap.entities.SkillType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
	public class UserSkillResponse {

	    private Long id;
	    private Long skillId;
	    private String skillName;
	    private SkillType skillType;
	    private Integer proficiencyLevel;
	
}
