package rs.ac.uns.ftn.springsecurityexample.dto;

public class CreateExaminationReportRequest {

    private Long doctorId;
    private String findingText;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getFindingText() {
        return findingText;
    }

    public void setFindingText(String findingText) {
        this.findingText = findingText;
    }

}
