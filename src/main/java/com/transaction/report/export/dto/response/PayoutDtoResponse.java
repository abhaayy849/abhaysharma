package com.transaction.report.export.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PayoutDtoResponse {
	
	private String fullName;
	private String accountNumber;
	private String ifscCode;
	private String email;
	
	private String mobileNo;
	
	private String category;
	
	private String amount;
	
	private String upi;
	private String payoutStatus;
	private String rrn;
	private String transferType;
	
	private String payoutFor;
	
	private String referenceId;
	
	private String txnStatus;
	
	private String txnId;
	
	
	private String createdDate;
	
	private String createdTime;
	
private String txnRequestTime;
	
private Integer callbackAttempt=0;

private String txnResponseTime;

private String merchantcallbackResponse;

private String callbackReceiveTime;

private String  callbackSendTime;	


private String merchantcallbackResponseTime;

private String json;
private String callbackJson;
private String remark;


private BigDecimal deductionChargesPerTxn;



}
