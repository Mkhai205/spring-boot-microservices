package com.kakadev.patientservice.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientResponseDto {
    String id;
    String name;
    String email;
    String address;
    String dateOfBirth;
}
