package com.ecomm.user.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecomm.user.dto.AddressDto;
import com.ecomm.user.dto.UserRequest;
import com.ecomm.user.dto.UserResponse;
import com.ecomm.user.model.Address;
import com.ecomm.user.model.User;
import com.ecomm.user.repository.UserRepository;

@Service
public class UserService {
	
	
	private final UserRepository userRepository;
	
	private UserResponse mapToUserResponse(User user) {
		UserResponse userResponse = new UserResponse();
		userResponse.setId(String.valueOf(user.getId()));
		userResponse.setFirstName(user.getFirstName());
		userResponse.setLastName(user.getLastName());
		userResponse.setEmail(user.getEmail());
		userResponse.setPhone(user.getPhone());
		userResponse.setRole(user.getRole());
		if(user.getAddress()!=null) {
			Address address = user.getAddress();
			AddressDto addressDto = new AddressDto();
			addressDto.setStreet(address.getStreet());
			addressDto.setCity(address.getCity());
			addressDto.setState(address.getState());
			addressDto.setCountry(address.getCountry());
			addressDto.setZipCode(address.getZipCode());
			userResponse.setAddress(addressDto);
		}
		return userResponse;
	}
	
	private void updateUserFromRequest(User user, UserRequest userRequest) {
		user.setFirstName(userRequest.getFirstName());
		user.setLastName(userRequest.getLastName());
		user.setEmail(userRequest.getEmail());
		user.setPhone(userRequest.getPhone());
		if(userRequest.getAddress()!=null) {
			Address address = user.getAddress();
			if(address==null) address = new Address();
			AddressDto addressDto = userRequest.getAddress();
			address.setStreet(addressDto.getStreet());
			address.setCity(addressDto.getCity());
			address.setState(addressDto.getState());
			address.setCountry(addressDto.getCountry());
			address.setZipCode(addressDto.getZipCode());
			user.setAddress(address);
		}
	}
	
	@Autowired
	public UserService(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}
	
	@Transactional
	public List<UserResponse> getAllUsers() {
		List<User> users = userRepository.findAll();
		return users.stream().map(user -> mapToUserResponse(user)).collect(Collectors.toList());
	}

	@Transactional
	public String createUser(UserRequest userRequest) {
		User user = new User();
		updateUserFromRequest(user, userRequest);
		userRepository.save(user);
		return "user added successfully";
	}
	
	@Transactional
	public Optional<UserResponse> getUser(String userId) {
		Optional<User> user = userRepository.findById(userId);  
		return user.map(x -> mapToUserResponse(x));
	}
	@Transactional
	public String updateUser(String userId, UserRequest newUser) {
		
		Optional<User> optionalUser = userRepository.findById(userId);
		if (optionalUser.isPresent()) {
	        User user = optionalUser.get();
	        user.setFirstName(newUser.getFirstName());
	        user.setLastName(newUser.getLastName());
	        user.setEmail(newUser.getEmail());
	        user.setPhone(newUser.getPhone());
	        if(newUser.getAddress()!=null) {
	        	Address address = new Address();
	        	address.setStreet(newUser.getAddress().getStreet());
	        	address.setCity(newUser.getAddress().getCity());
	        	address.setState(newUser.getAddress().getState());
	        	address.setCountry(newUser.getAddress().getCountry());
	        	address.setZipCode(newUser.getAddress().getZipCode());
	        	user.setAddress(address);
	        }
	        userRepository.save(user); //To persist the changes made on the user object
	        return "User updated Successfully";
	    } else {
	        return null;
	    }
	}
}
