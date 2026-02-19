package com.transaction.report.export.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.transaction.report.export.enumClasses.TxnStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
//@TypeDef(name = "pgsql_enum", typeClass = PostgreSQLEnumType.class)
@Entity
@Table(name = "merchant_payout_register")
@ToString
public class MerchantPayoutRegister extends Auditable<String> implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(name = "name", length = 200)
	private String fullName;

	@Column(name = "email", length = 40)
	private String email;

	@Column(name = "category", length = 50)
	private String category;

	@Column(name = "mobile", length = 11)
	private String mobile;

	@Column(name = "bank_name", length = 50)
	private String bankName;

	@Column(name = "account_number", length = 50)
	private String accountNumber;

	@Column(name = "ifsc_code", length = 50)
	private String ifscCode;

	@Column(name = "branch_name", length = 50)
	private String branchName;

	@Column(name = "upi", length = 50)
	private String upi;

	private BigDecimal amount;

	@Column(name = "mid", length = 20)
	private String mid;

	@Lob
	@Column(columnDefinition = "TEXT")
	private String remark;

	@Lob
	@Column(name = "callback_json", columnDefinition = "TEXT")
	private String callbackJson;
	
	@Column(name = "payout_status", length = 20)
	private String payoutStatus;

	@Column(name = "payout_for", length = 15)
	private String payoutFor;

	@Column(name = "excel_remark")
	private String excelRemark;

	@Column(name = "rrn")
	private String rrn;

	@Column(name = "transfer_type")
	private String transferType;

	@Column(name = "reference_id")
	private String reference;

	private String payoutThrough;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "txn_status", nullable = false)
	private TxnStatus txnStatus = TxnStatus.failure;

	@Column(name = "txn_id")
	private String txnId;

	@Column(name = "txn_message")
	private String txnMessage;

	@Column(name = "payment_ref_no")
	private String paymentReferenceNo;

	@Lob
	@Column(name = "json", columnDefinition = "TEXT")
	private String json;

	@Column(name = "mode_of_transfer")
	private String modeOfTransfer;

	@Column(name = "status_code")
	private Integer statusCode;

	private Long requestId;
	
	private String paymentBy;
	private String merchantCallbackRecived;

	@Column(name = "payout_request_from_merchant", columnDefinition = "TEXT")
	private String payoutRequestFromMerchant;

	@Lob
	@Column(columnDefinition = "TEXT")
	private String payoutRequestToProvider;
	
	private Date payoutRequestToProviderTime;
	
	@Lob
	@Column(columnDefinition = "TEXT")
	private String convertedJson;

	private String merchantcallbackResponse;

	private Integer callbackAttempt = 0;

	private String virtualAccountNumber;

	private String virtualIfscCodel;
	private String requestRoute;

	private BigDecimal deductionChargesPerTxn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "txn_request_time")
	private Date txnRequestTime;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "txn_response_time")
	private Date txnResponseTime;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "callback_receive_time")
	private Date callbackReceiveTime;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "callback_send_time")
	private Date callbackSendTime;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "merchant_callback_response_time")
	private Date merchantcallbackResponseTime;

}