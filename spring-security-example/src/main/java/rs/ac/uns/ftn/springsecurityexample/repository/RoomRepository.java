package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Room;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findAllByDepartmentIdOrderByIdAsc(Long departmentId);
    List<Room> findAllByRoomTypeOrderByIdAsc(RoomType roomType);
}
