package com.transporte.service;

import java.util.List;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.VehicleAffiliationDTO;
import com.transporte.dto.VehicleDTO;

public interface VehicleService {
	
	List<VehicleDTO> findAllByTransportCompany(Long transportCompanyId);
	VehicleDTO findById(Long id);
	MessageResponseDTO create(VehicleDTO dto);
	MessageResponseDTO update(VehicleDTO dto);
	MessageResponseDTO affiliate(VehicleAffiliationDTO dto);
	MessageResponseDTO disaffiliate(Long vehicleAffiliateId);
	MessageResponseDTO delete(Long id);

}
