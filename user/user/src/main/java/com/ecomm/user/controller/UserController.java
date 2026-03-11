package com.ecomm.user.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecomm.user.dto.UserRequest;
import com.ecomm.user.dto.UserResponse;
import com.ecomm.user.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	@Autowired
	private UserService userService;
	
	private static Logger logger = LoggerFactory.getLogger(UserController.class);

	@GetMapping
	public ResponseEntity<List<UserResponse>> getAllUsers(){
		List<UserResponse> users = userService.getAllUsers();
		return ResponseEntity.status(HttpStatus.OK).body(users);
	}

	@GetMapping("/{userId}")
	public ResponseEntity<UserResponse> getUser(@PathVariable String userId){
		
		logger.info("Request received for user: {}", userId);
		//logger.trace("This is a detailed Trace level log.");
		
		Optional<UserResponse> user =  userService.getUser(userId);
		return user.map((x)->ResponseEntity.ok(x)).orElseGet(()->ResponseEntity.badRequest().build());
	}

	@PostMapping
	public ResponseEntity<String> addUser(@RequestBody UserRequest userRequest){
		String response = userService.createUser(userRequest);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	@PutMapping("/{userId}")
	public ResponseEntity<String> updateUser(@PathVariable String userId, @RequestBody UserRequest newUser){

		String response = userService.updateUser(userId, newUser);
		return response==null?ResponseEntity.notFound().build():ResponseEntity.ok(response);
	}
}