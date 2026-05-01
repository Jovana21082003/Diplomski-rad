package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateRoomRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.RoomResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Department;
import rs.ac.uns.ftn.springsecurityexample.model.Room;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;
import rs.ac.uns.ftn.springsecurityexample.repository.DepartmentRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoomRepository;
import rs.ac.uns.ftn.springsecurityexample.service.RoomManagementService;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class RoomManagementServiceImpl implements RoomManagementService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public RoomResponse create(CreateRoomRequest request) {
        if (request.getLabel() == null || request.getLabel().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Oznaka prostorije je obavezna.");
        }
        if (request.getRoomType() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Tip prostorije je obavezan.");
        }
        if (request.getDepartmentId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Odeljenje je obavezno.");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Odeljenje nije pronadjeno."));

        Room room = new Room();
        room.setLabel(request.getLabel());
        room.setRoomType(request.getRoomType());
        room.setDepartment(department);
        return mapToResponse(roomRepository.save(room));
    }

    @Override
    public List<RoomResponse> findAll(Long departmentId, RoomType roomType) {
        List<Room> rooms;
        if (departmentId != null) {
            rooms = roomRepository.findAllByDepartmentIdOrderByIdAsc(departmentId);
        } else if (roomType != null) {
            rooms = roomRepository.findAllByRoomTypeOrderByIdAsc(roomType);
        } else {
            rooms = roomRepository.findAll();
        }
        return rooms.stream().map(this::mapToResponse).toList();
    }

    private RoomResponse mapToResponse(Room room) {
        RoomResponse response = new RoomResponse();
        response.setId(room.getId());
        response.setLabel(room.getLabel());
        response.setRoomType(room.getRoomType());
        response.setDepartmentId(room.getDepartment().getId());
        response.setDepartmentName(room.getDepartment().getName());
        return response;
    }
}
