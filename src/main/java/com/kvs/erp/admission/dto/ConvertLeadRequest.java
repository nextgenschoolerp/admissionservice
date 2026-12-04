package com.kvs.erp.admission.dto;

import com.kvs.erp.admission.enums.Gender;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for converting a verified lead into an active Student Master record.
 * US-02005: Convert verified candidate leads into active Student Master records
 * Both fields default to what the application recorded; they are required only when it has none.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConvertLeadRequest {

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;
}
