package com.transaction.report.export.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.transaction.report.export.entity.MerchantPayoutRegister;

public interface MerchantPayoutRegisterRepository extends JpaRepository<MerchantPayoutRegister,Long>{
	@Query("SELECT DISTINCT m.virtualAccountNumber FROM MerchantPayoutRegister m WHERE m.virtualAccountNumber IS NOT NULL")
	List<String> findAllVirtualAccounts();

}
