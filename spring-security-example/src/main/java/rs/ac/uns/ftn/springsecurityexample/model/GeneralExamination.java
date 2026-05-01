package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

@Entity
@Table(name = "GENERAL_EXAMINATIONS")
public class GeneralExamination extends Examination {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examination_type_id", nullable = false)
    private ExaminationType examinationType;

    public ExaminationType getExaminationType() {
        return examinationType;
    }

    public void setExaminationType(ExaminationType examinationType) {
        this.examinationType = examinationType;
    }
}
