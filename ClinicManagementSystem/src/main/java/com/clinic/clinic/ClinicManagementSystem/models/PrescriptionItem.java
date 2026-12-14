package com.clinic.clinic.ClinicManagementSystem.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "prescription_item")
public class PrescriptionItem {
    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @Column(name = "medication_name",nullable = false)
    private String medicationName;

    @Column(name = "strength")
    private String strength;

    @Column(name = "dosage",nullable = false)
    private String dosage;

    @Column(name = "route",nullable = false)
    private String route;

    @Column(name = "frequency",nullable = false)
    private String frequency;

    @Column(name = "duration",nullable = false)
    private String duration;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "instructions")
    private String instructions;
}
