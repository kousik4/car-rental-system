package com.carrental.service;

import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    @Autowired
    public BookingServiceImpl(BookingRepository bookingRepository, CarRepository carRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Booking createBooking(Long userId, Long carId, LocalDate startDate, LocalDate endDate) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("User not found!"));
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new Exception("Car not found!"));

        if (!"AVAILABLE".equals(car.getStatus())) {
            throw new Exception("This car is currently not available for rent (Status: " + car.getStatus() + ").");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new Exception("Start date cannot be in the past!");
        }

        if (endDate.isBefore(startDate)) {
            throw new Exception("End date must be after or equal to the start date!");
        }

        // Check availability (overlap check)
        if (!isCarAvailable(carId, startDate, endDate)) {
            throw new Exception("This car is already booked for the selected dates!");
        }

        // Cost Calculation
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) {
            days = 1; // Minimum 1 day rental
        }
        BigDecimal totalPrice = car.getPricePerDay().multiply(BigDecimal.valueOf(days));

        Booking booking = new Booking(user, car, startDate, endDate, totalPrice, "PENDING");
        return bookingRepository.save(booking);
    }

    @Override
    public Booking approveBooking(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Booking not found!"));

        if (!"PENDING".equals(booking.getStatus())) {
            throw new Exception("Only PENDING bookings can be approved!");
        }

        // Check if car was booked in between by someone else since pending
        if (!isCarAvailable(booking.getCar().getId(), booking.getStartDate(), booking.getEndDate())) {
            throw new Exception("Cannot approve booking. The car is already booked by another approved booking for these dates!");
        }

        booking.setStatus("APPROVED");
        
        // Update car status to BOOKED if the booking is currently active (today falls in date range)
        LocalDate today = LocalDate.now();
        if (!today.isBefore(booking.getStartDate()) && !today.isAfter(booking.getEndDate())) {
            booking.getCar().setStatus("BOOKED");
            carRepository.save(booking.getCar());
        }

        return bookingRepository.save(booking);
    }

    @Override
    public Booking rejectBooking(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Booking not found!"));

        if (!"PENDING".equals(booking.getStatus())) {
            throw new Exception("Only PENDING bookings can be rejected!");
        }

        booking.setStatus("REJECTED");
        return bookingRepository.save(booking);
    }

    @Override
    public Booking cancelBooking(Long bookingId, Long userId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Booking not found!"));

        // Security check: Customer can only cancel their own booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new Exception("Unauthorized cancellation request!");
        }

        if ("CANCELLED".equals(booking.getStatus()) || "REJECTED".equals(booking.getStatus())) {
            throw new Exception("Booking is already " + booking.getStatus());
        }

        booking.setStatus("CANCELLED");
        
        // Reset car status if it was set to BOOKED
        if ("BOOKED".equals(booking.getCar().getStatus())) {
            booking.getCar().setStatus("AVAILABLE");
            carRepository.save(booking.getCar());
        }

        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getCustomerBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    public Booking getById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    @Override
    public boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate) {
        return !bookingRepository.isCarBooked(carId, startDate, endDate);
    }
}
