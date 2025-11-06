package javaproject.reviewvisdemoproject.service;

import javaproject.reviewvisdemoproject.entity.Room;
import javaproject.reviewvisdemoproject.entity.RoomType;
import javaproject.reviewvisdemoproject.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomService roomService;

    private Room testRoom;

    @BeforeEach
    void setUp() {
        testRoom = new Room("101", RoomType.SINGLE, 100.0, 1);
        testRoom.setId(1L);
    }

    @Test
    void testCreateRoom_Success() {
        // Arrange
        Room roomToCreate = new Room("202", RoomType.DOUBLE, 150.0, 2);
        when(roomRepository.findByRoomNumber(roomToCreate.getRoomNumber())).thenReturn(Optional.empty());
        when(roomRepository.save(any(Room.class))).thenReturn(roomToCreate);

        // Act
        Room createdRoom = roomService.createRoom(roomToCreate);

        // Assert
        assertNotNull(createdRoom);
        assertEquals("202", createdRoom.getRoomNumber());
        assertEquals(RoomType.DOUBLE, createdRoom.getRoomType());
        assertEquals(150.0, createdRoom.getPricePerNight());
        assertEquals(2, createdRoom.getCapacity());
        assertTrue(createdRoom.getIsAvailable());
        verify(roomRepository, times(1)).findByRoomNumber(roomToCreate.getRoomNumber());
        verify(roomRepository, times(1)).save(any(Room.class));
    }

    @Test
    void testCreateRoom_DuplicateRoomNumber_ThrowsConflict() {
        // Arrange
        Room roomToCreate = new Room("101", RoomType.DOUBLE, 150.0, 2);
        when(roomRepository.findByRoomNumber(roomToCreate.getRoomNumber())).thenReturn(Optional.of(testRoom));

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            roomService.createRoom(roomToCreate);
        });

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Room with this number already exists!", exception.getReason());
        verify(roomRepository, times(1)).findByRoomNumber(roomToCreate.getRoomNumber());
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void testGetRoomById_Success() {
        // Arrange
        Long roomId = 1L;
        when(roomRepository.findById(roomId)).thenReturn(Optional.of(testRoom));

        // Act
        Room foundRoom = roomService.getRoomById(roomId);

        // Assert
        assertNotNull(foundRoom);
        assertEquals(roomId, foundRoom.getId());
        assertEquals("101", foundRoom.getRoomNumber());
        assertEquals(RoomType.SINGLE, foundRoom.getRoomType());
        assertEquals(100.0, foundRoom.getPricePerNight());
        assertEquals(1, foundRoom.getCapacity());
        verify(roomRepository, times(1)).findById(roomId);
    }

    @Test
    void testGetRoomById_NotFound_ThrowsException() {
        // Arrange
        Long roomId = 999L;
        when(roomRepository.findById(roomId)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            roomService.getRoomById(roomId);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Room not found!", exception.getReason());
        verify(roomRepository, times(1)).findById(roomId);
    }
}