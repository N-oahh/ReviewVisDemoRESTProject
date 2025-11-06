package javaproject.reviewvisdemoproject.controller;

import javaproject.reviewvisdemoproject.entity.Room;
import javaproject.reviewvisdemoproject.entity.RoomType;
import javaproject.reviewvisdemoproject.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RoomController {

    private final RoomService roomService;

    @Autowired
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public Room createRoom(@RequestBody Room room) {
        return roomService.createRoom(room);
    }

    @GetMapping("/rooms")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    @GetMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Room getRoomById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    @PutMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Room updateRoom(@PathVariable Long id, @RequestBody Room room) {
        return roomService.updateRoom(id, room);
    }

    @DeleteMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }

    @GetMapping("/rooms/available")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Room> getAvailableRooms() {
        return roomService.findAvailableRooms();
    }

    @GetMapping("/rooms/type/{roomType}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public List<Room> getRoomsByType(@PathVariable RoomType roomType) {
        return roomService.findByRoomType(roomType);
    }

    @GetMapping("/rooms/number/{roomNumber}")
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Room getRoomByNumber(@PathVariable String roomNumber) {
        return roomService.findByRoomNumber(roomNumber);
    }

    @PutMapping("/rooms/{id}/availability")
    @ResponseStatus(HttpStatus.OK)
    public void updateRoomAvailability(@PathVariable Long id, @RequestParam Boolean isAvailable) {
        roomService.updateAvailability(id, isAvailable);
    }
}