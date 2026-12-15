package com.devconnect.DevConnect.dto.developer;

import java.util.List;

import org.springframework.format.annotation.NumberFormat;

import jakarta.validation.constraints.*;

public class CreateDeveloperRequest {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max=100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Bio is required and must not be blank")
    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    private String bio;

    @NotNull(message = "Years of experience is required")
    @PositiveOrZero(message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Size(max = 255, message = "Github URL must not exceed 255 characters")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;
    @NotBlank(message = "Phone number is required and must not be blank")
    @Pattern(regexp = "\\d{10}", message = "Phone number must be exactly 10 digits")
    @Size(min=10,max=10, message = "Phone number must be exactly 10 digits")
    private String phoneNumber;

    @Size(max=30,message="City name must not exceed 30 characters")
    private String city;

    private List<Long> skillIds;

    // Constructors




    public CreateDeveloperRequest() {}

    public CreateDeveloperRequest(
            String name,
            String email,
            String bio,
            Double yearsOfExperience,
            String githubUrl,
            String linkedinUrl,
            String phoneNumber,
            String city,
            List<Long> skillIds

    ) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.yearsOfExperience = yearsOfExperience;
        this.githubUrl = githubUrl;
        this.linkedInUrl = linkedinUrl;
        this.phoneNumber = phoneNumber;
        this.city = city;
        this.skillIds = skillIds;
    }

    // Getter and Setter Methods

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }
}
