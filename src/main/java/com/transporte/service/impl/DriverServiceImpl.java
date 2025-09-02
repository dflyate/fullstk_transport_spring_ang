package com.transporte.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transporte.dto.DriverDTO;
import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.VehicleDTO;
import com.transporte.dto.VehicleDriverDTO;
import com.transporte.mapper.DriverMapper;
import com.transporte.mapper.VehicleDriverMapper;
import com.transporte.model.Driver;
import com.transporte.model.VehicleDriver;
import com.transporte.repository.DriverRepository;
import com.transporte.repository.VehicleDriverRepository;
import com.transporte.service.DriverService;
import com.transporte.service.VehicleService;
import com.transporte.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverServiceImpl implements DriverService{
	
	private final VehicleService vehicleService;

	private final DriverRepository repository;
	private final VehicleDriverRepository vehicleDriverRepository;
	
	private final DriverMapper mapper;
	private final VehicleDriverMapper vehicleDriverMapper;
	
	@Override
	@Transactional(readOnly = true)
	public List<DriverDTO> findAllByVehicle(Long vehicleId) {
		log.info(Constants.FETCHING_ALL , Constants.DRIVERS);
		List<DriverDTO> list = repository.findByVehicleId(vehicleId).stream().map(mapper::toDTO).collect(Collectors.toList());
		log.info(Constants.FOUND, list.size(), Constants.DRIVERS);
		return list;
	}

	@Override
	@Transactional(readOnly = true)
	public DriverDTO findById(Long id) {
		log.info(Constants.FETCHING_BY_ID, Constants.DRIVERS, id);
		Driver entity = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.DRIVER, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});
		log.info(Constants.FOUND, Constants.DRIVERS, entity.getId());
		return mapper.toDTO(entity);
	}

	@Override
	@Transactional
	public MessageResponseDTO create(DriverDTO dto) {
		log.info(Constants.CREATING_NEW, Constants.DRIVERS, dto.getFullName());
		dto.setId(null);
		Driver entity = mapper.toEntity(dto);
		Driver saved = repository.save(entity);
		
		log.info(Constants.CREATED, Constants.DRIVERS, saved.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO update(DriverDTO dto) {
		Long id = dto.getId();
		log.info(Constants.UPDATING, Constants.DRIVER, id);

		Driver existing = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.DRIVER, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});

		Driver updatedEntity = mapper.toEntity(dto);
		updatedEntity.setId(existing.getId());
		Driver saved = repository.save(updatedEntity);
		log.info(Constants.UPDATED, Constants.DRIVER, saved.getId());
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO delete(Long id) {
		log.info(Constants.DELETING, Constants.DRIVER, id);
		
		if(!repository.existsById(id)) {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.DRIVER, id);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		
		if(Boolean.TRUE.equals(repository.hasVehicles(id))) {
			log.warn("This driver is related to one or more vehicles");
			throw new NoSuchElementException("Este conductor tiene relación con uno o varios vehículos");
		}
		
		repository.deleteById(id);
		log.info(Constants.DELETING, Constants.DRIVER, id);
		return new MessageResponseDTO(Constants.DELETED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO affiliate(VehicleDriverDTO dto) {
		dto.setAffiliationDate(LocalDateTime.now());
		VehicleDTO vehicleDTO = vehicleService.findById(dto.getVehicleId());
		DriverDTO driverDTO = findById(dto.getDriverId());
		
		if(vehicleDTO == null || driverDTO == null) {
			log.warn("The selected driver and/or vehicle does not exist");
			throw new NoSuchElementException("El conductor y/o vehículo seleccionado no existe(n)");
		}
		
		if(vehicleDriverRepository.findbyVehicleAndDriver(dto.getVehicleId(), dto.getDriverId()).isPresent()) {
			log.warn("The requested relationship already exists");
			throw new IllegalArgumentException("La relación solicitada ya existe");
		}
		
		VehicleDriver vehicleDriver = vehicleDriverMapper.toEntity(dto);
		vehicleDriverRepository.save(vehicleDriver);
		log.info(Constants.CREATED, Constants.DRIVER_AFFILIATION, vehicleDriver.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO disaffiliate(Long driverAffiliateId) {
		 log.info(Constants.UPDATING, Constants.DRIVER_AFFILIATION, driverAffiliateId);
			
		if(!vehicleDriverRepository.existsById(driverAffiliateId)) {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.DRIVER_AFFILIATION, driverAffiliateId);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		
		vehicleDriverRepository.updateDisaffiliationDate(LocalDateTime.now(), driverAffiliateId);
		log.info(Constants.UPDATING, Constants.DRIVER_AFFILIATION, driverAffiliateId);
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

}
