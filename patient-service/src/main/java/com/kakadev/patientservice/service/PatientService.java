package com.kakadev.patientservice.service;

import billing.BillingResponse;
import com.kakadev.patientservice.dto.request.PatientRequestDto;
import com.kakadev.patientservice.dto.response.PatientResponseDto;
import com.kakadev.patientservice.exception.EmailAlreadyExistsException;
import com.kakadev.patientservice.exception.PatientNotFoundException;
import com.kakadev.patientservice.grpc.BillingServiceGrpcClient;
import com.kakadev.patientservice.kafka.KafkaProducer;
import com.kakadev.patientservice.mapper.PatientMapper;
import com.kakadev.patientservice.model.Patient;
import com.kakadev.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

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
        Patient savedPatient = patientRepository.save(
                PatientMapper.toModel(patientRequestDto));

        BillingResponse patientAccount = billingServiceGrpcClient.createPatientAccount(
                savedPatient.getId().toString(),
                savedPatient.getName(),
                savedPatient.getEmail()
        );

        kafkaProducer.sendEvent(savedPatient);

        log.info("Patient account created: {}", patientAccount);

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
