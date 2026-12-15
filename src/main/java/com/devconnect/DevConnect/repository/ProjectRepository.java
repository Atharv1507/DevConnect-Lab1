package com.devconnect.DevConnect.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devconnect.DevConnect.model.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Derived query: projectOwner -> id, i.e. WHERE owner_id = ?
    List<Project> findByProjectOwnerId(Long developerId);

    // Projects whose techStack contains the given skill (case-insensitive)
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> getProjectBySkill(@Param("skill") String skill);
}
