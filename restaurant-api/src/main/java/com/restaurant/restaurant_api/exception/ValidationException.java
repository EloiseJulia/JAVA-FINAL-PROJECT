package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.*;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Exception thrown when input validation fails
 */
public class ValidationException extends BusinessException {

    private Map<String, String> fieldErrors;

    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_ERROR);
    }

    public ValidationException(String message, String errorCode) {
        super(message, HttpStatus.BAD_REQUEST, errorCode);
    }

    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message, HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_ERROR);
        this.fieldErrors = fieldErrors;
    }

    // Factory methods for common validation scenarios

    // Restaurant validation
    public static ValidationException restaurantNameRequired() {
        return new ValidationException(
                ErrorMessages.RESTAURANT_NAME_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException restaurantAddressRequired() {
        return new ValidationException(
                ErrorMessages.RESTAURANT_ADDRESS_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException restaurantPhoneRequired() {
        return new ValidationException(
                ErrorMessages.RESTAURANT_PHONE_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException operatingHoursRequired() {
        return new ValidationException(
                ErrorMessages.RESTAURANT_OPERATING_HOURS_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    // Table validation
    public static ValidationException tableNumberPositive() {
        return new ValidationException(
                ErrorMessages.TABLE_NUMBER_POSITIVE,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException tableCapacityRange() {
        return new ValidationException(
                ErrorMessages.TABLE_CAPACITY_RANGE,
                ErrorCodes.VALIDATION_ERROR);
    }

    // Customer validation
    public static ValidationException firstNameRequired() {
        return new ValidationException(
                ErrorMessages.FIRST_NAME_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException lastNameRequired() {
        return new ValidationException(
                ErrorMessages.LAST_NAME_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException emailRequired() {
        return new ValidationException(
                ErrorMessages.EMAIL_REQUIRED,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException invalidEmailFormat(String email) {
        return new ValidationException(
                String.format(ErrorMessages.INVALID_EMAIL_FORMAT, email),
                ErrorCodes.INVALID_EMAIL_FORMAT);
    }

    public static ValidationException invalidPhoneFormat() {
        return new ValidationException(
                ErrorMessages.INVALID_PHONE_FORMAT,
                ErrorCodes.INVALID_PHONE_FORMAT);
    }

    // Reservation validation
    public static ValidationException guestsCountRange() {
        return new ValidationException(
                ErrorMessages.GUESTS_COUNT_RANGE,
                ErrorCodes.VALIDATION_ERROR);
    }

    public static ValidationException capacityExceeded(int capacity, int requested) {
        return new ValidationException(
                String.format(ErrorMessages.CAPACITY_EXCEEDED, capacity, requested),
                ErrorCodes.CAPACITY_EXCEEDED);
    }

    public static ValidationException pastReservation() {
        return new ValidationException(
                ErrorMessages.PAST_RESERVATION,
                ErrorCodes.PAST_RESERVATION);
    }

    public static ValidationException cannotBookInPast() {
        return new ValidationException(
                ErrorMessages.CANNOT_BOOK_IN_PAST,
                ErrorCodes.PAST_RESERVATION);
    }

    public static ValidationException invalidTimeSlot() {
        return new ValidationException(
                ErrorMessages.INVALID_TIME_SLOT,
                ErrorCodes.INVALID_TIME_SLOT);
    }

    public static ValidationException advanceBookingExceeded(int maxDays) {
        return new ValidationException(
                String.format(ErrorMessages.ADVANCE_BOOKING_EXCEEDED, maxDays),
                ErrorCodes.ADVANCE_BOOKING_EXCEEDED);
    }

    // Business rule violations
    public static ValidationException restaurantClosed(String dayOfWeek) {
        return new ValidationException(
                String.format(ErrorMessages.RESTAURANT_CLOSED, dayOfWeek),
                ErrorCodes.RESTAURANT_CLOSED);
    }

    public static ValidationException outsideOperatingHours() {
        return new ValidationException(
                ErrorMessages.OUTSIDE_OPERATING_HOURS,
                ErrorCodes.OUTSIDE_OPERATING_HOURS);
    }

    public static ValidationException onlyPendingCanConfirm() {
        return new ValidationException(
                ErrorMessages.ONLY_PENDING_CAN_CONFIRM,
                ErrorCodes.INVALID_RESERVATION_STATUS);
    }

    public static ValidationException reservationCannotBeCancelled(String status) {
        return new ValidationException(
                String.format(ErrorMessages.RESERVATION_CANNOT_BE_CANCELLED, status),
                ErrorCodes.RESERVATION_CANNOT_BE_CANCELLED);
    }

    public static ValidationException reviewNotAllowed() {
        return new ValidationException(
                ErrorMessages.REVIEW_NOT_ALLOWED,
                ErrorCodes.REVIEW_NOT_ALLOWED);
    }

    public static ValidationException ratingOutOfRange() {
        return new ValidationException(
                ErrorMessages.RATING_OUT_OF_RANGE,
                ErrorCodes.RATING_OUT_OF_RANGE);
    }

    // Getters and setters
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}