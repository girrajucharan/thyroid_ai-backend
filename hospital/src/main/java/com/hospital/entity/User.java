package com.hospital.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

	@Id
	private String id;

	@Indexed(unique = true)
	private String email;

	private String password;

	private String role;

	private Boolean isActive;

	@Field("created_at")
	@Builder.Default
	private LocalDateTime createdAt = LocalDateTime.now();

	@Field("updated_at")
	@Builder.Default
	private LocalDateTime updatedAt = LocalDateTime.now();
}
