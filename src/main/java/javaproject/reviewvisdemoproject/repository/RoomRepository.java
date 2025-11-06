package javaproject.reviewvisdemoproject.repository;

import javaproject.reviewvisdemoproject.entity.Room;
import javaproject.reviewvisdemoproject.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("roomRepository")
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByRoomType(RoomType roomType);

    List<Room> findByIsAvailable(Boolean isAvailable);

    Optional<Room> findByRoomNumber(String roomNumber);
}