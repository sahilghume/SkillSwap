
package com.skillswap.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.Skill;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

	Optional<Skill> findBySkillName(String skillName);

    boolean existsBySkillName(String skillName);
}
