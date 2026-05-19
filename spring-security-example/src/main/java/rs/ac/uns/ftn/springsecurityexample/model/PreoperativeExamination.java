package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PREOPERATIVE_EXAMINATIONS")
public class PreoperativeExamination extends Examination {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operation_id")
    private Operation operation;

    @Column(name = "operation_message", nullable = false)
    private String operationMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "asa_classification", nullable = false)
    private AsaClassification asaClassification;

    public String getOperationMessage() {
        return operationMessage;
    }

    public Operation getOperation() {
        return operation;
    }

    public void setOperation(Operation operation) {
        this.operation = operation;
    }

    public void setOperationMessage(String operationMessage) {
        this.operationMessage = operationMessage;
    }

    public AsaClassification getAsaClassification() {
        return asaClassification;
    }

    public void setAsaClassification(AsaClassification asaClassification) {
        this.asaClassification = asaClassification;
    }
}
