package com.carrental.controller;

import com.carrental.entity.Booking;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.service.BookingService;
import com.carrental.service.CarService;
import com.carrental.service.PaymentService;
import com.carrental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CarService carService;
    private final BookingService bookingService;
    private final UserService userService;
    private final PaymentService paymentService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    public AdminController(CarService carService, BookingService bookingService, UserService userService, PaymentService paymentService) {
        this.carService = carService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.paymentService = paymentService;
    }

    // 1. Admin Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Booking> allBookings = bookingService.getAllBookings();
        List<Car> allCars = carService.getAllCars();
        List<User> allCustomers = userService.getAllCustomers();

        // Calculate statistics
        long totalRevenue = paymentService.getTotalRevenue().longValue();
        long activeBookingsCount = allBookings.stream().filter(b -> "APPROVED".equals(b.getStatus())).count();
        long pendingBookingsCount = allBookings.stream().filter(b -> "PENDING".equals(b.getStatus())).count();
        long availableCarsCount = allCars.stream().filter(c -> "AVAILABLE".equals(c.getStatus())).count();
        long totalCarsCount = allCars.size();
        long totalCustomersCount = allCustomers.size();

        // Recent Bookings (top 5)
        List<Booking> recentBookings = allBookings.stream().limit(5).collect(Collectors.toList());

        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("activeBookings", activeBookingsCount);
        model.addAttribute("pendingBookings", pendingBookingsCount);
        model.addAttribute("availableCars", availableCarsCount);
        model.addAttribute("totalCars", totalCarsCount);
        model.addAttribute("totalCustomers", totalCustomersCount);
        model.addAttribute("recentBookings", recentBookings);

        return "admin/dashboard";
    }

    // 2. Manage Cars (List)
    @GetMapping("/cars")
    public String manageCars(Model model) {
        model.addAttribute("cars", carService.getAllCars());
        return "admin/manage-cars";
    }

    // 3. Add Car Form (GET)
    @GetMapping("/cars/add")
    public String addCarForm(Model model) {
        model.addAttribute("car", new Car());
        return "admin/car-form";
    }

    // 4. Add Car Submit (POST)
    @PostMapping("/cars/add")
    public String addCarSubmit(@ModelAttribute("car") Car car,
                               @RequestParam("imageFile") MultipartFile imageFile,
                               RedirectAttributes redirectAttributes) {
        try {
            if (!imageFile.isEmpty()) {
                String fileName = saveUploadedFile(imageFile);
                car.setImageUrl("/uploads/" + fileName);
            } else {
                car.setImageUrl("/uploads/default_car.jpg"); // default placeholder
            }
            carService.saveCar(car);
            redirectAttributes.addFlashAttribute("success", "Car added successfully!");
            return "redirect:/admin/cars";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add car: " + e.getMessage());
            return "redirect:/admin/cars/add";
        }
    }

    // 5. Edit Car Form (GET)
    @GetMapping("/cars/edit/{id}")
    public String editCarForm(@PathVariable("id") Long id, Model model) {
        Car car = carService.getCarById(id);
        if (car == null) {
            return "redirect:/admin/cars?error=Car not found.";
        }
        model.addAttribute("car", car);
        return "admin/car-form";
    }

    // 6. Edit Car Submit (POST)
    @PostMapping("/cars/edit/{id}")
    public String editCarSubmit(@PathVariable("id") Long id,
                                @ModelAttribute("car") Car car,
                                @RequestParam("imageFile") MultipartFile imageFile,
                                RedirectAttributes redirectAttributes) {
        try {
            if (!imageFile.isEmpty()) {
                String fileName = saveUploadedFile(imageFile);
                car.setImageUrl("/uploads/" + fileName);
            }
            carService.updateCar(id, car);
            redirectAttributes.addFlashAttribute("success", "Car updated successfully!");
            return "redirect:/admin/cars";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update car: " + e.getMessage());
            return "redirect:/admin/cars/edit/" + id;
        }
    }

    // 7. Delete Car (POST)
    @PostMapping("/cars/delete/{id}")
    public String deleteCar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            carService.deleteCar(id);
            redirectAttributes.addFlashAttribute("success", "Car deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete car: " + e.getMessage());
        }
        return "redirect:/admin/cars";
    }

    // 8. Manage Bookings
    @GetMapping("/bookings")
    public String manageBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "admin/manage-bookings";
    }

    // 9. Approve Booking
    @PostMapping("/bookings/approve/{id}")
    public String approveBooking(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.approveBooking(id);
            redirectAttributes.addFlashAttribute("success", "Booking approved successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Approve failed: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    // 10. Reject Booking
    @PostMapping("/bookings/reject/{id}")
    public String rejectBooking(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.rejectBooking(id);
            redirectAttributes.addFlashAttribute("success", "Booking rejected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Reject failed: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    // 11. Manage Customers
    @GetMapping("/customers")
    public String manageCustomers(Model model) {
        model.addAttribute("customers", userService.getAllCustomers());
        return "admin/manage-customers";
    }

    // 12. View Reports & Revenue Statistics
    @GetMapping("/reports")
    public String viewReports(Model model) {
        List<Booking> approvedBookings = bookingService.getBookingsByStatus("APPROVED");
        BigDecimal totalRevenue = paymentService.getTotalRevenue();
        
        model.addAttribute("bookings", approvedBookings);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("payments", paymentService.getAllPayments());
        return "admin/reports";
    }

    // Helper method to save file to local uploads directory
    private String saveUploadedFile(MultipartFile file) throws IOException {
        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists()) {
            uploadDirectory.mkdirs();
        }
        String originalFileName = file.getOriginalFilename();
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 5) + extension;
        Path path = Paths.get(uploadDir + fileName);
        Files.write(path, file.getBytes());
        return fileName;
    }
}
