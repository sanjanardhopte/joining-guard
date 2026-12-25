package com.joiningguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Getter
@Setter
public class Placement {
    public enum Status { OFFER_ACCEPTED, JOINED, WITHDRAWN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank private String candidateName;
    @NotBlank @Email private String candidateEmail;
    @NotBlank private String jobTitle;
    @NotNull private LocalDate offerDate;
    @NotNull @Future private LocalDate joiningDate;
    private boolean consentGiven;

    @Enumerated(EnumType.STRING)
    private Status status = Status.OFFER_ACCEPTED;
}