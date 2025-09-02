package com.transporte.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transporte.dto.MessageResponseDTO;
import com.transporte.dto.TransportCompanyDTO;
import com.transporte.mapper.TransportCompanyMapper;
import com.transporte.model.TransportCompany;
import com.transporte.repository.TransportCompanyRepository;
import com.transporte.service.TransportCompanyService;
import com.transporte.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransportCompanyServiceImpl implements TransportCompanyService {

	private final TransportCompanyRepository repository;
	private final TransportCompanyMapper mapper;

	@Override
	@Transactional(readOnly = true)
	public List<TransportCompanyDTO> findAll() {
		log.info(Constants.FETCHING_ALL , Constants.TRANSPORT_COMPANIES);
		List<TransportCompanyDTO> list = repository.findAll().stream().map(mapper::toDTO).collect(Collectors.toList());
		log.info(Constants.FOUND, list.size(), Constants.TRANSPORT_COMPANIES);
		return list;
	}

	@Override
	@Transactional(readOnly = true)
	public TransportCompanyDTO findById(Long id) {
		log.info(Constants.FETCHING_BY_ID, Constants.TRANSPORT_COMPANIES, id);
		TransportCompany entity = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.TRANSPORT_COMPANY, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});
		log.info(Constants.FOUND, Constants.TRANSPORT_COMPANIES, entity.getId());
		return mapper.toDTO(entity);

	}

	@Override
	@Transactional
	public MessageResponseDTO create(TransportCompanyDTO dto) {
		log.info(Constants.CREATING_NEW, Constants.TRANSPORT_COMPANY, dto.getFullName());
		dto.setId(null);
		TransportCompany entity = mapper.toEntity(dto);
		TransportCompany saved = repository.save(entity);
		
		log.info(Constants.CREATED, Constants.TRANSPORT_COMPANY, saved.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO update(TransportCompanyDTO dto) {
		Long id = dto.getId();
		log.info(Constants.UPDATING, Constants.TRANSPORT_COMPANY, id);

		TransportCompany existing = repository.findById(id).orElseThrow(() -> {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.TRANSPORT_COMPANY, id);
			return new NoSuchElementException(Constants.NOT_FOUND_SPA);
		});

		TransportCompany updatedEntity = mapper.toEntity(dto);
		updatedEntity.setId(existing.getId());
		TransportCompany saved = repository.save(updatedEntity);
		log.info(Constants.UPDATED, Constants.TRANSPORT_COMPANY, saved.getId());
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO delete(Long id) {
		log.info(Constants.DELETING, Constants.TRANSPORT_COMPANY, id);
		
		if(!repository.existsById(id)) {
			log.warn(Constants.NOT_FOUND_BY_ID, Constants.TRANSPORT_COMPANY, id);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		
		repository.deleteById(id);
		log.info(Constants.DELETING, Constants.TRANSPORT_COMPANY, id);
		return new MessageResponseDTO(Constants.DELETED_SPA);
	}

}
