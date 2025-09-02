package com.transporte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.transporte.model.Vehicle;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>{

	@Query("SELECT v "
			+ "FROM Vehicle v "
			+ "JOIN v.affiliations a "
			+ "WHERE a.company.id = :id "
			+ "AND a.disaffiliationDate IS NULL")
	List<Vehicle> findByTransportCompanyId(Long id);
	
	@Query("SELECT CASE WHEN COUNT(va) > 0 OR COUNT(vd) > 0 THEN true ELSE false END "
			+ "FROM Vehicle v "
			+ "LEFT JOIN v.affiliations va "
			+ "LEFT JOIN v.driverLinks vd "
			+ "WHERE v.id = :id")
	Boolean hasAffiliationOrDrivers(@Param("id") Long id);
}
