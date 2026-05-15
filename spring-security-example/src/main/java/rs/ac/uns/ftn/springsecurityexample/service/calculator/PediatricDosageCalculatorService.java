package rs.ac.uns.ftn.springsecurityexample.service.calculator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageCalculationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageCalculationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PediatricDosageProductResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class PediatricDosageCalculatorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PediatricDosageCalculatorService.class);

    private final JdbcTemplate jdbcTemplate;

    public PediatricDosageCalculatorService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        try {
            initializeSchemaAndSeed();
        } catch (Exception ex) {
            LOGGER.error("Neuspešna inicijalizacija demo pedijatrijskog kalkulatora.", ex);
        }
    }

    public List<PediatricDosageProductResponse> getProducts() {
        initializeSchemaAndSeed();

        return jdbcTemplate.query("""
                        SELECT p.product_code,
                               m.name AS medication_name,
                               p.display_name,
                               p.route,
                               p.form,
                               p.strength_description,
                               p.practical_unit,
                               m.typical_ent_use,
                               m.requires_allergy_check
                        FROM medication_product p
                        JOIN medication m ON m.id = p.medication_id
                        ORDER BY m.name, p.display_name
                        """,
                (rs, rowNum) -> {
                    PediatricDosageProductResponse response = new PediatricDosageProductResponse();
                    response.setProductCode(rs.getString("product_code"));
                    response.setMedicationName(rs.getString("medication_name"));
                    response.setDisplayName(rs.getString("display_name"));
                    response.setRoute(rs.getString("route"));
                    response.setForm(rs.getString("form"));
                    response.setStrengthDescription(rs.getString("strength_description"));
                    response.setPracticalUnit(rs.getString("practical_unit"));
                    response.setTypicalEntUse(rs.getString("typical_ent_use"));
                    response.setRequiresAllergyCheck(rs.getBoolean("requires_allergy_check"));
                    return response;
                });
    }

    public PediatricDosageCalculationResponse calculate(PediatricDosageCalculationRequest request) {
        initializeSchemaAndSeed();

        if (request.getAgeMonths() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uzrast u mesecima ne može biti negativan.");
        }

        List<RuleRow> applicableRules = jdbcTemplate.query("""
                        SELECT r.rule_code,
                               r.dose_type,
                               r.dose_mg_per_kg,
                               r.fixed_dose_mg,
                               r.fixed_quantity_per_administration,
                               r.frequency_per_day,
                               r.duration_min_days,
                               r.duration_max_days,
                               r.max_single_dose_mg,
                               r.max_daily_dose_mg,
                               r.administration_instruction,
                               r.warning_text,
                               r.source_reference,
                               p.product_code,
                               p.display_name,
                               p.strength_mg,
                               p.strength_volume_ml,
                               p.strength_description,
                               p.practical_unit,
                               p.rounding_step,
                               m.name AS medication_name
                        FROM pediatric_dosage_rule r
                        JOIN medication_product p ON p.id = r.product_id
                        JOIN medication m ON m.id = p.medication_id
                        WHERE p.product_code = ?
                          AND (? >= COALESCE(r.min_age_months, 0))
                          AND (? <= COALESCE(r.max_age_months, 10000))
                          AND (? >= COALESCE(r.min_weight_kg, 0))
                          AND (? <= COALESCE(r.max_weight_kg, 10000))
                        ORDER BY COALESCE(r.min_age_months, 0) DESC, COALESCE(r.min_weight_kg, 0) DESC
                        """,
                (rs, rowNum) -> new RuleRow(
                        rs.getString("rule_code"),
                        rs.getString("dose_type"),
                        rs.getBigDecimal("dose_mg_per_kg"),
                        rs.getBigDecimal("fixed_dose_mg"),
                        rs.getBigDecimal("fixed_quantity_per_administration"),
                        rs.getBigDecimal("frequency_per_day"),
                        rs.getObject("duration_min_days", Integer.class),
                        rs.getObject("duration_max_days", Integer.class),
                        rs.getBigDecimal("max_single_dose_mg"),
                        rs.getBigDecimal("max_daily_dose_mg"),
                        rs.getString("administration_instruction"),
                        rs.getString("warning_text"),
                        rs.getString("source_reference"),
                        rs.getString("product_code"),
                        rs.getString("display_name"),
                        rs.getBigDecimal("strength_mg"),
                        rs.getBigDecimal("strength_volume_ml"),
                        rs.getString("strength_description"),
                        rs.getString("practical_unit"),
                        rs.getBigDecimal("rounding_step"),
                        rs.getString("medication_name")
                ),
                request.getProductCode(),
                request.getAgeMonths(),
                request.getAgeMonths(),
                request.getWeightKg(),
                request.getWeightKg()
        );

        if (applicableRules.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Za uneti uzrast i težinu ne postoji demo pravilo za izabrani preparat.");
        }

        RuleRow rule = applicableRules.stream()
                .max(Comparator.comparing(RuleRow::ruleCode))
                .orElseThrow();

        BigDecimal frequency = rule.frequencyPerDay();
        BigDecimal dosePerAdministrationMg = calculateDosePerAdministrationMg(rule, request.getWeightKg());
        BigDecimal practicalAmount = calculatePracticalAmount(rule, dosePerAdministrationMg);
        BigDecimal totalDailyDose = dosePerAdministrationMg != null
                ? dosePerAdministrationMg.multiply(frequency)
                : null;
        BigDecimal totalDailyPracticalAmount = practicalAmount != null
                ? practicalAmount.multiply(frequency)
                : null;

        List<String> warnings = new ArrayList<>();
        warnings.add("DEMO podaci služe samo za softversku demonstraciju i lekar mora potvrditi konačnu terapiju.");
        if (rule.warningText() != null && !rule.warningText().isBlank()) {
            warnings.add(rule.warningText());
        }
        if (rule.maxSingleDoseMg() != null && dosePerAdministrationMg != null
                && dosePerAdministrationMg.compareTo(rule.maxSingleDoseMg()) > 0) {
            warnings.add("Izračunata pojedinačna doza prelazi demo maksimalnu pojedinačnu dozu.");
        }
        if (rule.maxDailyDoseMg() != null && totalDailyDose != null
                && totalDailyDose.compareTo(rule.maxDailyDoseMg()) > 0) {
            warnings.add("Izračunata dnevna doza prelazi demo maksimalnu dnevnu dozu.");
        }

        PediatricDosageCalculationResponse response = new PediatricDosageCalculationResponse();
        response.setProductCode(rule.productCode());
        response.setMedicationName(rule.medicationName());
        response.setDisplayName(rule.displayName());
        response.setStrengthDescription(rule.strengthDescription());
        response.setPracticalUnit(rule.practicalUnit());
        response.setDoseType(rule.doseType());
        response.setPatientAgeMonths(request.getAgeMonths());
        response.setPatientWeightKg(scale(request.getWeightKg(), 2));
        response.setDosePerAdministrationMg(scale(dosePerAdministrationMg, 2));
        response.setPracticalAmountPerAdministration(scale(practicalAmount, 2));
        response.setFrequencyPerDay(scale(frequency, 2));
        response.setDurationMinDays(rule.durationMinDays());
        response.setDurationMaxDays(rule.durationMaxDays());
        response.setTotalDailyDoseMg(scale(totalDailyDose, 2));
        response.setTotalDailyPracticalAmount(scale(totalDailyPracticalAmount, 2));
        response.setTotalTherapyPracticalAmountMin(scale(multiplyIfPossible(totalDailyPracticalAmount, rule.durationMinDays()), 2));
        response.setTotalTherapyPracticalAmountMax(scale(multiplyIfPossible(totalDailyPracticalAmount, rule.durationMaxDays()), 2));
        response.setAdministrationInstruction(rule.administrationInstruction());
        response.setWarningText(rule.warningText());
        response.setSourceReference(rule.sourceReference());
        response.setWarnings(warnings);
        return response;
    }

    private BigDecimal calculateDosePerAdministrationMg(RuleRow rule, BigDecimal weightKg) {
        return switch (rule.doseType()) {
            case "MG_PER_KG_PER_DOSE" -> weightKg.multiply(nonNull(rule.doseMgPerKg()));
            case "MG_PER_KG_PER_DAY" -> weightKg.multiply(nonNull(rule.doseMgPerKg()))
                    .divide(nonNull(rule.frequencyPerDay()), 4, RoundingMode.HALF_UP);
            case "FIXED_MG_PER_DOSE" -> rule.fixedDoseMg();
            case "FIXED_PRACTICAL_AMOUNT" -> null;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nepodržan tip doziranja: " + rule.doseType());
        };
    }

    private BigDecimal calculatePracticalAmount(RuleRow rule, BigDecimal dosePerAdministrationMg) {
        if ("FIXED_PRACTICAL_AMOUNT".equals(rule.doseType())) {
            return roundToStep(rule.fixedQuantityPerAdministration(), rule.roundingStep());
        }

        if (dosePerAdministrationMg == null || rule.strengthMg() == null || rule.strengthVolumeMl() == null) {
            return null;
        }

        BigDecimal concentrationMgPerMl = rule.strengthMg()
                .divide(rule.strengthVolumeMl(), 6, RoundingMode.HALF_UP);
        BigDecimal rawAmount = dosePerAdministrationMg.divide(concentrationMgPerMl, 6, RoundingMode.HALF_UP);
        return roundToStep(rawAmount, rule.roundingStep());
    }

    private BigDecimal roundToStep(BigDecimal value, BigDecimal step) {
        if (value == null) {
            return null;
        }
        if (step == null || step.compareTo(BigDecimal.ZERO) <= 0) {
            return scale(value, 2);
        }
        BigDecimal roundedMultiplier = value.divide(step, 0, RoundingMode.HALF_UP);
        return scale(roundedMultiplier.multiply(step), 2);
    }

    private BigDecimal multiplyIfPossible(BigDecimal value, Integer multiplier) {
        if (value == null || multiplier == null) {
            return null;
        }
        return value.multiply(BigDecimal.valueOf(multiplier));
    }

    private BigDecimal scale(BigDecimal value, int scale) {
        return value == null ? null : value.setScale(scale, RoundingMode.HALF_UP);
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private void initializeSchemaAndSeed() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS medication (
                    id BIGSERIAL PRIMARY KEY,
                    code VARCHAR(80) UNIQUE NOT NULL,
                    name VARCHAR(160) NOT NULL,
                    active_ingredient VARCHAR(160),
                    therapeutic_group VARCHAR(120),
                    typical_ent_use TEXT,
                    requires_allergy_check BOOLEAN DEFAULT FALSE,
                    notes TEXT,
                    is_demo_data BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS medication_product (
                    id BIGSERIAL PRIMARY KEY,
                    medication_id BIGINT NOT NULL REFERENCES medication(id) ON DELETE CASCADE,
                    product_code VARCHAR(80) UNIQUE NOT NULL,
                    display_name VARCHAR(200) NOT NULL,
                    route VARCHAR(40) NOT NULL,
                    form VARCHAR(60) NOT NULL,
                    strength_mg NUMERIC(10,2),
                    strength_volume_ml NUMERIC(10,2),
                    strength_description VARCHAR(120),
                    practical_unit VARCHAR(40) NOT NULL,
                    rounding_step NUMERIC(10,2),
                    is_demo_data BOOLEAN DEFAULT TRUE
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS pediatric_dosage_rule (
                    id BIGSERIAL PRIMARY KEY,
                    product_id BIGINT NOT NULL REFERENCES medication_product(id) ON DELETE CASCADE,
                    rule_code VARCHAR(100) UNIQUE NOT NULL,
                    min_age_months INT,
                    max_age_months INT,
                    min_weight_kg NUMERIC(10,2),
                    max_weight_kg NUMERIC(10,2),
                    dose_type VARCHAR(40) NOT NULL,
                    dose_mg_per_kg NUMERIC(10,3),
                    fixed_dose_mg NUMERIC(10,2),
                    fixed_quantity_per_administration NUMERIC(10,2),
                    frequency_per_day NUMERIC(10,2) NOT NULL,
                    duration_min_days INT,
                    duration_max_days INT,
                    max_single_dose_mg NUMERIC(10,2),
                    max_daily_dose_mg NUMERIC(10,2),
                    administration_instruction TEXT,
                    warning_text TEXT,
                    source_reference TEXT,
                    validation_status VARCHAR(40) DEFAULT 'DEMO_NOT_CLINICALLY_VALIDATED',
                    is_demo_data BOOLEAN DEFAULT TRUE
                )
                """);

        Integer medicationCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM medication", Integer.class);
        if (medicationCount != null && medicationCount > 0) {
            return;
        }

        seedMedication("DEMO_AMOX", "DEMO Amoxicillin", "amoxicillin", "Antibiotic",
                "Primer ORL bakterijskih infekcija kao što su određeni otitis/sinusitis scenariji", true,
                "Demo only. Check penicillin allergy and local antibiotic protocol.");
        seedMedication("DEMO_AMOX_CLAV", "DEMO Amoxicillin + clavulanate", "amoxicillin/clavulanate", "Antibiotic",
                "Primer rekurentnih ili selektovanih ORL bakterijskih infekcija", true,
                "Demo only. Check penicillin allergy, GI tolerance and protocol.");
        seedMedication("DEMO_PARACETAMOL", "DEMO Paracetamol", "paracetamol/acetaminophen", "Analgesic/antipyretic",
                "Podrška kod bola ili temperature u ORL stanjima", false,
                "Demo only. Check total daily dose from all products.");
        seedMedication("DEMO_IBUPROFEN", "DEMO Ibuprofen", "ibuprofen", "NSAID analgesic/antipyretic",
                "Podrška kod bola ili temperature u ORL stanjima", false,
                "Demo only. Check contraindications.");
        seedMedication("DEMO_CETIRIZINE", "DEMO Cetirizine", "cetirizine", "Antihistamine",
                "Podrška kod simptoma alergijskog rinitisa", false,
                "Demo only. Check age restrictions and sedation.");
        seedMedication("DEMO_SALINE_NASAL", "DEMO Saline nasal spray", "sodium chloride", "Local nasal preparation",
                "Nosna higijena i suportivna terapija", false,
                "Demo only.");
        seedMedication("DEMO_XYLO_NASAL", "DEMO Xylometazoline nasal spray", "xylometazoline", "Nasal decongestant",
                "Kratkotrajna podrška kod nazalne opstrukcije", false,
                "Demo only. Duration should be limited.");
        seedMedication("DEMO_OTIC_DROPS", "DEMO Otic drops", "local otic preparation", "Ear drops",
                "Spoljašnji slušni kanal nakon pregleda lekara", false,
                "Demo only. Check tympanic membrane status.");

        seedProduct("DEMO_AMOX", "DEMO_AMOX_SUSP_250_5", "DEMO Amoxicillin oral suspension 250 mg / 5 ml",
                "ORAL", "SUSPENSION", decimal("250"), decimal("5"), "250 mg / 5 ml", "ml", decimal("0.5"));
        seedProduct("DEMO_AMOX_CLAV", "DEMO_AMOX_CLAV_SUSP_400_5", "DEMO Amoxicillin + clavulanate oral suspension 400 mg / 5 ml",
                "ORAL", "SUSPENSION", decimal("400"), decimal("5"), "400 mg / 5 ml", "ml", decimal("0.5"));
        seedProduct("DEMO_PARACETAMOL", "DEMO_PARACETAMOL_SYRUP_120_5", "DEMO Paracetamol syrup 120 mg / 5 ml",
                "ORAL", "SYRUP", decimal("120"), decimal("5"), "120 mg / 5 ml", "ml", decimal("0.5"));
        seedProduct("DEMO_IBUPROFEN", "DEMO_IBUPROFEN_SUSP_100_5", "DEMO Ibuprofen suspension 100 mg / 5 ml",
                "ORAL", "SUSPENSION", decimal("100"), decimal("5"), "100 mg / 5 ml", "ml", decimal("0.5"));
        seedProduct("DEMO_CETIRIZINE", "DEMO_CETIRIZINE_SYRUP_5_5", "DEMO Cetirizine syrup 5 mg / 5 ml",
                "ORAL", "SYRUP", decimal("5"), decimal("5"), "5 mg / 5 ml", "ml", decimal("0.5"));
        seedProduct("DEMO_SALINE_NASAL", "DEMO_SALINE_NASAL_SPRAY", "DEMO Saline nasal spray",
                "NASAL", "SPRAY", null, null, "isotonic saline spray", "sprays", decimal("1"));
        seedProduct("DEMO_XYLO_NASAL", "DEMO_XYLO_NASAL_SPRAY", "DEMO Xylometazoline nasal spray pediatric concentration",
                "NASAL", "SPRAY", null, null, "pediatric nasal spray", "sprays", decimal("1"));
        seedProduct("DEMO_OTIC_DROPS", "DEMO_OTIC_DROPS", "DEMO Otic drops",
                "OTIC", "DROPS", null, null, "otic drops", "drops", decimal("1"));

        seedRule("DEMO_AMOX_SUSP_250_5", "DEMO_AMOX_SUSP_RULE_2_12Y", 24, 144, decimal("10"), decimal("45"),
                "MG_PER_KG_PER_DOSE", decimal("10.000"), null, null, decimal("3"), 5, 7,
                decimal("500"), decimal("1500"),
                "Calculate ml from suspension concentration. Give at regular intervals if prescribed.",
                "DEMO DATA ONLY. Check allergy to penicillin, renal/hepatic status, infection severity, local antibiotic guideline and maximum daily dose.");
        seedRule("DEMO_AMOX_CLAV_SUSP_400_5", "DEMO_AMOX_CLAV_SUSP_RULE_2_12Y", 24, 144, decimal("10"), decimal("45"),
                "MG_PER_KG_PER_DOSE", decimal("8.000"), null, null, decimal("2"), 5, 7,
                decimal("500"), decimal("1000"),
                "Calculate ml from suspension concentration. Consider clavulanate component and GI tolerability in real protocols.",
                "DEMO DATA ONLY. Check allergy to penicillin, local antibiotic guideline and maximum daily dose.");
        seedRule("DEMO_PARACETAMOL_SYRUP_120_5", "DEMO_PARACETAMOL_RULE_3M_12Y", 3, 144, decimal("5"), decimal("45"),
                "MG_PER_KG_PER_DOSE", decimal("10.000"), null, null, decimal("4"), 1, 3,
                decimal("500"), decimal("2000"),
                "Calculate ml from syrup concentration. Check all other medicines containing the same active ingredient.",
                "DEMO DATA ONLY. Avoid duplicate products with same ingredient. Check max daily dose and liver risk.");
        seedRule("DEMO_IBUPROFEN_SUSP_100_5", "DEMO_IBUPROFEN_RULE_6M_12Y", 6, 144, decimal("7"), decimal("45"),
                "MG_PER_KG_PER_DOSE", decimal("5.000"), null, null, decimal("3"), 1, 3,
                decimal("300"), decimal("900"),
                "Calculate ml from suspension concentration. Give with food if appropriate.",
                "DEMO DATA ONLY. Check contraindications: dehydration, renal disease, gastric bleeding risk, NSAID sensitivity.");
        seedRule("DEMO_CETIRIZINE_SYRUP_5_5", "DEMO_CETIRIZINE_RULE_2_6Y", 24, 72, decimal("10"), decimal("25"),
                "FIXED_PRACTICAL_AMOUNT", null, null, decimal("2.5"), decimal("2"), 3, 14,
                null, null,
                "Use fixed practical amount in ml according to validated age band in real protocol.",
                "DEMO DATA ONLY. Check age restrictions, sedation, renal considerations and product information.");
        seedRule("DEMO_CETIRIZINE_SYRUP_5_5", "DEMO_CETIRIZINE_RULE_6_12Y", 72, 144, decimal("20"), decimal("45"),
                "FIXED_PRACTICAL_AMOUNT", null, null, decimal("5.0"), decimal("1"), 3, 14,
                null, null,
                "Use fixed practical amount in ml according to validated age band in real protocol.",
                "DEMO DATA ONLY. Check age restrictions, sedation, renal considerations and product information.");
        seedRule("DEMO_SALINE_NASAL_SPRAY", "DEMO_SALINE_NASAL_RULE_0_12Y", 0, 144, null, null,
                "FIXED_PRACTICAL_AMOUNT", null, null, decimal("1"), decimal("4"), 3, 14,
                null, null,
                "Apply fixed number of sprays per nostril according to physician instruction.",
                "DEMO DATA ONLY. Usually supportive local therapy; replace with local protocol.");
        seedRule("DEMO_XYLO_NASAL_SPRAY", "DEMO_XYLO_NASAL_RULE_6_12Y", 72, 144, null, null,
                "FIXED_PRACTICAL_AMOUNT", null, null, decimal("1"), decimal("2"), 1, 3,
                null, null,
                "Apply fixed number of sprays per nostril. Keep duration short according to validated protocol.",
                "DEMO DATA ONLY. Check age limits and avoid prolonged use because of rebound congestion risk.");
        seedRule("DEMO_OTIC_DROPS", "DEMO_OTIC_DROPS_RULE_2_12Y", 24, 144, null, null,
                "FIXED_PRACTICAL_AMOUNT", null, null, decimal("3"), decimal("3"), 3, 5,
                null, null,
                "Apply fixed number of drops in affected ear according to physician instruction.",
                "DEMO DATA ONLY. Physician must check tympanic membrane status and contraindications before otic drops.");
    }

    private void seedMedication(String code, String name, String activeIngredient, String group,
                                String typicalUse, boolean requiresAllergyCheck, String notes) {
        jdbcTemplate.update("""
                        INSERT INTO medication (code, name, active_ingredient, therapeutic_group, typical_ent_use, requires_allergy_check, notes)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                code, name, activeIngredient, group, typicalUse, requiresAllergyCheck, notes);
    }

    private void seedProduct(String medicationCode, String productCode, String displayName, String route,
                             String form, BigDecimal strengthMg, BigDecimal strengthVolumeMl,
                             String strengthDescription, String practicalUnit, BigDecimal roundingStep) {
        Long medicationId = jdbcTemplate.queryForObject(
                "SELECT id FROM medication WHERE code = ?",
                Long.class,
                medicationCode
        );
        jdbcTemplate.update("""
                        INSERT INTO medication_product (medication_id, product_code, display_name, route, form,
                                                        strength_mg, strength_volume_ml, strength_description,
                                                        practical_unit, rounding_step)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                medicationId, productCode, displayName, route, form, strengthMg, strengthVolumeMl,
                strengthDescription, practicalUnit, roundingStep);
    }

    private void seedRule(String productCode, String ruleCode, Integer minAgeMonths, Integer maxAgeMonths,
                          BigDecimal minWeightKg, BigDecimal maxWeightKg, String doseType,
                          BigDecimal doseMgPerKg, BigDecimal fixedDoseMg, BigDecimal fixedQuantityPerAdministration,
                          BigDecimal frequencyPerDay, Integer durationMinDays, Integer durationMaxDays,
                          BigDecimal maxSingleDoseMg, BigDecimal maxDailyDoseMg,
                          String administrationInstruction, String warningText) {
        Long productId = jdbcTemplate.queryForObject(
                "SELECT id FROM medication_product WHERE product_code = ?",
                Long.class,
                productCode
        );
        jdbcTemplate.update("""
                        INSERT INTO pediatric_dosage_rule (
                            product_id, rule_code, min_age_months, max_age_months, min_weight_kg, max_weight_kg,
                            dose_type, dose_mg_per_kg, fixed_dose_mg, fixed_quantity_per_administration,
                            frequency_per_day, duration_min_days, duration_max_days,
                            max_single_dose_mg, max_daily_dose_mg,
                            administration_instruction, warning_text, source_reference
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                productId, ruleCode, minAgeMonths, maxAgeMonths, minWeightKg, maxWeightKg,
                doseType, doseMgPerKg, fixedDoseMg, fixedQuantityPerAdministration, frequencyPerDay,
                durationMinDays, durationMaxDays, maxSingleDoseMg, maxDailyDoseMg,
                administrationInstruction, warningText,
                "Demo placeholder - replace with validated formulary/protocol.");
    }

    private BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    private record RuleRow(
            String ruleCode,
            String doseType,
            BigDecimal doseMgPerKg,
            BigDecimal fixedDoseMg,
            BigDecimal fixedQuantityPerAdministration,
            BigDecimal frequencyPerDay,
            Integer durationMinDays,
            Integer durationMaxDays,
            BigDecimal maxSingleDoseMg,
            BigDecimal maxDailyDoseMg,
            String administrationInstruction,
            String warningText,
            String sourceReference,
            String productCode,
            String displayName,
            BigDecimal strengthMg,
            BigDecimal strengthVolumeMl,
            String strengthDescription,
            String practicalUnit,
            BigDecimal roundingStep,
            String medicationName
    ) {
    }
}
