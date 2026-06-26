package com.carrental.controller;

import com.carrental.entity.Car;
import com.carrental.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final CarService carService;

    @Autowired
    public HomeController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Car> allCars = carService.getAllCars();
        // Take top 3 cars as featured cars
        List<Car> featuredCars = allCars.stream()
                .filter(car -> "AVAILABLE".equals(car.getStatus()))
                .limit(3)
                .collect(Collectors.toList());

        model.addAttribute("featuredCars", featuredCars);
        model.addAttribute("brands", carService.getBrands());
        model.addAttribute("types", carService.getTypes());
        return "home";
    }
}
