package com.cfs.BMS.service;


import com.cfs.BMS.dto.ShowRequest;
import com.cfs.BMS.entity.Movie;
import com.cfs.BMS.entity.Screen;
import com.cfs.BMS.entity.Show;
import com.cfs.BMS.entity.Theater;
import com.cfs.BMS.repository.ShowRepository;
import com.cfs.BMS.entity.Booking;
import com.cfs.BMS.enums.BookingStatus;
import com.cfs.BMS.repository.BookingRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieService movieService;
    private final ScreenService screenService;
    private final BookingRepository bookingRepository;

    //addshow
    public Show addShow(ShowRequest request)
    {
        if(request.getMovieId()==null || request.getScreenId()==null)
        {
            throw new RuntimeException("Movie and screen are required");
        }
        if(request.getShowDate()==null || request.getStartTime()==null)
        {
            throw new RuntimeException("Show date and start time are required");
        }
        if(request.getEndTime()!=null && !request.getEndTime().isAfter(request.getStartTime()))
        {
            throw new RuntimeException("End time must be after start time");
        }
        if(request.getTicketPrice()==null || request.getTicketPrice()<0)
        {
            throw new RuntimeException("A valid ticket price is required");
        }
        Movie movie =movieService.getMovieById(request.getMovieId());
        Screen screen=screenService.getScreenById(request.getScreenId());
        Show show=Show.builder()
                .movie(movie)
                .screen(screen)
                .showDate(request.getShowDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .ticketPrice(request.getTicketPrice())
                .build();

        return showRepository.save(show);
    }

    // Use ONLY inside a @Transactional method (locks the show row)
    public Show getShowByIdForUpdate(Long id)
    {
        return showRepository.findByIdForUpdate(id)
                .orElseThrow(()->new RuntimeException("Show not found with id: "+id));
    }

    @Transactional
    public void deleteShow(Long id)
    {
        Show show=getShowById(id);
        List<Booking> bookings=bookingRepository.findByShowId(id);
        long active=bookings.stream().filter(b -> b.getStatus()==BookingStatus.CONFIRMED).count();
        if(active>0)
        {
            throw new RuntimeException("Cannot delete this show: it has "+active+" confirmed booking(s). Cancel them first.");
        }
        bookingRepository.deleteAll(bookings);   // only cancelled bookings are left at this point
        showRepository.delete(show);
    }

    public List<Show> getAllShow()
    {
        return showRepository.findAll();
    }
    public Show getShowById(Long id)
    {
        return showRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Show not found with id: "+id));

    }

    public List<Show> getShowByMovie(Long movieId)
    {
        return showRepository.findByMovieId(movieId);
    }

    public List<Show> getShowByMovieAndDate(Long movieId, LocalDate date)
    {
        return showRepository.findByMovieIdAndShowDate(movieId,date);
    }

    //getShowByScreen

}
