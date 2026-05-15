package rs.ac.uns.ftn.springsecurityexample.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PediatricDosageCalculationResponse {

    private String productCode;
    private String medicationName;
    private String displayName;
    private String strengthDescription;
    private String practicalUnit;
    private String doseType;
    private BigDecimal patientWeightKg;
    private Integer patientAgeMonths;
    private BigDecimal dosePerAdministrationMg;
    private BigDecimal practicalAmountPerAdministration;
    private BigDecimal frequencyPerDay;
    private Integer durationMinDays;
    private Integer durationMaxDays;
    private BigDecimal totalDailyDoseMg;
    private BigDecimal totalDailyPracticalAmount;
    private BigDecimal totalTherapyPracticalAmountMin;
    private BigDecimal totalTherapyPracticalAmountMax;
    private String administrationInstruction;
    private String warningText;
    private String sourceReference;
    private List<String> warnings = new ArrayList<>();

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getStrengthDescription() {
        return strengthDescription;
    }

    public void setStrengthDescription(String strengthDescription) {
        this.strengthDescription = strengthDescription;
    }

    public String getPracticalUnit() {
        return practicalUnit;
    }

    public void setPracticalUnit(String practicalUnit) {
        this.practicalUnit = practicalUnit;
    }

    public String getDoseType() {
        return doseType;
    }

    public void setDoseType(String doseType) {
        this.doseType = doseType;
    }

    public BigDecimal getPatientWeightKg() {
        return patientWeightKg;
    }

    public void setPatientWeightKg(BigDecimal patientWeightKg) {
        this.patientWeightKg = patientWeightKg;
    }

    public Integer getPatientAgeMonths() {
        return patientAgeMonths;
    }

    public void setPatientAgeMonths(Integer patientAgeMonths) {
        this.patientAgeMonths = patientAgeMonths;
    }

    public BigDecimal getDosePerAdministrationMg() {
        return dosePerAdministrationMg;
    }

    public void setDosePerAdministrationMg(BigDecimal dosePerAdministrationMg) {
        this.dosePerAdministrationMg = dosePerAdministrationMg;
    }

    public BigDecimal getPracticalAmountPerAdministration() {
        return practicalAmountPerAdministration;
    }

    public void setPracticalAmountPerAdministration(BigDecimal practicalAmountPerAdministration) {
        this.practicalAmountPerAdministration = practicalAmountPerAdministration;
    }

    public BigDecimal getFrequencyPerDay() {
        return frequencyPerDay;
    }

    public void setFrequencyPerDay(BigDecimal frequencyPerDay) {
        this.frequencyPerDay = frequencyPerDay;
    }

    public Integer getDurationMinDays() {
        return durationMinDays;
    }

    public void setDurationMinDays(Integer durationMinDays) {
        this.durationMinDays = durationMinDays;
    }

    public Integer getDurationMaxDays() {
        return durationMaxDays;
    }

    public void setDurationMaxDays(Integer durationMaxDays) {
        this.durationMaxDays = durationMaxDays;
    }

    public BigDecimal getTotalDailyDoseMg() {
        return totalDailyDoseMg;
    }

    public void setTotalDailyDoseMg(BigDecimal totalDailyDoseMg) {
        this.totalDailyDoseMg = totalDailyDoseMg;
    }

    public BigDecimal getTotalDailyPracticalAmount() {
        return totalDailyPracticalAmount;
    }

    public void setTotalDailyPracticalAmount(BigDecimal totalDailyPracticalAmount) {
        this.totalDailyPracticalAmount = totalDailyPracticalAmount;
    }

    public BigDecimal getTotalTherapyPracticalAmountMin() {
        return totalTherapyPracticalAmountMin;
    }

    public void setTotalTherapyPracticalAmountMin(BigDecimal totalTherapyPracticalAmountMin) {
        this.totalTherapyPracticalAmountMin = totalTherapyPracticalAmountMin;
    }

    public BigDecimal getTotalTherapyPracticalAmountMax() {
        return totalTherapyPracticalAmountMax;
    }

    public void setTotalTherapyPracticalAmountMax(BigDecimal totalTherapyPracticalAmountMax) {
        this.totalTherapyPracticalAmountMax = totalTherapyPracticalAmountMax;
    }

    public String getAdministrationInstruction() {
        return administrationInstruction;
    }

    public void setAdministrationInstruction(String administrationInstruction) {
        this.administrationInstruction = administrationInstruction;
    }

    public String getWarningText() {
        return warningText;
    }

    public void setWarningText(String warningText) {
        this.warningText = warningText;
    }

    public String getSourceReference() {
        return sourceReference;
    }

    public void setSourceReference(String sourceReference) {
        this.sourceReference = sourceReference;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
}
