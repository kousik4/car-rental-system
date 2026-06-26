package com.carrental.service;

import com.carrental.entity.Booking;
import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    Booking createBooking(Long userId, Long carId, LocalDate startDate, LocalDate endDate) throws Exception;
    Booking approveBooking(Long bookingId) throws Exception;
    Booking rejectBooking(Long bookingId) throws Exception;
    Booking cancelBooking(Long bookingId, Long userId) throws Exception;
    List<Booking> getCustomerBookings(Long userId);
    List<Booking> getAllBookings();
    List<Booking> getBookingsByStatus(String status);
    Booking getById(Long id);
    boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate);
}
