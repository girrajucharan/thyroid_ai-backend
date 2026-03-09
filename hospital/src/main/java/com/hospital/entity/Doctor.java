package com.hospital.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Document(collection = "doctors")
public class Doctor {

	@Id
	private String id;

	@NotBlank(message = "First name is required")
	private String firstName;

	@NotBlank(message = "Last name is required")
	private String lastName;

	@Field("user_id")
	private String userId;

	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	@Indexed(unique = true)
	private String email;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format")
	private String phoneNumber;

	@NotBlank(message = "Gender is required")
	private String gender;

	@NotNull(message = "Date of birth is required")
	private LocalDate dateOfBirth;

	@NotBlank(message = "City is required")
	private String city;

	@NotBlank(message = "State is required")
	private String state;

	@NotBlank(message = "Country is required")
	private String country;

	@NotNull(message = "Joining date is required")
	private LocalDate joiningDate;

	@NotBlank(message = "Specialization is required")
	private String specialization;

	@NotBlank(message = "Blood group is required")
	private String bloodGroup;
}
