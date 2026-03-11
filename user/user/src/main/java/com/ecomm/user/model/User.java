package com.ecomm.user.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection="users")
public class User {
	
	@Id
	private String id;
	

	private String firstName;


	private String lastName;
	
	@Indexed(unique=true)
	private String email; //Help in fast searching by email and email has to be unique for each user
	
	private String phone;
	
	private UserRole role = UserRole.CUSTOMER;  //Default value if not passed in JSON
	
	private Address address;
	
	@CreatedDate
	private LocalDateTime createdAt;
	
	@LastModifiedDate
	private LocalDateTime updatedAt;
}
