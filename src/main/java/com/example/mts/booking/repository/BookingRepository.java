package com.example.mts.booking.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.mts.booking.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByShowTimeId(Long showtimeId);
     List<Booking> findByUserId(Long userId);
}
