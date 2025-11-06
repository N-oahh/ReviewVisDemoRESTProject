package javaproject.reviewvisdemoproject.service;

import javaproject.reviewvisdemoproject.entity.Guest;
import javaproject.reviewvisdemoproject.repository.GuestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuestServiceTest {

    @Mock
    private GuestRepository guestRepository;

    @InjectMocks
    private GuestService guestService;

    private Guest testGuest;

    @BeforeEach
    void setUp() {
        testGuest = new Guest("John", "Doe", "john.doe@example.com", "1234567890");
        testGuest.setId(1L);
    }

    @Test
    void testCreateGuest_Success() {
        // Arrange
        Guest guestToCreate = new Guest("Jane", "Smith", "jane.smith@example.com", "9876543210");
        when(guestRepository.findByEmail(guestToCreate.getEmail())).thenReturn(Optional.empty());
        when(guestRepository.save(any(Guest.class))).thenReturn(guestToCreate);

        // Act
        Guest createdGuest = guestService.createGuest(guestToCreate);

        // Assert
        assertNotNull(createdGuest);
        assertEquals("Jane", createdGuest.getFirstName());
        assertEquals("Smith", createdGuest.getLastName());
        assertEquals("jane.smith@example.com", createdGuest.getEmail());
        assertEquals("9876543210", createdGuest.getPhoneNumber());
        verify(guestRepository, times(1)).findByEmail(guestToCreate.getEmail());
        verify(guestRepository, times(1)).save(any(Guest.class));
    }

    @Test
    void testCreateGuest_DuplicateEmail_ThrowsConflict() {
        // Arrange
        Guest guestToCreate = new Guest("Jane", "Smith", "john.doe@example.com", "9876543210");
        when(guestRepository.findByEmail(guestToCreate.getEmail())).thenReturn(Optional.of(testGuest));

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            guestService.createGuest(guestToCreate);
        });

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Guest with this email already exists!", exception.getReason());
        verify(guestRepository, times(1)).findByEmail(guestToCreate.getEmail());
        verify(guestRepository, never()).save(any(Guest.class));
    }

    @Test
    void testGetAllGuests_Success() {
        // Arrange
        Guest guest1 = new Guest("John", "Doe", "john.doe@example.com", "1234567890");
        guest1.setId(1L);
        Guest guest2 = new Guest("Jane", "Smith", "jane.smith@example.com", "9876543210");
        guest2.setId(2L);
        List<Guest> expectedGuests = Arrays.asList(guest1, guest2);

        when(guestRepository.findAll()).thenReturn(expectedGuests);

        // Act
        List<Guest> actualGuests = guestService.getAllGuests();

        // Assert
        assertNotNull(actualGuests);
        assertEquals(2, actualGuests.size());
        assertEquals("John", actualGuests.get(0).getFirstName());
        assertEquals("Jane", actualGuests.get(1).getFirstName());
        verify(guestRepository, times(1)).findAll();
    }

    @Test
    void testGetAllGuests_EmptyList() {
        // Arrange
        when(guestRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Guest> actualGuests = guestService.getAllGuests();

        // Assert
        assertNotNull(actualGuests);
        assertEquals(0, actualGuests.size());
        verify(guestRepository, times(1)).findAll();
    }
}