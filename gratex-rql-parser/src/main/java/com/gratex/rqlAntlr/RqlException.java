package com.gratex.rqlAntlr;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;

public class RqlException extends RuntimeException implements ErrorResponse {
	private static final long serialVersionUID = 1L;

	public RqlException() {
		super();
	}

	int httpStatus = 400;

	String errorCode = null;

	private final ProblemDetail body = ProblemDetail.forStatus(httpStatus);

	public int getHttpStatus() {
		return httpStatus;
	}

	public RqlException httpStatus(int code){
		this.httpStatus = code;
		body.setStatus(code);
		return this;
	}

	@Override
	public HttpStatusCode getStatusCode() {
		return HttpStatusCode.valueOf(httpStatus);
	}

	@Override
	public ProblemDetail getBody() {
		return body;
	}

	/**
	 * Maps {@code errorCode} to the {@code detailMessageCode} used by Spring's
	 * {@link ErrorResponse} for {@link org.springframework.context.MessageSource} resolution.
	 * Falls back to the default code derived from the class name when no errorCode is set.
	 */
	@Override
	public String getDetailMessageCode() {
		if (errorCode != null) {
			return errorCode;
		}
		return ErrorResponse.getDefaultDetailMessageCode(getClass(), null);
	}

	public RqlException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	public RqlException(String message, Throwable cause) {
		super(message, cause);
	}

	public RqlException(String message) {
		super(message);
	}

	public RqlException errorCode(String errorCode) {
		this.errorCode = errorCode;
		return this;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public RqlException(Throwable cause) {
		super(cause);
	}	
	
}
