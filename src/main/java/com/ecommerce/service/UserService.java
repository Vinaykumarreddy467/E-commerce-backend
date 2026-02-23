package com.ecommerce.service;

import com.ecommerce.entity.User;

import jakarta.annotation.Nullable;


public interface UserService {

	User registerUser(User user);
	User authenticateUser(String email, String password);
	User findUserByUserName(String userName);
	User findUserByEmail(String email);
	User updateUser(User user);
	void deleteUser(Long userId);
	@Nullable
	User findUserById(Long id);
	

}
