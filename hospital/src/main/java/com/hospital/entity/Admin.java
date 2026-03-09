package com.hospital.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;

@Document(collection = "admin")
@Data
public class Admin {

	@Id
	private String adminId;
	private String firstName;
	private String lastName;
	private String email;
	private String phoneNumber;

}
