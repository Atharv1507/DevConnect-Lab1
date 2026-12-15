package com.devconnect.DevConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devconnect.DevConnect.model.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    // Custom query methods can be defined here if needed
    
}
