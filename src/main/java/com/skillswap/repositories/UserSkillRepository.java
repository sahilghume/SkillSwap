package com.skillswap.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.UserSkill;
import com.skillswap.entities.User;
import com.skillswap.entities.Skill;
import com.skillswap.entities.SkillType;

import java.util.List;

@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    List<UserSkill> findByUser(User user);

    List<UserSkill> findByUserAndSkillType(User user, SkillType skillType);

    List<UserSkill> findBySkillAndSkillType(Skill skill, SkillType skillType);

    boolean existsByUserAndSkillAndSkillType(
            User user,
            Skill skill,
            SkillType skillType
    );
    
    boolean existsBySkillId(Long skillId);
}
