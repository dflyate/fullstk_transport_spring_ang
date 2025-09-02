package com.transporte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.transporte.model.Driver;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long>{

	@Query("SELECT v "
			+ "FROM Driver v "
			+ "JOIN v.vehicleLinks a "
			+ "WHERE a.vehicle.id = :id "
			+ "AND a.disaffiliationDate IS NULL")
	List<Driver> findByVehicleId(Long id);
	
	@Query("SELECT CASE WHEN COUNT(va) > 0 THEN true ELSE false END "
			+ "FROM Driver v "
			+ "LEFT JOIN v.vehicleLinks va "
			+ "WHERE v.id = :id")
	Boolean hasVehicles(@Param("id") Long id);
}
