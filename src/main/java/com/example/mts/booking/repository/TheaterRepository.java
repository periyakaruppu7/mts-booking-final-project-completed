package com.example.mts.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.mts.booking.entity.Theater;

@Repository
public interface TheaterRepository extends JpaRepository<Theater,Long>{
    
}
