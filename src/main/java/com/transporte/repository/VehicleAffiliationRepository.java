package com.transporte.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.transporte.model.VehicleAffiliation;

@Repository
public interface VehicleAffiliationRepository extends JpaRepository<VehicleAffiliation, Long>{
	List<VehicleAffiliation> findByVehicleId(Long vehicleId);
	
	@Query("SELECT va FROM VehicleAffiliation va WHERE va.company.id = :transportCompanyId AND va.vehicle.id = :vehicleId AND "
			+ "va.disaffiliationDate IS NULL")
	Optional<VehicleAffiliation> findByCompanyAndVehicle(Long transportCompanyId, Long vehicleId);
	
	@Modifying
	@Query("UPDATE VehicleAffiliation u SET u.disaffiliationDate = :disaffiliationDate WHERE u.id = :id")
	void updateDisaffiliationDate(LocalDateTime disaffiliationDate, Long id);

}
