package com.transporte.service;

import com.transporte.dto.LegalRepresentativeDTO;
import com.transporte.dto.MessageResponseDTO;

public interface LegalRepresentativeService {
	
	LegalRepresentativeDTO findById(Long id);
	MessageResponseDTO create(LegalRepresentativeDTO dto);
	MessageResponseDTO update(LegalRepresentativeDTO dto);
	MessageResponseDTO delete(Long id);
}
