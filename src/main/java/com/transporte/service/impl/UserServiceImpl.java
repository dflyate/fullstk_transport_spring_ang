package com.transporte.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.TransportCompanyDTO;
import com.transporte.dto.UserDTO;
import com.transporte.mapper.UserMapper;
import com.transporte.model.TransportCompany;
import com.transporte.model.User;
import com.transporte.repository.TransportCompanyRepository;
import com.transporte.repository.UserRepository;
import com.transporte.service.TransportCompanyService;
import com.transporte.service.UserService;
import com.transporte.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService{
	
	private final UserRepository repository;
	private final UserMapper mapper;
	private final PasswordEncoder passwordEncoder;
	
	private final TransportCompanyService transportCompanyService;
	private final TransportCompanyRepository transportCompanyRepository;
	
	@Override
	@Transactional(readOnly = true)
	public List<UserDTO> findAll() {
		log.info(Constants.FETCHING_ALL , Constants.USERS);
		List<UserDTO> list = repository.findAll().stream().map(mapper::toDTO).collect(Collectors.toList());
		log.info(Constants.FOUND, list.size(), Constants.USERS);
		return list;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDTO findById(Long id) {
		log.info(Constants.FETCHING_BY_ID, Constants.USER, id);
		User entity = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.USER, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});
		log.info(Constants.FOUND, Constants.USER, entity.getId());
		return mapper.toDTO(entity);
	}

	@Override
	@Transactional
	public MessageResponseDTO create(UserDTO dto) {
		dto.setPassword(passwordEncoder.encode(dto.getPassword()));
		log.info(Constants.CREATING_NEW, Constants.USER, dto.getUsername());
		dto.setId(null);
		User entity = mapper.toEntity(dto);
		entity.setTransportCompany(findTransportCompanyForUser(dto.getTransportCompanyid()));
		
		User saved = repository.save(entity);
		
		log.info(Constants.CREATED, Constants.USER, saved.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO update(UserDTO dto) {
		Long id = dto.getId();
		dto.setPassword(passwordEncoder.encode(dto.getPassword()));
		log.info(Constants.UPDATING, Constants.USER, id);

		User existing = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.USER, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});

		User updatedEntity = mapper.toEntity(dto);
		updatedEntity.setId(existing.getId());
		updatedEntity.setTransportCompany(findTransportCompanyForUser(dto.getTransportCompanyid()));
		
		User saved = repository.save(updatedEntity);
		log.info(Constants.UPDATED, Constants.USER, saved.getId());
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO delete(Long id) {
		log.info(Constants.DELETING, Constants.USER, id);
		
		User existing = findByTransportCompanyId(id);
		
		TransportCompany transportCompanyEntity = findTransportCompany(id);
		
		transportCompanyEntity.setUser(null);
		TransportCompany saved = transportCompanyRepository.save(transportCompanyEntity);
		log.info(Constants.CREATED, Constants.TRANSPORT_COMPANY, saved.getId());
		
		repository.deleteById(existing.getId());
		log.info(Constants.DELETING, Constants.USER, id);
		return new MessageResponseDTO(Constants.DELETED_SPA);
	}
	
	private TransportCompany findTransportCompanyForUser(Long id) {
		TransportCompanyDTO transportCompanyDTO = transportCompanyService.findById(id);
		TransportCompany transportCompany = new TransportCompany();
		transportCompany.setId(transportCompanyDTO.getId());
		return transportCompany;
	}
	
	private User findByTransportCompanyId(Long id) {
		
		TransportCompany entity = findTransportCompany(id);
		
		User userEntity = entity.getUser();
		if(userEntity == null) {
			log.warn(Constants.NOT_FOUND_BY_OTHER_ENTITY_ID, Constants.USER, Constants.TRANSPORT_COMPANY, id);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		return userEntity;
	}
	
	private TransportCompany findTransportCompany(Long id) {
		
		TransportCompany entity = transportCompanyRepository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.TRANSPORT_COMPANY, id);
			throw new NoSuchElementException(Constants.TRANSPORT_COMPANY_NOT_FOUND_SPA);
		});
		log.info(Constants.FOUND, Constants.TRANSPORT_COMPANIES, entity.getId());
		return entity;
	}

}
