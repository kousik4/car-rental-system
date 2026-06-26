package com.carrental.controller;

import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.service.BookingService;
import com.carrental.service.CarService;
import com.carrental.service.PaymentService;
import com.carrental.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CarService carService;
    private final BookingService bookingService;
    private final UserService userService;
    private final PaymentService paymentService;

    @Autowired
    public CustomerController(CarService carService, BookingService bookingService, UserService userService, PaymentService paymentService) {
        this.carService = carService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.paymentService = paymentService;
    }

    // Helper to get logged-in user from session
    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // 1. Browse & Filter Cars
    @GetMapping("/cars")
    public String browseCars(@RequestParam(value = "brand", required = false) String brand,
                             @RequestParam(value = "type", required = false) String type,
                             @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                             Model model) {
        List<Car> cars = carService.filterCars(brand, type, maxPrice, "AVAILABLE");
        model.addAttribute("cars", cars);
        model.addAttribute("brands", carService.getBrands());
        model.addAttribute("types", carService.getTypes());
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedMaxPrice", maxPrice);
        return "cars/list";
    }

    // 2. View Car Details
    @GetMapping("/cars/{id}")
    public String carDetails(@PathVariable("id") Long id, Model model, HttpSession session) {
        Car car = carService.getCarById(id);
        if (car == null) {
            return "redirect:/customer/cars?error=Car not found.";
        }
        model.addAttribute("car", car);
        model.addAttribute("today", LocalDate.now());
        return "cars/details";
    }

    // 3. Handle Booking Creation
    @PostMapping("/book")
    public String bookCar(@RequestParam("carId") Long carId,
                          @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                          @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        try {
            Booking booking = bookingService.createBooking(user.getId(), carId, startDate, endDate);
            redirectAttributes.addFlashAttribute("success", "Booking request created! Please complete your payment to finalize.");
            return "redirect:/customer/checkout/" + booking.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customer/cars/" + carId;
        }
    }

    // 4. Checkout / Payment Screen
    @GetMapping("/checkout/{bookingId}")
    public String checkoutPage(@PathVariable("bookingId") Long bookingId, Model model, HttpSession session) {
        User user = getSessionUser(session);
        Booking booking = bookingService.getById(bookingId);
        if (booking == null || !booking.getUser().getId().equals(user.getId())) {
            return "redirect:/customer/cars?error=Booking not found.";
        }
        model.addAttribute("booking", booking);
        return "bookings/checkout";
    }

    // 5. Submit Payment (Mock)
    @PostMapping("/pay")
    public String processPayment(@RequestParam("bookingId") Long bookingId,
                                 @RequestParam("paymentMethod") String paymentMethod,
                                 @RequestParam(value = "cardNumber", required = false) String cardNumber,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            paymentService.processPayment(bookingId, paymentMethod, cardNumber);
            // After successful payment, auto-approve the booking to make it instantly active for mock purposes,
            // or leave it as pending approval. We will approve it here so it's a seamless user experience,
            // while admin can still approve other bookings.
            bookingService.approveBooking(bookingId);
            redirectAttributes.addFlashAttribute("success", "Payment successful! Your booking is approved and active.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Payment failed: " + e.getMessage());
            return "redirect:/customer/checkout/" + bookingId;
        }
        return "redirect:/customer/bookings";
    }

    // 6. View Booking History
    @GetMapping("/bookings")
    public String bookingHistory(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<Booking> bookings = bookingService.getCustomerBookings(user.getId());
        model.addAttribute("bookings", bookings);
        return "bookings/list";
    }

    // 7. Cancel Booking
    @PostMapping("/bookings/cancel/{id}")
    public String cancelBooking(@PathVariable("id") Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        try {
            bookingService.cancelBooking(id, user.getId());
            redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/bookings";
    }

    // 8. Profile Management Page
    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        User fullUser = userService.getById(user.getId());
        model.addAttribute("user", fullUser);
        return "profile";
    }

    // 9. Update Profile Post
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("user") User updatedUser, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        try {
            User savedUser = userService.updateProfile(user.getId(), updatedUser);
            session.setAttribute("loggedInUser", savedUser);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/profile";
    }
}
