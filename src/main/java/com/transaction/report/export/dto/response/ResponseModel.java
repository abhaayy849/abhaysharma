package com.transaction.report.export.dto.response;

	import lombok.AllArgsConstructor;
	import lombok.Builder;
	import lombok.Data;
	import lombok.NoArgsConstructor;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@Builder
	public class ResponseModel<T> {

	    private String message;
	    private String status;
	    private int statusCode;
	    private T data;
	    private Object duplicateData;
	    private Long size;

	    public ResponseModel(T data, String message, String status, int statusCode) {
	        super();
	        this.message = message;
	        this.status = status;
	        this.statusCode = statusCode;
	        this.data = data;

	    }

	    public ResponseModel(String message, String status, int statusCode, T data, Long size) {
	        super();
	        this.message = message;
	        this.status = status;
	        this.statusCode = statusCode;
	        this.data = data;
	        this.size = size;
	    }


	    public ResponseModel(String message, String status, int statusCode ){
	        super();
	        this.message = message;
	        this.status = status;
	        this.statusCode = statusCode;
	    }

}
