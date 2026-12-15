
package com.skillswap.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Find a skill using its exact name
    Optional<Skill> findBySkillName(String skillName);

    // Check whether a skill already exists
    boolean existsBySkillName(String skillName);

    // Search a skill without case sensitivity
    Optional<Skill> findBySkillNameIgnoreCase(String skillName);

    // Check duplicates without case sensitivity
    boolean existsBySkillNameIgnoreCase(String skillName);
}
