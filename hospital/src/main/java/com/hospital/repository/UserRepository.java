// File: com.hospital.repository.UserRepository.java
package com.hospital.repository;

import com.hospital.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

	@Query("{'email': {$regex: ?0, $options: 'i'}}")
	Optional<User> findByEmail(String email);
}
