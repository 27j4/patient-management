package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDto;
import com.pm.patientservice.dto.PatientResponseDto;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.Mapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    // ...existing code...
    public List<PatientResponseDto> getAllPatients() {
        return patientRepository
                .findAll()
                .stream()
                .map(Mapper::toPatientResponse)
                .toList();
    }

    public PatientResponseDto createPatient(PatientRequestDto patientRequest) {
        if (patientRepository.existsByEmail(patientRequest.getEmail())) {
            throw new EmailAlreadyExistsException("Patient with email " + patientRequest.getEmail() + " already exists");
        }
        Patient patient = patientRepository.save(Mapper.toPatient(patientRequest));
        log.info("Patient created with id: {}, name: {}, email: {}", patient.getId(), patient.getName(), patient.getEmail());
        billingServiceGrpcClient.createBillingAccount(patient.getId().toString(), patient.getName(), patient.getEmail());
        kafkaProducer.sendEvent(patient);
        return Mapper.toPatientResponse(patient);
    }

    public PatientResponseDto updatePatient(UUID uuid, PatientRequestDto patientRequest) {

        Patient patient = patientRepository.findById(uuid)
                .orElseThrow(() -> new PatientNotFoundException("Patient with id " + uuid + " not found"));

        if (!patient.getEmail().equals(patientRequest.getEmail()) && patientRepository.existsByEmail(patientRequest.getEmail())) {
            throw new EmailAlreadyExistsException("Patient with email " + patientRequest.getEmail() + " already exists");
        }

        if (patientRequest.getName() != null) {
            patient.setName(patientRequest.getName());
        }
        if (patientRequest.getEmail() != null) {
            patient.setEmail(patientRequest.getEmail());
        }
        if (patientRequest.getAddress() != null) {
            patient.setAddress(patientRequest.getAddress());
        }
        if (patientRequest.getDateOfBirth() != null) {
            patient.setDateOfBirth(LocalDate.parse(patientRequest.getDateOfBirth()));
        }

        patient = patientRepository.save(patient);

        return Mapper.toPatientResponse(patient);
    }

    public void deletePatient(UUID uuid) {
        if (!patientRepository.existsById(uuid)) {
            throw new PatientNotFoundException("Patient with id " + uuid + " not found");
        }
        patientRepository.deleteById(uuid);
    }
}
