package com.transaction.report.export.util;

public final class AppConstant {
	private AppConstant() {}

	 public static final String PAYIN_COLUMNS = """
	 				 id,
	 				 mid,
	 				 txn_id,
	 				 order_no,
	 				 processor_txn_id,
	 				 sid,
	 				
	 				 amount,
	 				 actual_amount,
	 				 currency,
	 				
	 				 txn_status,
	 				 txn_resp_code,
	 				 evok_resp_code,
	 			     settlement_status,
	 			     hold_status,
	 				 deposit_status,
	 				 refund_status,
	 				 success,
	 		
	 		
	 				 txn_date,
	 				 response_date,
	 				 s2s_date,
	 		
	 		
	 				 processor,
	 				 payment_type,
	 				 terminal_id,
	 			     evok_txn_code,
	 			    
	 			     firstname,
	 			     name,
	 			     email,
	 			     mobile_no,
	 				 user_vpa,
	 				 customer_vpa,
	 				 customer_ip,
	 				 customer_ifsc,
	 				 customer_location,
	 					 
	 			     bank_location,
	 				 cust_ref_no,
	 				 resp_url,
	 		
	 				
	 				
	 				 s2s_count,
	 				 s2s_status,
	 				
	 				 domain,
	 				 user_id,
	 				 date_of_reg,
	 				
	 				  remark,
	 				 
	 				  udf1,
	 				  udf2,
	 				  udf3,
	 				  udf4,
	 				  udf5,
	 				  udf6,
	 		
	 				  sent_to_bank_date,
	 				  ack_from_bank_date,
	 				  qr_sent_to_merchant_date,
	 				  callback_sent_to_merchant_date,
	 				  ack_received_from_merchant_date""";
	 
	 public static final String PAYOUT_COLUMNS =
		        "id,mid,reference_id,payout_master_id,txn_id,rrn,payment_ref_no," +
		        "name,email,category,mobile," +
		        "bank_name,account_number,ifsc_code,branch_name,upi," +
		        "virtual_account_number,virtual_ifsc_codel," +
		        "amount,remark,payout_for,payout_through,transfer_type," +
		        "payout_status,txn_status,txn_message,status_code,payment_by,mode_of_transfer," +
		        "request_route," +
		        "deduction_charges_per_txn," +
		        "txn_request_time,txn_response_time,callback_receive_time,callback_send_time," +
		        "merchant_callback_response_time,create_date_time,update_date_time," +
		        "udf1,udf2,udf3,udf4,udf5";
	 public static final String SETTLEMENT_COLUMNS =
		        "id,mid,order_no,txn_id,sid," +
		        "collection_method,vpa,terminal_id,txn_status,resp_code," +
		        "payin_amount,service_chanrge,service_charge_amount,gst_amount,hold_amount,deposoit_amount," +
		        "gst,hold_percentage,deposit_percentage," +
		        "net_amount,settle_to_wallet," +
		        "remark,create_date_time,updated_date_time";
	 public static final String WITHDRAWAL_COLUMNS =
		        "withdrawal_id,utr,mid," +
		        "transaction_date,status,transfer_type,transfer_mode,virtual_account_type,is_withdrawal_manual,is_deposite_for_payout,remark," +
		        "amount,actual_amount,service_charge,gst_charge," +
		        "ifsc,virtual_account_number,bank_name," +
		        "create_date_time,create_by,updated_date_time";


}
