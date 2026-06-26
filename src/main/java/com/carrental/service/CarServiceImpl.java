package com.carrental.service;

import com.carrental.entity.Car;
import com.carrental.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;

    @Autowired
    public CarServiceImpl(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public Car saveCar(Car car) {
        return carRepository.save(car);
    }

    @Override
    public Car updateCar(Long id, Car updatedCar) throws Exception {
        Car existingCar = carRepository.findById(id)
                .orElseThrow(() -> new Exception("Car not found!"));

        existingCar.setBrand(updatedCar.getBrand());
        existingCar.setModel(updatedCar.getModel());
        existingCar.setType(updatedCar.getType());
        existingCar.setFuelType(updatedCar.getFuelType());
        existingCar.setTransmission(updatedCar.getTransmission());
        existingCar.setSeatingCapacity(updatedCar.getSeatingCapacity());
        existingCar.setPricePerDay(updatedCar.getPricePerDay());
        existingCar.setSpecifications(updatedCar.getSpecifications());
        existingCar.setRegistrationNumber(updatedCar.getRegistrationNumber());
        
        if (updatedCar.getImageUrl() != null && !updatedCar.getImageUrl().trim().isEmpty()) {
            existingCar.setImageUrl(updatedCar.getImageUrl());
        }
        
        if (updatedCar.getStatus() != null) {
            existingCar.setStatus(updatedCar.getStatus());
        }

        return carRepository.save(existingCar);
    }

    @Override
    public void deleteCar(Long id) throws Exception {
        if (!carRepository.existsById(id)) {
            throw new Exception("Car not found!");
        }
        carRepository.deleteById(id);
    }

    @Override
    public Car getCarById(Long id) {
        return carRepository.findById(id).orElse(null);
    }

    @Override
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    @Override
    public List<Car> filterCars(String brand, String type, BigDecimal maxPrice, String status) {
        // Handle empty fields as null for the query
        String brandParam = (brand == null || brand.trim().isEmpty()) ? null : brand.trim();
        String typeParam = (type == null || type.trim().isEmpty()) ? null : type.trim();
        String statusParam = (status == null || status.trim().isEmpty()) ? null : status.trim();
        return carRepository.filterCars(brandParam, typeParam, maxPrice, statusParam);
    }

    @Override
    public List<String> getBrands() {
        return carRepository.findDistinctBrands();
    }

    @Override
    public List<String> getTypes() {
        return carRepository.findDistinctTypes();
    }
}
