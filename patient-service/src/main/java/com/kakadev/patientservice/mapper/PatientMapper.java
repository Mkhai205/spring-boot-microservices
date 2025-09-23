package com.kakadev.patientservice.mapper;

import com.kakadev.patientservice.dto.request.PatientRequestDto;
import com.kakadev.patientservice.dto.response.PatientResponseDto;
import com.kakadev.patientservice.model.Patient;

import java.time.LocalDate;

public class PatientMapper {
    private PatientMapper() {}

    public static PatientResponseDto toDto(Patient patient) {
        return PatientResponseDto.builder()
                .id(patient.getId().toString())
                .name(patient.getName())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .dateOfBirth(patient.getDateOfBirth().toString())
                .build();
    }

    public static Patient toModel(PatientRequestDto patientRequestDto) {
        return Patient.builder()
                .name(patientRequestDto.getName())
                .email(patientRequestDto.getEmail())
                .address(patientRequestDto.getAddress())
                .dateOfBirth(LocalDate.parse(patientRequestDto.getDateOfBirth()))
                .registeredDate(LocalDate.parse(patientRequestDto.getRegisteredDate()))
                .build();
    }
}
