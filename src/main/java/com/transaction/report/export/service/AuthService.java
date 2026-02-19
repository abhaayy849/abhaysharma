package com.transaction.report.export.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.transaction.report.export.entity.Admin;
import com.transaction.report.export.exception.UnauthorizedException;
import com.transaction.report.export.jwt.JwtUtil;
import com.transaction.report.export.repository.AdminRepository;

@Service
public class AuthService {
	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private AdminRepository adminRepository;

	public Admin authorize(String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			throw new UnauthorizedException("Missing or invalid jwt token");
		}
		String token = authHeader.substring(7);

		String username = jwtUtil.extractUsername(token);
		Long masterMerchantId = jwtUtil.extractMasterMerchantId(token);
		String prefix = jwtUtil.extractPrefix(token);
		String userType = jwtUtil.extractUserType(token);

		Optional<Admin> adminOpt = adminRepository.findByUserNameAndMerchantMasterIdAndPrifixAndUserTypeAndIsActive(
				username, masterMerchantId, prefix, userType, true);

		if (adminOpt.isEmpty()) {
			throw new UnauthorizedException("Admin not found or inactive");
		}
		return adminOpt.get();
	}

}
