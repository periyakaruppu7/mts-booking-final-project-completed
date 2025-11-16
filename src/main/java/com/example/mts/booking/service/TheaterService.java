package com.example.mts.booking.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mts.booking.entity.Theater;
import com.example.mts.booking.repository.TheaterRepository;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepo;

    public List<Theater> getAllTheaters() {
        return theaterRepo.findAll();
    }

    public Theater saveTheater(Theater theater) {
        return theaterRepo.save(theater);
    }

    public Theater getTheaterById(Long id) {
        return theaterRepo.findById(id).orElse(null);
    }

    public void deleteTheater(Long id) {
        theaterRepo.deleteById(id);
    }

}
