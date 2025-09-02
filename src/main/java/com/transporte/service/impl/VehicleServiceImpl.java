package com.transporte.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.TransportCompanyDTO;
import com.transporte.dto.VehicleAffiliationDTO;
import com.transporte.dto.VehicleDTO;
import com.transporte.mapper.VehicleAffiliationMapper;
import com.transporte.mapper.VehicleMapper;
import com.transporte.model.Vehicle;
import com.transporte.model.VehicleAffiliation;
import com.transporte.repository.VehicleAffiliationRepository;
import com.transporte.repository.VehicleRepository;
import com.transporte.service.TransportCompanyService;
import com.transporte.service.VehicleService;
import com.transporte.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService{
	
	private final TransportCompanyService transportCompanyService;
	
	private final VehicleRepository repository;
	private final VehicleAffiliationRepository vehicleAffiliationRepository;
	
	private final VehicleMapper mapper;
	private final VehicleAffiliationMapper vehicleAffiliationMapper;

	@Override
	@Transactional(readOnly = true)
	public List<VehicleDTO> findAllByTransportCompany(Long transportCompanyId) {
		log.info(Constants.FETCHING_ALL , Constants.VEHICLES);
		List<VehicleDTO> list = repository.findByTransportCompanyId(transportCompanyId).stream().map(mapper::toDTO).collect(Collectors.toList());
		log.info(Constants.FOUND, list.size(), Constants.VEHICLES);
		return list;
	}

	@Override
	@Transactional(readOnly = true)
	public VehicleDTO findById(Long id) {
		log.info(Constants.FETCHING_BY_ID, Constants.VEHICLES, id);
		Vehicle entity = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.VEHICLE, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});
		log.info(Constants.FOUND, Constants.VEHICLES, entity.getId());
		return mapper.toDTO(entity);
	}

	@Override
	@Transactional
	public MessageResponseDTO create(VehicleDTO dto) {
		log.info(Constants.CREATING_NEW, Constants.VEHICLES, dto.getBrand());
		dto.setId(null);
		Vehicle entity = mapper.toEntity(dto);
		Vehicle saved = repository.save(entity);
		
		log.info(Constants.CREATED, Constants.VEHICLES, saved.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO update(VehicleDTO dto) {
		Long id = dto.getId();
		log.info(Constants.UPDATING, Constants.VEHICLE, id);

		Vehicle existing = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.VEHICLE, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});

		Vehicle updatedEntity = mapper.toEntity(dto);
		updatedEntity.setId(existing.getId());
		Vehicle saved = repository.save(updatedEntity);
		log.info(Constants.UPDATED, Constants.VEHICLE, saved.getId());
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO delete(Long id) {
        log.info(Constants.DELETING, Constants.VEHICLE, id);
		
		if(!repository.existsById(id)) {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.VEHICLE, id);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		
		if(Boolean.TRUE.equals(repository.hasAffiliationOrDrivers(id))) {
			log.warn("This vehicle is related to transportation companies and/or drivers");
			throw new NoSuchElementException("Este vehículo tiene relación con empresas de transporte y/o conductores.");
		}
		
		repository.deleteById(id);
		log.info(Constants.DELETING, Constants.VEHICLE, id);
		return new MessageResponseDTO(Constants.DELETED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO affiliate(VehicleAffiliationDTO dto) {
		dto.setAffiliationDate(LocalDateTime.now());
		VehicleDTO vehicleDTO = findById(dto.getVehicleId());
		TransportCompanyDTO transportCompanyDTO = transportCompanyService.findById(dto.getTransportCompanyId());
		
		if(vehicleDTO == null || transportCompanyDTO == null) {
			log.warn("The selected company and/or vehicle does not exist");
			throw new NoSuchElementException("La empresa y/o vehículo seleccionado no existe(n)");
		}
		
		if(vehicleAffiliationRepository.findByCompanyAndVehicle(dto.getTransportCompanyId(), dto.getVehicleId()).isPresent()) {
			log.warn("The requested relationship already exists");
			throw new IllegalArgumentException("La relación solicitada ya existe");
		}
		
		VehicleAffiliation vehicleAffiliation = vehicleAffiliationMapper.toEntity(dto);
		vehicleAffiliationRepository.save(vehicleAffiliation);
		log.info(Constants.CREATED, Constants.VEHICLE_AFFILIATION, vehicleAffiliation.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}
	
	@Override
	@Transactional
	public MessageResponseDTO disaffiliate(Long vehicleAffiliateId) {
        log.info(Constants.UPDATING, Constants.VEHICLE_AFFILIATION, vehicleAffiliateId);
		
		if(!vehicleAffiliationRepository.existsById(vehicleAffiliateId)) {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.VEHICLE_AFFILIATION, vehicleAffiliateId);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		
		vehicleAffiliationRepository.updateDisaffiliationDate(LocalDateTime.now(), vehicleAffiliateId);
		log.info(Constants.UPDATING, Constants.VEHICLE_AFFILIATION, vehicleAffiliateId);
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}
	

}
