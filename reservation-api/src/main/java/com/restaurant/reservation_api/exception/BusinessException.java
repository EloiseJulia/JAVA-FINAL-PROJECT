package com.restaurant.reservation_api.exception;

public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private Integer code;

    private String message;

    public BusinessException() {
        super();
    }

    /**
     * only message constructor
     * 
     * @param message
     */
    public BusinessException(String message) {
        super(message);
        this.message = message;
    }

    /**
     * constractor with code and message
     * 
     * @param code
     * @param message
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * Constractor[1](@ref)
     * 
     * @param message
     * @param cause
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    /**
     * constractor with code,message and cause
     * 
     * @param code
     * @param message
     * @param cause
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
