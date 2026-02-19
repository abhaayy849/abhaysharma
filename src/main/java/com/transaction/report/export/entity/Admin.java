package com.transaction.report.export.entity;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString
@Table(name="admin")
public class Admin  {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(name = "name")
	private String name;
	@Column(name = "username")
	private String userName;
	
	@Column(name = "password")
	private String password;
	
	@Column(name = "email")
	private String emailId;
	
	@Column(name = "mobileNumber")
	private String mobileNo;
	
	@Column(name = "prifix")
	private String prifix;
	
	@Column(name = "master_merchant_id")
	private Long merchantMasterId;
	
	@Column(name = "is_active")
	private boolean isActive;
	
	@Column(name = "user_type")
	private String userType;
	
	@Column(name = "pass_phase")
	private String passPhase;

	
}
