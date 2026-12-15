package com.skillswap.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SkillMatchResponse {

    private Long userId;
    private String name;
    private String email;
    private String bio;
    private String location;

    private String skillToLearn;
    private String skillToTeach;
}