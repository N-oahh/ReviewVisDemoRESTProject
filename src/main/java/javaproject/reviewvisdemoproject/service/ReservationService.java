package javaproject.reviewvisdemoproject.service;

import javaproject.reviewvisdemoproject.entity.Reservation;
import javaproject.reviewvisdemoproject.entity.ReservationStatus;
import javaproject.reviewvisdemoproject.entity.Room;
import javaproject.reviewvisdemoproject.entity.Guest;
import javaproject.reviewvisdemoproject.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomService roomService;
    private final GuestService guestService;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
                              RoomService roomService,
                              GuestService guestService) {
        this.reservationRepository = reservationRepository;
        this.roomService = roomService;
        this.guestService = guestService;
    }

    public Reservation createReservation(Long guestId, Long roomId,
                                         LocalDate checkInDate, LocalDate checkOutDate) {
        // Ignore ID for creation
        Guest guest = guestService.getGuestById(guestId);
        Room room = roomService.getRoomById(roomId);

        if (checkInDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in date is required!");
        }
        if (checkOutDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out date is required!");
        }
        if (checkOutDate.isBefore(checkInDate) || checkOutDate.isEqual(checkInDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date!");
        }

        // Check if room is available for the dates
        if (!validateAvailability(roomId, checkInDate, checkOutDate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Room is not available for the selected dates!");
        }

        // Calculate total price
        Double totalPrice = calculateTotalPrice(room, checkInDate, checkOutDate);

        Reservation reservation = new Reservation(guest, room, checkInDate, checkOutDate);
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(ReservationStatus.PENDING);

        // Mark room as unavailable
        roomService.updateAvailability(roomId, false);

        return reservationRepository.save(reservation);
    }

    public boolean validateAvailability(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
                roomId, checkInDate, checkOutDate
        );
        return overlapping.isEmpty();
    }

    public Double calculateTotalPrice(Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        long numberOfNights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return numberOfNights * room.getPricePerNight();
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found!"));
    }

    public List<Reservation> getReservationsByGuest(Long guestId) {
        return reservationRepository.findByGuestId(guestId);
    }

    public List<Reservation> getReservationsByRoom(Long roomId) {
        return reservationRepository.findByRoomId(roomId);
    }

    public Reservation updateReservationStatus(Long id, ReservationStatus status) {
        Reservation reservation = getReservationById(id);
        reservation.setStatus(status);

        // If cancelling or checking out, make room available again
        if (status == ReservationStatus.CANCELLED || status == ReservationStatus.CHECKED_OUT) {
            roomService.updateAvailability(reservation.getRoom().getId(), true);
        }

        return reservationRepository.save(reservation);
    }

    public void deleteReservation(Long id) {
        Reservation reservation = getReservationById(id);

        // Make room available again
        roomService.updateAvailability(reservation.getRoom().getId(), true);

        reservationRepository.deleteById(id);
    }
}