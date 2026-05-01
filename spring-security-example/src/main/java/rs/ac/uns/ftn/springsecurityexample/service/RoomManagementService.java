package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CreateRoomRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.RoomResponse;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;

import java.util.List;

public interface RoomManagementService {
    RoomResponse create(CreateRoomRequest request);
    List<RoomResponse> findAll(Long departmentId, RoomType roomType);
}
