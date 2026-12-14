package com.cfs.BMS.controller;

import com.cfs.BMS.config.AuthUtil;
import com.cfs.BMS.dto.BookingRequest;
import com.cfs.BMS.entity.Booking;
import com.cfs.BMS.entity.Seat;
import com.cfs.BMS.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody BookingRequest request, @AuthenticationPrincipal Jwt jwt)
    {
        // the booking always belongs to the logged-in user, whatever userId the client sent
        request.setUserId(AuthUtil.userId(jwt));
        return ResponseEntity.ok(bookingService.createBooking(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt)
    {
        Booking booking=bookingService.getBookingById(id);
        AuthUtil.requireSelfOrAdmin(jwt, booking.getUser().getId());
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getBookingByUserId(@PathVariable Long userId, @AuthenticationPrincipal Jwt jwt)
    {
        AuthUtil.requireSelfOrAdmin(jwt, userId);
        return ResponseEntity.ok(bookingService.getBookingByUser(userId));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt)
    {
        Booking booking=bookingService.getBookingById(id);
        AuthUtil.requireSelfOrAdmin(jwt, booking.getUser().getId());
        return ResponseEntity.ok(bookingService.cancelbooking(id));
    }

    // public: lets anyone look at a seat map
    @GetMapping("/show/{showId}/available-seats")
    public ResponseEntity<List<Seat>> getAvailableSeats(@PathVariable Long showId)
    {
        return ResponseEntity.ok(bookingService.getAvailableSeats(showId));
    }
}
