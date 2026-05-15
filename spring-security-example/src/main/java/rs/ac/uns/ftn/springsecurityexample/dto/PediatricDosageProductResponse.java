package rs.ac.uns.ftn.springsecurityexample.dto;

public class PediatricDosageProductResponse {

    private String productCode;
    private String medicationName;
    private String displayName;
    private String route;
    private String form;
    private String strengthDescription;
    private String practicalUnit;
    private String typicalEntUse;
    private Boolean requiresAllergyCheck;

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

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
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

    public String getTypicalEntUse() {
        return typicalEntUse;
    }

    public void setTypicalEntUse(String typicalEntUse) {
        this.typicalEntUse = typicalEntUse;
    }

    public Boolean getRequiresAllergyCheck() {
        return requiresAllergyCheck;
    }

    public void setRequiresAllergyCheck(Boolean requiresAllergyCheck) {
        this.requiresAllergyCheck = requiresAllergyCheck;
    }
}
