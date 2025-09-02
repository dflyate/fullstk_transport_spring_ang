package com.transporte.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.transporte.dto.LegalRepresentativeDTO;
import com.transporte.dto.MessageResponseDTO;
import com.transporte.service.LegalRepresentativeService;
import com.transporte.validation.ConsultParametersFirstGroupValidation;
import com.transporte.validation.ConsultParametersSecondGroupValidation;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/legal-representative")
@RequiredArgsConstructor
public class LegalRepresentativeController {
	
	private final LegalRepresentativeService service;
	
	@PostMapping
	public ResponseEntity<MessageResponseDTO> create(@Validated(ConsultParametersFirstGroupValidation.class) @RequestBody LegalRepresentativeDTO dto){
		return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<LegalRepresentativeDTO> getById(@PathVariable Long id) {
		return ResponseEntity.ok(service.findById(id));
	}
	
	@PutMapping
	public ResponseEntity<MessageResponseDTO> update(@Validated(ConsultParametersSecondGroupValidation.class) @RequestBody LegalRepresentativeDTO dto ) {
		return ResponseEntity.ok(service.update(dto));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<MessageResponseDTO> delete(@PathVariable Long id) {
		return ResponseEntity.ok(service.delete(id));
	}

}
