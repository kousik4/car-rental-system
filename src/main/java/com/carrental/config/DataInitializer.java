package com.carrental.config;

import com.carrental.entity.Admin;
import com.carrental.entity.Car;
import com.carrental.repository.AdminRepository;
import com.carrental.repository.CarRepository;
import com.carrental.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds initial demo data into the H2 (or MySQL) database on startup
 * if the tables are empty. Safe to re-run — checks before inserting.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final CarRepository   carRepository;

    @Autowired
    public DataInitializer(AdminRepository adminRepository, CarRepository carRepository) {
        this.adminRepository = adminRepository;
        this.carRepository   = carRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCars();
    }

    private void seedAdmin() {
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(PasswordUtil.hashPassword("admin"));
            admin.setEmail("admin@carrental.com");
            admin.setFullName("System Admin");
            adminRepository.save(admin);
            System.out.println("[DataInitializer] Admin seeded: admin / admin");
        }
    }

    private void seedCars() {
        if (carRepository.count() == 0) {
            carRepository.save(makeCar("Tesla",   "Model S",   "Luxury",     "Electric", "Automatic", 5, "120.00",
                    "/uploads/default_car.jpg", "Dual Motor AWD, Autopilot, 405 mi range, Premium Audio.", "TSLA-S-001"));
            carRepository.save(makeCar("Toyota",  "RAV4",      "SUV",        "Hybrid",   "Automatic", 5, "65.00",
                    "/uploads/default_car.jpg", "2.5L 4-Cyl, AWD, Apple CarPlay, Android Auto, Safety Sense.", "TOYO-R4-002"));
            carRepository.save(makeCar("Honda",   "Civic",     "Sedan",      "Petrol",   "Automatic", 5, "45.00",
                    "/uploads/default_car.jpg", "1.5L Turbo, Honda Sensing, Fuel Efficient, Rear Camera.", "HOND-CV-003"));
            carRepository.save(makeCar("BMW",     "X5",        "Luxury",     "Diesel",   "Automatic", 7, "140.00",
                    "/uploads/default_car.jpg", "3.0L Turbo I6, Panoramic Sunroof, Heated Seats, Gesture Control.", "BMW-X5-004"));
            carRepository.save(makeCar("Ford",    "Mustang GT","Sports",     "Petrol",   "Manual",    4, "95.00",
                    "/uploads/default_car.jpg", "5.0L V8, 460 HP, Active Exhaust, Leather Seats.", "MUST-GT-005"));
            carRepository.save(makeCar("Hyundai", "i20",       "Hatchback",  "Petrol",   "Manual",    5, "35.00",
                    "/uploads/default_car.jpg", "1.2L Kappa Engine, Touchscreen, Rear Parking Sensors.", "HYUN-I2-006"));
            System.out.println("[DataInitializer] 6 demo cars seeded.");
        }
    }

    private Car makeCar(String brand, String model, String type, String fuel, String trans,
                        int seats, String price, String imageUrl, String specs, String reg) {
        Car car = new Car();
        car.setBrand(brand);
        car.setModel(model);
        car.setType(type);
        car.setFuelType(fuel);
        car.setTransmission(trans);
        car.setSeatingCapacity(seats);
        car.setPricePerDay(new BigDecimal(price));
        car.setImageUrl(imageUrl);
        car.setStatus("AVAILABLE");
        car.setSpecifications(specs);
        car.setRegistrationNumber(reg);
        return car;
    }
}
