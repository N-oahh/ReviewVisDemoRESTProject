package javaproject.reviewvisdemoproject.controller;

import javaproject.reviewvisdemoproject.entity.Reservation;
import javaproject.reviewvisdemoproject.entity.ReservationStatus;
import javaproject.reviewvisdemoproject.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
public class ReservationController {

    private final ReservationService reservationService;

    @Autowired
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Reservation createReservation(
            @RequestParam Long guestId,
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkInDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOutDate) {
        return reservationService.createReservation(guestId, roomId, checkInDate, checkOutDate);
    }

    @GetMapping("/reservations")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/reservations/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Reservation getReservationById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    @GetMapping("/reservations/guest/{guestId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Reservation> getReservationsByGuest(@PathVariable Long guestId) {
        return reservationService.getReservationsByGuest(guestId);
    }

    @GetMapping("/reservations/room/{roomId}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Reservation> getReservationsByRoom(@PathVariable Long roomId) {
        return reservationService.getReservationsByRoom(roomId);
    }

    @PutMapping("/reservations/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Reservation updateReservationStatus(@PathVariable Long id,
                                               @RequestParam ReservationStatus status) {
        return reservationService.updateReservationStatus(id, status);
    }

    @DeleteMapping("/reservations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
    }
}