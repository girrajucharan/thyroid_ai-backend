package com.hospital.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.hospital.entity.Admin;

@Repository
public interface AdminRepository extends MongoRepository<Admin, String> {

	Admin findByEmail(String email);

}
