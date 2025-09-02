package com.transporte.service;

import java.util.List;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.UserDTO;

public interface UserService {

	List<UserDTO> findAll();
	UserDTO findById(Long id);
	MessageResponseDTO create(UserDTO dto);
	MessageResponseDTO update(UserDTO dto);
	MessageResponseDTO delete(Long id);
}
