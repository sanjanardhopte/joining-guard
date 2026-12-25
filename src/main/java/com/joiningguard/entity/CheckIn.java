package com.joiningguard.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"placement_id", "stage"}))
@Getter
@Setter
public class CheckIn {
    public enum Status { PENDING, SENT, REPLIED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    private Placement placement;

    private String stage;
    private LocalDate scheduledDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @Column(length = 1000)
    private String replyText;
    private String riskLevel;
    private String riskReason;
}
