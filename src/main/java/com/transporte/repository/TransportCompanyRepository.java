package com.transporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.transporte.model.TransportCompany;

@Repository
public interface TransportCompanyRepository extends JpaRepository<TransportCompany, Long>{

}
