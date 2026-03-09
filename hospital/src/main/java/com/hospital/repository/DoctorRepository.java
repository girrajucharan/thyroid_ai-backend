package com.hospital.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.hospital.entity.Doctor;

import java.util.Optional;

public interface DoctorRepository extends MongoRepository<Doctor, String> {

	Optional<Doctor> findByEmail(String email);

}
