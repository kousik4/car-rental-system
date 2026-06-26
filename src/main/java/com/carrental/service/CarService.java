package com.carrental.service;

import com.carrental.entity.Car;
import java.math.BigDecimal;
import java.util.List;

public interface CarService {
    Car saveCar(Car car);
    Car updateCar(Long id, Car updatedCar) throws Exception;
    void deleteCar(Long id) throws Exception;
    Car getCarById(Long id);
    List<Car> getAllCars();
    List<Car> filterCars(String brand, String type, BigDecimal maxPrice, String status);
    List<String> getBrands();
    List<String> getTypes();
}
