package javaproject.reviewvisdemoproject.controller;

import javaproject.reviewvisdemoproject.entity.Guest;
import javaproject.reviewvisdemoproject.service.GuestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class GuestController {

    private final GuestService guestService;

    @Autowired
    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @PostMapping("/guests")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Guest createGuest(@RequestBody Guest guest) {
        return guestService.createGuest(guest);
    }

    @GetMapping("/guests")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Guest> getAllGuests() {
        return guestService.getAllGuests();
    }

    @GetMapping("/guests/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Guest getGuestById(@PathVariable Long id) {
        return guestService.getGuestById(id);
    }

    @PutMapping("/guests/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Guest updateGuest(@PathVariable Long id, @RequestBody Guest guest) {
        return guestService.updateGuest(id, guest);
    }

    @DeleteMapping("/guests/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGuest(@PathVariable Long id) {
        guestService.deleteGuest(id);
    }

    @GetMapping("/guests/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Guest getGuestByEmail(@PathVariable String email) {
        return guestService.findByEmail(email);
    }

    @PutMapping("/guests/{id}/loyalty-points")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Guest addLoyaltyPoints(@PathVariable Long id, @RequestParam Integer points) {
        return guestService.addLoyaltyPoints(id, points);
    }

    @DeleteMapping("/guests/{id}/loyalty-points")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Guest resetLoyaltyPoints(@PathVariable Long id) {
        return guestService.resetLoyaltyPoints(id);
    }
}