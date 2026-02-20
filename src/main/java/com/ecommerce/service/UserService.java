package com.ecommerce.service;

import org.springframework.stereotype.Service;
import com.ecommerce.entity.User;

@Service
public interface UserService {

	User registerUser(User user);
	User authenticateUser(String email, String password);
	User findUserByUserName(String userName);
	User findUserByEmail(String email);
	User updateUser(User user);
	void deleteUser(Long userId);
	

}
