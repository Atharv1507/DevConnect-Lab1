package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return toResponse(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return toResponseList(developerRepository.getDeveloperBySkill(skill));
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        checkDuplicates(request.getEmail(), request.getPhoneNumber(), null);

        Developer developer = new Developer();
        copyAllFields(request, developer);
        return toResponse(developerRepository.save(developer));
    }

    // PUT: every field is replaced, so a missing optional field becomes null (skills become empty)
    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequest request) {
        Developer developer = findDeveloper(id);
        checkDuplicates(request.getEmail(), request.getPhoneNumber(), id);

        copyAllFields(request, developer);
        return toResponse(developerRepository.save(developer));
    }

    // PATCH: a missing or null field is left unchanged; an empty skillIds list clears the skills
    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findDeveloper(id);
        checkDuplicates(request.getEmail(), request.getPhoneNumber(), id);

        if (request.getSkillIds() != null) developer.setSkills(findSkills(request.getSkillIds()));
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getCity() != null) developer.setCity(request.getCity());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getGithubUrl() != null) developer.setGithubInURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());

        return toResponse(developerRepository.save(developer));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    // ownId = the developer being updated (null when creating)
    private void checkDuplicates(String email, String phoneNumber, Long ownId) {
        Developer sameEmail = developerRepository.findByEmail(email).orElse(null);
        if (sameEmail != null && !sameEmail.getId().equals(ownId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        Developer samePhone = developerRepository.findByPhoneNumber(phoneNumber).orElse(null);
        if (samePhone != null && !samePhone.getId().equals(ownId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use");
        }
    }

    // findAllById silently skips unknown IDs, so compare the counts and return 404 if any is missing
    private List<Skill> findSkills(List<Long> skillIds) {
        if (skillIds == null) return new ArrayList<>();

        Set<Long> uniqueIds = new HashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skills not found");
        }
        return skills;
    }

    // Request DTO -> entity, used by create and PUT
    private void copyAllFields(CreateDeveloperRequest request, Developer developer) {
        developer.setSkills(findSkills(request.getSkillIds()));
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
    }

    // Entity -> response DTO
    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkillIds(developer.getSkills().stream().map(Skill::getId).toList());
        return response;
    }

    private List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> responses = new ArrayList<>();
        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }
        return responses;
    }
}
