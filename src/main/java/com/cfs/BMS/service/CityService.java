package com.cfs.BMS.service;

import com.cfs.BMS.entity.City;
import com.cfs.BMS.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;

    public City addCity(City city)
    {
        if(city.getName()==null || city.getName().isBlank())
        {
            throw new RuntimeException("City name is required");
        }
        String name=city.getName().trim();
        if(cityRepository.existsByNameIgnoreCase(name))
        {
            throw new RuntimeException("City already exists: "+name);
        }
        City newCity=City.builder()
                .name(name)
                .state(city.getState()==null ? null : city.getState().trim())
                .build();
        return cityRepository.save(newCity);
    }

    public List<City> getAllCities()
    {
        return cityRepository.findAll();
    }

    public City getCityById(Long id)
    {
        return cityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("City not found with id: "+id));
    }
}
