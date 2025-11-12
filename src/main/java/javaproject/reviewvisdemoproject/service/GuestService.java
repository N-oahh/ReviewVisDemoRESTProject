package javaproject.reviewvisdemoproject.service;

import javaproject.reviewvisdemoproject.entity.Guest;
import javaproject.reviewvisdemoproject.repository.GuestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GuestService {

    private final GuestRepository guestRepository;

    @Autowired
    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public Guest createGuest(Guest guest) {
        // Ignore ID for creation - it will be auto-generated
        guest.setId(null);

        if (guest.getFirstName() == null || guest.getFirstName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required!");
        }
        if (guest.getLastName() == null || guest.getLastName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name is required!");
        }
        if (guest.getEmail() == null || guest.getEmail().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required!");
        }
        if (guest.getPhoneNumber() == null || guest.getPhoneNumber().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required!");
        }

        Optional<Guest> existingGuest = guestRepository.findByEmail(guest.getEmail());
        if (existingGuest.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Guest with this email already exists!");
        }

        return guestRepository.save(guest);
    }

    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    public Guest getGuestById(Long id) {
        Guest guest = guestRepository.findById(id).orElse(null);
        if (guest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }
        return guest;
    }

    public Guest updateGuest(Long id, Guest guestDetails) {
        Guest guest = guestRepository.findById(id).orElse(null);
        if (guest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }

        if (guestDetails.getFirstName() != null && !guestDetails.getFirstName().trim().isEmpty()) {
            guest.setFirstName(guestDetails.getFirstName());
        }
        if (guestDetails.getLastName() != null && !guestDetails.getLastName().trim().isEmpty()) {
            guest.setLastName(guestDetails.getLastName());
        }
        if (guestDetails.getEmail() != null && !guestDetails.getEmail().trim().isEmpty()) {
            guest.setEmail(guestDetails.getEmail());
        }
        if (guestDetails.getPhoneNumber() != null && !guestDetails.getPhoneNumber().trim().isEmpty()) {
            guest.setPhoneNumber(guestDetails.getPhoneNumber());
        }

        return guestRepository.save(guest);
    }

    public void deleteGuest(Long id) {
        Guest guest = guestRepository.findById(id).orElse(null);
        if (guest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }
        guestRepository.deleteById(id);
    }

    public Guest findByEmail(String email) {
        Optional<Guest> guest = guestRepository.findByEmail(email);
        if (guest.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }
        return guest.get();
    }
    public Guest addLoyaltyPoints(Long id, Integer points) {
        Guest guest = guestRepository.findById(id).orElse(null);
        if (guest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }
        if (points == null || points < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Points must be a positive number!");
        }

        guest.setLoyaltyPoints(guest.getLoyaltyPoints() + points);
        return guestRepository.save(guest);
    }

    public Guest resetLoyaltyPoints(Long id) {
        Guest guest = guestRepository.findById(id).orElse(null);
        if (guest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Guest not found!");
        }

        guest.setLoyaltyPoints(0);
        return guestRepository.save(guest);
    }
}