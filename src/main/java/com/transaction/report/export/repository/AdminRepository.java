package com.transaction.report.export.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transaction.report.export.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
	Optional<Admin> findByUserNameAndMerchantMasterIdAndPrifixAndUserTypeAndIsActive(
            String userName,
            Long merchantMasterId,
            String prifix,
            String userType,
            boolean isActive
    );
}
