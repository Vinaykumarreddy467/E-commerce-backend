package com.ecommerce.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;

import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.UserService;

public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;
	
	@Override
	public User registerUser(User user) {
		// TODO Auto-generated method stub
		User savedUser = userRepository.save(user);		
		return savedUser;
	}

	@Override
	public User authenticateUser(String email, String password) {
		userRepository.findAll().stream()
		.filter(user -> user.getEmail().equals(email) && user.getPassword().equals(password))
		.findFirst()
		.orElse(null);
	
		return null;
	}

	@Override
	public User findUserByUserName(String userName) {
		// TODO Auto-generated method stub
		User  user = userRepository.findByUserName(userName);
		return user;
	}

	@Override
	public User findUserByEmail(String email) {
		User user = userRepository.findByEmail(email);
				
		return user;
	}

	@Override
	public User updateUser(User user) {
		User existingUser = userRepository.findById(user.getId()).orElse(null);
		if (existingUser != null) {
			existingUser.setUsername(user.getUsername());
			existingUser.setEmail(user.getEmail());
			existingUser.setPassword(user.getPassword());
			existingUser.setAddress(user.getAddress());
			existingUser.setPhoneNumber(user.getPhoneNumber());
			
			return userRepository.save(existingUser);
		}
		return null;
	}

	@Override
	public void deleteUser(Long userId) {
		User user = userRepository.findById(userId).orElse(null);
		if (user != null) {
			userRepository.delete(user);
		}
		 else {
	            throw new RuntimeException("User with id " + userId + " not found.");
		}
		
	}

}
