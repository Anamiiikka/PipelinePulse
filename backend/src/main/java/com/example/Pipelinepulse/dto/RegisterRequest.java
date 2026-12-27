package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name is too long")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is not valid")
    @Size(max = 255, message = "Email is too long")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
    private String password;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "[0-9+() -]{7,20}", message = "Phone number is not valid")
    private String phone;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience can't be negative")
    @Max(value = 60, message = "Years of experience is too high")
    private Integer experienceYears;

    @NotNull(message = "Resume link is required")
    @Pattern(regexp = "https?://\\S+", message = "Resume link must start with http:// or https://")
    @Size(max = 500, message = "Resume link is too long")
    private String resumeLink;

    @NotNull(message = "Skills are required")
    private List<@NotNull(message = "Skill is not valid") Long> skillIds;

    @NotNull(message = "New skills are not valid")
    @Size(max = 20, message = "You can add up to 20 new skills")
    private List<@NotBlank(message = "Skill name is required")
            @Size(max = 100, message = "Skill name is too long") String> newSkills = new ArrayList<>();
}
