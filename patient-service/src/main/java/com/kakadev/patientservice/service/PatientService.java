package com.kakadev.patientservice.service;

import com.kakadev.patientservice.dto.request.PatientRequestDto;
import com.kakadev.patientservice.dto.response.PatientResponseDto;
import com.kakadev.patientservice.exception.EmailAlreadyExistsException;
import com.kakadev.patientservice.exception.PatientNotFoundException;
import com.kakadev.patientservice.mapper.PatientMapper;
import com.kakadev.patientservice.model.Patient;
import com.kakadev.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;

    public List<PatientResponseDto> getPatients() {
        List<Patient> patients = patientRepository.findAll();
        return patients.stream()
                .map(PatientMapper::toDto)
                .toList();
    }

    public PatientResponseDto createPatient(PatientRequestDto patientRequestDto) {
        if (patientRepository.existsByEmail(patientRequestDto.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Patient with email " + patientRequestDto.getEmail() + " already exists."
            );
        }
        Patient newPatient = PatientMapper.toModel(patientRequestDto);
        Patient savedPatient = patientRepository.save(newPatient);
        return PatientMapper.toDto(savedPatient);
    }

    public PatientResponseDto updatePatient(UUID id, PatientRequestDto patientRequestDto) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient with id " + id + " not found."));

        patient.setName(patientRequestDto.getName());
        patient.setEmail(patientRequestDto.getEmail());
        patient.setAddress(patientRequestDto.getAddress());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDto.getDateOfBirth()));

        Patient updatedPatient = patientRepository.save(patient);

        return PatientMapper.toDto(updatedPatient);
    }

    public void deletePatient(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new PatientNotFoundException("Patient with id " + id + " not found.");
        }
        patientRepository.deleteById(id);
    }

}
