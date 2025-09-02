package com.transporte.service.impl;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transporte.dto.LegalRepresentativeDTO;
import com.transporte.dto.MessageResponseDTO;
import com.transporte.mapper.LegalRepresentativeMapper;
import com.transporte.model.LegalRepresentative;
import com.transporte.model.TransportCompany;
import com.transporte.repository.LegalRepresentativeRepository;
import com.transporte.repository.TransportCompanyRepository;
import com.transporte.service.LegalRepresentativeService;
import com.transporte.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LegalRepresentativeServiceImpl implements LegalRepresentativeService{

	private final LegalRepresentativeRepository repository;
	private final TransportCompanyRepository transportCompanyRepository;
	private final LegalRepresentativeMapper mapper;

	@Override
	@Transactional(readOnly = true)
	public LegalRepresentativeDTO findById(Long id) {
		log.info(Constants.FETCHING_BY_ID, Constants.LEGAL_REPRESENTATIVES, id);
		LegalRepresentative legalRepresentativeEntity = findByTransportCompanyId(id);
		return mapper.toDTO(legalRepresentativeEntity);
	}

	@Override
	@Transactional
	public MessageResponseDTO create(LegalRepresentativeDTO dto) {
		log.info(Constants.CREATING_NEW, Constants.LEGAL_REPRESENTATIVE, dto.getFullName());
		
		TransportCompany transportCompanyEntity = findTransportCompany(dto.getTransportCompanyId());
		
		LegalRepresentative legalRepresentativeEntity = transportCompanyEntity.getLegalRepresentative();
		if(legalRepresentativeEntity != null) {
			log.warn("The company already has a legal representative");
			throw new NoSuchElementException("La empresa ya tiene un representante legal");
		}
		
		dto.setId(null);
		LegalRepresentative entity = mapper.toEntity(dto);
		LegalRepresentative saved = repository.save(entity);
		log.info(Constants.CREATED, Constants.LEGAL_REPRESENTATIVE, saved.getId());
		
		transportCompanyEntity.setLegalRepresentative(saved);
		transportCompanyRepository.save(transportCompanyEntity);
		log.info(Constants.UPDATED, Constants.TRANSPORT_COMPANY, saved.getId());
		return new MessageResponseDTO(Constants.CREATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO update(LegalRepresentativeDTO dto) {
		Long id = dto.getId();
		log.info(Constants.UPDATING, Constants.LEGAL_REPRESENTATIVE, id);

		LegalRepresentative existing = findByTransportCompanyId(id);

		LegalRepresentative updatedEntity = mapper.toEntity(dto);
		updatedEntity.setId(existing.getId());
		LegalRepresentative saved = repository.save(updatedEntity);
		log.info(Constants.UPDATED, Constants.LEGAL_REPRESENTATIVE, saved.getId());
		return new MessageResponseDTO(Constants.UPDATED_SPA);
	}

	@Override
	@Transactional
	public MessageResponseDTO delete(Long id) {
		log.info(Constants.DELETING, Constants.LEGAL_REPRESENTATIVE, id);
		
		LegalRepresentative existing = findByTransportCompanyId(id);
		
		TransportCompany transportCompanyEntity = findTransportCompany(id);
		
		transportCompanyEntity.setLegalRepresentative(null);
		TransportCompany saved = transportCompanyRepository.save(transportCompanyEntity);
		log.info(Constants.CREATED, Constants.TRANSPORT_COMPANY, saved.getId());
		
		
		repository.deleteById(existing.getId());
		log.info(Constants.DELETING, Constants.LEGAL_REPRESENTATIVE, id);
		return new MessageResponseDTO(Constants.DELETED_SPA);
	}
	
	private LegalRepresentative findByTransportCompanyId(Long id) {
		
		TransportCompany entity = findTransportCompany(id);
		
		LegalRepresentative legalRepresentativeEntity = entity.getLegalRepresentative();
		if(legalRepresentativeEntity == null) {
			log.warn(Constants.NOT_FOUND_BY_OTHER_ENTITY_ID, Constants.LEGAL_REPRESENTATIVE, Constants.TRANSPORT_COMPANY, id);
			throw new NoSuchElementException(Constants.NOT_FOUND_SPA);
		}
		return legalRepresentativeEntity;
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
