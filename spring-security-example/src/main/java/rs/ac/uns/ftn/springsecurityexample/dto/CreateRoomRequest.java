package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;

public class CreateRoomRequest {

    @NotBlank(message = "Oznaka prostorije je obavezna.")
    @Size(min = 2, max = 80, message = "Oznaka prostorije mora imati između 2 i 80 karaktera.")
    private String label;
    @NotNull(message = "Tip prostorije je obavezan.")
    private RoomType roomType;
    @NotNull(message = "Odeljenje je obavezno.")
    @Positive(message = "Odeljenje mora imati ispravan identifikator.")
    private Long departmentId;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }
}
