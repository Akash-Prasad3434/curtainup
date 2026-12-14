package com.cfs.BMS.service;

import com.cfs.BMS.dto.BookingRequest;
import com.cfs.BMS.entity.Booking;
import com.cfs.BMS.entity.Seat;
import com.cfs.BMS.entity.Show;
import com.cfs.BMS.entity.User;
import com.cfs.BMS.enums.BookingStatus;
import com.cfs.BMS.repository.BookingRepository;
import com.cfs.BMS.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final int MAX_SEATS_PER_BOOKING = 10;

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final UserService userService;
    private final ShowService showService;

    // Set bms.booking.block-past-shows=false in application.properties to allow
    // booking/cancelling shows whose time has passed (useful for old demo data).
    @Value("${bms.booking.block-past-shows:true}")
    private boolean blockPastShows;

    @Transactional
    public Booking createBooking(BookingRequest request)
    {
        validateRequest(request);

        // IMPORTANT: this must be the FIRST database access in the transaction.
        // It locks the show row, so concurrent bookings for the same show wait here.
        // (If another read ran before it, MySQL's REPEATABLE_READ snapshot could miss
        //  a booking that was committed while we waited for the lock.)
        Show show=showService.getShowByIdForUpdate(request.getShowId());

        User user=userService.getUserById(request.getUserId());

        if(blockPastShows && hasStarted(show))
        {
            throw new RuntimeException("This show has already started");
        }
        if(show.getTicketPrice()==null)
        {
            throw new RuntimeException("This show has no ticket price set");
        }

        List<Seat> seats=seatRepository.findAllById(request.getSeatIds());
        if(seats.size()!=request.getSeatIds().size())
        {
            throw new RuntimeException("Some Seats Are Invalid");
        }

        // every seat must belong to the screen this show is played on
        Long showScreenId=show.getScreen().getId();
        for(Seat seat:seats)
        {
            if(!seat.getScreen().getId().equals(showScreenId))
            {
                throw new RuntimeException("Seat "+seat.getSeatNumber()+" does not belong to this show's screen");
            }
        }

        // none of the seats may already be booked for this show
        Set<Long> alreadyBooked=new HashSet<>(bookingRepository.findBookedSeatIdsByShowId(show.getId()));
        for(Seat seat:seats)
        {
            if(alreadyBooked.contains(seat.getId()))
            {
                throw new RuntimeException("Seat "+seat.getSeatNumber()+" is already booked");
            }
        }

        double totalPrice=seats.size()*show.getTicketPrice();
        Booking booking=Booking.builder()
                .user(user)
                .show(show)
                .seats(seats)
                .totalPrice(totalPrice)
                .status(BookingStatus.CONFIRMED)
                .build();
        return bookingRepository.save(booking);
    }

    private void validateRequest(BookingRequest request)
    {
        if(request==null || request.getUserId()==null || request.getShowId()==null)
        {
            throw new RuntimeException("User and show are required");
        }
        List<Long> seatIds=request.getSeatIds();
        if(seatIds==null || seatIds.isEmpty())
        {
            throw new RuntimeException("Select at least one seat");
        }
        if(seatIds.contains(null))
        {
            throw new RuntimeException("Invalid seat id");
        }
        if(seatIds.size()>MAX_SEATS_PER_BOOKING)
        {
            throw new RuntimeException("You can book at most "+MAX_SEATS_PER_BOOKING+" seats at a time");
        }
        if(new HashSet<>(seatIds).size()!=seatIds.size())
        {
            throw new RuntimeException("The same seat was selected more than once");
        }
    }

    private boolean hasStarted(Show show)
    {
        return LocalDateTime.of(show.getShowDate(),show.getStartTime()).isBefore(LocalDateTime.now());
    }

    public Booking getBookingById(Long id)
    {
        return bookingRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Booking not found with id: "+id));
    }

    public List<Booking> getBookingByUser(Long userId)
    {
        return bookingRepository.findByUserId(userId);
    }

    @Transactional
    public Booking cancelbooking(Long bookingid)
    {
        Booking booking=getBookingById(bookingid);
        if(booking.getStatus()==BookingStatus.CANCELLED)
        {
            throw new RuntimeException("Booking is already cancelled");
        }
        if(blockPastShows && hasStarted(booking.getShow()))
        {
            throw new RuntimeException("Cannot cancel a booking after the show has started");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Seat> getAvailableSeats(Long showId)
    {
        Show show=showService.getShowById(showId);
        List<Seat> allSeats=seatRepository.findByScreenId(show.getScreen().getId());
        Set<Long> bookedSeatIds=new HashSet<>(bookingRepository.findBookedSeatIdsByShowId(showId));
        return allSeats.stream()
                .filter(seat -> !bookedSeatIds.contains(seat.getId()))
                .toList();
    }
}
