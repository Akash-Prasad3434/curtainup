package com.cfs.BMS.service;

import com.cfs.BMS.dto.SeatRequest;
import com.cfs.BMS.entity.Screen;
import com.cfs.BMS.entity.Seat;
import com.cfs.BMS.enums.SeatType;
import com.cfs.BMS.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenService screenService;

    public Seat addSeat(SeatRequest request)
    {
        if(request.getSeatNumber()==null || request.getSeatNumber().isBlank())
        {
            throw new RuntimeException("Seat number is required");
        }
        if(request.getScreenId()==null)
        {
            throw new RuntimeException("Screen is required");
        }
        Screen screen=screenService.getScreenById(request.getScreenId());
        String seatNumber=request.getSeatNumber().trim();
        if(seatRepository.existsByScreenIdAndSeatNumber(screen.getId(),seatNumber))
        {
            throw new RuntimeException("Seat "+seatNumber+" already exists on this screen");
        }
        Seat seat=Seat.builder()
                .seatNumber(seatNumber)
                .row(request.getRow())
                .col(request.getCol())
                .seatType(request.getSeatType()==null ? SeatType.REGULAR : request.getSeatType())
                .screen(screen)
                .build();
        return seatRepository.save(seat);
    }

    public List<Seat> getSeatsByScreen(Long screenId)
    {
        return seatRepository.findByScreenId(screenId);
    }

    public Seat getSeatById(Long id)
    {
        return seatRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Seat not found with id: "+id));
    }
}
