package com.labledger.config;

import com.labledger.entity.*;
import com.labledger.entity.enums.*;
import com.labledger.repository.*;
import com.labledger.util.CodeGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds demo data on first run so the application is usable out of the box.
 * Only runs when the users table is empty, so it never overwrites real data.
 * Demo credentials are documented in README.md / .env.example.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final TestTypeRepository testTypeRepository;
    private final SampleRepository sampleRepository;
    private final TestRequestRepository testRequestRepository;
    private final TestResultRepository testResultRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PatientRepository patientRepository,
                       TestTypeRepository testTypeRepository, SampleRepository sampleRepository,
                       TestRequestRepository testRequestRepository, TestResultRepository testResultRepository,
                       InventoryItemRepository inventoryItemRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.testTypeRepository = testTypeRepository;
        this.sampleRepository = sampleRepository;
        this.testRequestRepository = testRequestRepository;
        this.testResultRepository = testResultRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("admin", "admin@labledger.local", "Admin123!", "Ada Admin", Role.ADMINISTRATOR);
        User manager = createUser("manager", "manager@labledger.local", "Manager123!", "Mia Manager", Role.LAB_MANAGER);
        User tech = createUser("tech", "tech@labledger.local", "Tech123!", "Tom Technician", Role.LAB_TECHNICIAN);

        TestType cbc = createTestType("CBC", "Complete Blood Count", "Hematology", "10^3/uL", 4.5, 11.0, null, "25.00");
        TestType glucose = createTestType("GLU", "Fasting Blood Glucose", "Chemistry", "mg/dL", 70.0, 99.0, null, "12.00");
        TestType lipid = createTestType("LIPID", "Lipid Panel - Total Cholesterol", "Chemistry", "mg/dL", 0.0, 200.0, null, "35.00");
        TestType tsh = createTestType("TSH", "Thyroid Stimulating Hormone", "Endocrinology", "mIU/L", 0.4, 4.0, null, "40.00");
        testTypeRepository.save(cbc);
        testTypeRepository.save(glucose);
        testTypeRepository.save(lipid);
        testTypeRepository.save(tsh);

        Patient p1 = createPatient("John", "Doe", LocalDate.of(1985, 4, 12), Gender.MALE, "555-0101", "john.doe@example.com");
        Patient p2 = createPatient("Jane", "Smith", LocalDate.of(1992, 9, 3), Gender.FEMALE, "555-0102", "jane.smith@example.com");
        Patient p3 = createPatient("Ali", "Khan", LocalDate.of(1978, 1, 20), Gender.MALE, "555-0103", "ali.khan@example.com");
        patientRepository.save(p1);
        patientRepository.save(p2);
        patientRepository.save(p3);

        Sample s1 = createSample(p1, "Whole Blood", SampleStatus.RECEIVED, admin, tech);
        Sample s2 = createSample(p2, "Serum", SampleStatus.PROCESSING, manager, tech);
        Sample s3 = createSample(p3, "Serum", SampleStatus.REGISTERED, admin, null);
        sampleRepository.save(s1);
        sampleRepository.save(s2);
        sampleRepository.save(s3);

        TestRequest tr1 = createTestRequest(s1, cbc, manager, tech, TestRequestStatus.IN_PROGRESS, Priority.ROUTINE);
        TestRequest tr2 = createTestRequest(s2, glucose, manager, tech, TestRequestStatus.ASSIGNED, Priority.URGENT);
        TestRequest tr3 = createTestRequest(s3, lipid, admin, null, TestRequestStatus.PENDING, Priority.ROUTINE);
        testRequestRepository.save(tr1);
        testRequestRepository.save(tr2);
        testRequestRepository.save(tr3);

        TestResult result1 = new TestResult();
        result1.setTestRequest(tr1);
        result1.setResultValue("7.2");
        result1.setUnit("10^3/uL");
        result1.setReferenceRange("4.5 - 11.0 10^3/uL");
        result1.setFlag(ResultFlag.NORMAL);
        result1.setPerformedBy(tech);
        result1.setPerformedAt(LocalDateTime.now().minusHours(2));
        result1.setStatus(ResultStatus.PENDING_REVIEW);
        testResultRepository.save(result1);

        InventoryItem reagent1 = createInventoryItem("CBC Reagent Kit", "Reagent", "kit", 15, 5, "MedSupply Co.", LocalDate.now().plusMonths(8));
        InventoryItem reagent2 = createInventoryItem("Glucose Test Strips", "Consumable", "box", 3, 10, "MedSupply Co.", LocalDate.now().plusMonths(5));
        InventoryItem vial = createInventoryItem("Vacutainer Tubes (EDTA)", "Consumable", "box", 40, 15, "LabGear Inc.", LocalDate.now().plusYears(1));
        inventoryItemRepository.save(reagent1);
        inventoryItemRepository.save(reagent2);
        inventoryItemRepository.save(vial);
    }

    private User createUser(String username, String email, String rawPassword, String fullName, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private TestType createTestType(String code, String name, String category, String unit,
                                     Double low, Double high, String refText, String price) {
        TestType t = new TestType();
        t.setCode(code);
        t.setName(name);
        t.setCategory(category);
        t.setUnit(unit);
        t.setReferenceRangeLow(low);
        t.setReferenceRangeHigh(high);
        t.setReferenceRangeText(refText);
        t.setPrice(new BigDecimal(price));
        t.setActive(true);
        return t;
    }

    private Patient createPatient(String first, String last, LocalDate dob, Gender gender, String phone, String email) {
        Patient p = new Patient();
        p.setPatientCode(CodeGenerator.generate("PT"));
        p.setFirstName(first);
        p.setLastName(last);
        p.setDateOfBirth(dob);
        p.setGender(gender);
        p.setPhone(phone);
        p.setEmail(email);
        return p;
    }

    private Sample createSample(Patient patient, String type, SampleStatus status, User registeredBy, User collectedBy) {
        Sample s = new Sample();
        s.setSampleCode(CodeGenerator.generate("SMP"));
        s.setPatient(patient);
        s.setSampleType(type);
        s.setStatus(status);
        s.setRegisteredBy(registeredBy);
        s.setCollectedBy(collectedBy);
        if (collectedBy != null) s.setCollectedAt(LocalDateTime.now().minusHours(3));
        if (status == SampleStatus.PROCESSING || status == SampleStatus.RECEIVED) s.setReceivedAt(LocalDateTime.now().minusHours(2));
        return s;
    }

    private TestRequest createTestRequest(Sample sample, TestType testType, User requestedBy, User technician,
                                           TestRequestStatus status, Priority priority) {
        TestRequest tr = new TestRequest();
        tr.setSample(sample);
        tr.setTestType(testType);
        tr.setRequestedBy(requestedBy);
        tr.setAssignedTechnician(technician);
        tr.setStatus(status);
        tr.setPriority(priority);
        tr.setRequestedAt(LocalDateTime.now().minusHours(4));
        return tr;
    }

    private InventoryItem createInventoryItem(String name, String category, String uom, int qty, int reorder,
                                               String supplier, LocalDate expiry) {
        InventoryItem i = new InventoryItem();
        i.setName(name);
        i.setCategory(category);
        i.setUnitOfMeasure(uom);
        i.setQuantityOnHand(qty);
        i.setReorderLevel(reorder);
        i.setSupplier(supplier);
        i.setExpiryDate(expiry);
        return i;
    }
}
