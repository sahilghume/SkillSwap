package com.skillswap.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(Long id, String name, String email, String bio, String location, LocalDateTime createdAt) {
	
}
