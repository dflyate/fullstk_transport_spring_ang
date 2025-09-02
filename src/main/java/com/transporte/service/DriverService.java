package com.transporte.service;

import java.util.List;

import com.transporte.dto.DriverDTO;
import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.VehicleDriverDTO;

public interface DriverService {

	List<DriverDTO> findAllByVehicle(Long vehicleId);
	DriverDTO findById(Long id);
	MessageResponseDTO create(DriverDTO dto);
	MessageResponseDTO affiliate(VehicleDriverDTO dto);
	MessageResponseDTO disaffiliate(Long driverAffiliateId);
	MessageResponseDTO update(DriverDTO dto);
	MessageResponseDTO delete(Long id);
}
