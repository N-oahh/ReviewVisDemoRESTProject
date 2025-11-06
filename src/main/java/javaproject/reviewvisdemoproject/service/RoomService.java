package javaproject.reviewvisdemoproject.service;

import javaproject.reviewvisdemoproject.entity.Room;
import javaproject.reviewvisdemoproject.entity.RoomType;
import javaproject.reviewvisdemoproject.repository.RoomRepository;
import javaproject.reviewvisdemoproject.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    @Autowired
    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public Room createRoom(Room room) {
        // Ignore ID for creation - it will be auto-generated
        room.setId(null);

        if (room.getRoomNumber() == null || room.getRoomNumber().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room number is required!");
        }
        if (room.getRoomType() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room type is required!");
        }
        if (room.getPricePerNight() == null || room.getPricePerNight() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price per night must be greater than 0!");
        }
        if (room.getCapacity() == null || room.getCapacity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacity must be greater than 0!");
        }

        Optional<Room> existingRoom = roomRepository.findByRoomNumber(room.getRoomNumber());
        if (existingRoom.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room with this number already exists!");
        }

        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        Room room = roomRepository.findById(id).orElse(null);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found!");
        }
        return room;
    }

    public Room updateRoom(Long id, Room roomDetails) {
        Room room = roomRepository.findById(id).orElse(null);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found!");
        }

        if (roomDetails.getRoomNumber() != null && !roomDetails.getRoomNumber().trim().isEmpty()) {
            room.setRoomNumber(roomDetails.getRoomNumber());
        }
        if (roomDetails.getRoomType() != null) {
            room.setRoomType(roomDetails.getRoomType());
        }
        if (roomDetails.getPricePerNight() != null && roomDetails.getPricePerNight() > 0) {
            room.setPricePerNight(roomDetails.getPricePerNight());
        }
        if (roomDetails.getCapacity() != null && roomDetails.getCapacity() > 0) {
            room.setCapacity(roomDetails.getCapacity());
        }
        if (roomDetails.getIsAvailable() != null) {
            room.setIsAvailable(roomDetails.getIsAvailable());
        }

        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id).orElse(null);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found!");
        }

        // Check if room has active reservations before deletion
        if (hasActiveReservations(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete room with active reservations!");
        }

        roomRepository.deleteById(id);
    }

    public List<Room> findAvailableRooms() {
        return roomRepository.findByIsAvailable(true);
    }

    public List<Room> findByRoomType(RoomType roomType) {
        return roomRepository.findByRoomType(roomType);
    }

    public Room findByRoomNumber(String roomNumber) {
        Optional<Room> room = roomRepository.findByRoomNumber(roomNumber);
        if (room.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found!");
        }
        return room.get();
    }

    public void updateAvailability(Long roomId, Boolean isAvailable) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found!");
        }
        room.setIsAvailable(isAvailable);
        roomRepository.save(room);
    }

    /**
     * Check if a room has active reservations (not cancelled or checked out)
     * Added for reservation system integration
     */
    public boolean hasActiveReservations(Long roomId) {
        return !reservationRepository.findByRoomId(roomId).stream()
                .filter(r -> r.getStatus().name().equals("PENDING")
                        || r.getStatus().name().equals("CONFIRMED")
                        || r.getStatus().name().equals("CHECKED_IN"))
                .toList()
                .isEmpty();
    }
}