package com.gym.management.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberDTO {

    private Long memberId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number should be between 10-15 digits")
    private String phone;

    @NotNull(message = "Gender is required")
    private String gender;

    private LocalDate dateOfBirth;

    private String address;

    private String emergencyContact;

    private String photoUrl;

    private LocalDate joinDate;

    private String status;

    private Long planId;

    private String paymentMethod;

    private String amountPaid;

}
