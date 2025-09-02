package com.transporte.service;

import java.util.List;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.TransportCompanyDTO;

public interface TransportCompanyService {
	
	List<TransportCompanyDTO> findAll();
	TransportCompanyDTO findById(Long id);
	MessageResponseDTO create(TransportCompanyDTO dto);
	MessageResponseDTO update(TransportCompanyDTO dto);
	MessageResponseDTO delete(Long id);

}
