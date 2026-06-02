package dev.asadmaiga;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/* ===================================================================================
 * MAIN APPLICATION
 * Entry point of the simulation demonstrating Dependency Injection and Use Cases.
 * =================================================================================== */

public class HospitalAutomationEnterprise {

    public static void main(String[] args) {
        // Initialize Repositories
        ExaminationRepository examinationRepository = new InMemoryExaminationRepository();
        SurgeryRepository surgeryRepository = new InMemorySurgeryRepository();

        // Initialize Services
        HospitalAnalyticsService analyticsService = new HospitalAnalyticsService(examinationRepository, surgeryRepository);
        SurgeryService surgeryService = new SurgeryService(surgeryRepository);
        ExaminationService examinationService = new ExaminationService(examinationRepository);

        // Create Mock Data
        Patient patient1 = new Patient(1L, "Ahmet Yılmaz");
        Patient patient2 = new Patient(2L, "Ayşe Demir");

        Doctor doctor1 = new Doctor(1L, "Dr. Ali", true, new BigDecimal("5000.00"));
        Doctor doctor2 = new Doctor(2L, "Dr. Veli", false, new BigDecimal("2000.00"));

        Nurse nurse1 = new Nurse(1L, "Hemşire Fatma");
        Nurse nurse2 = new Nurse(2L, "Hemşire Zeynep");

        SurgeryMaterial scalpel = new SurgeryMaterial("Neşter", 2, new BigDecimal("150.50"));
        SurgeryMaterial anesthesia = new SurgeryMaterial("Anestezi İlacı", 1, new BigDecimal("1200.00"));

        try {
            // Simulating Examinations
            examinationService.recordExamination(patient1, LocalDate.of(2026, 5, 10));
            examinationService.recordExamination(patient1, LocalDate.of(2026, 5, 15));
            examinationService.recordExamination(patient1, LocalDate.of(2026, 5, 20));

            examinationService.recordExamination(patient2, LocalDate.of(2026, 5, 10));

            // Simulating Surgeries
            Surgery surgery1 = new Surgery(patient1, LocalDate.of(2026, 6, 1));
            surgery1.addDoctor(doctor1);
            surgery1.addNurse(nurse1);
            surgery1.addNurse(nurse2);
            surgery1.addMaterial(scalpel);
            surgery1.addMaterial(anesthesia);

            surgeryService.performSurgery(surgery1);

            Surgery surgery2 = new Surgery(patient2, LocalDate.of(2026, 6, 5));
            surgery2.addDoctor(doctor1);
            surgery2.addNurse(nurse1);
            surgery2.addMaterial(new SurgeryMaterial("Kalp Pili", 1, new BigDecimal("25000.00")));

            surgeryService.performSurgery(surgery2);

        } catch (BusinessRuleException e) {
            System.err.println("Error: " + e.getMessage());
        }

        // Reports
        System.out.println("--- REPORTS ---");

        int targetYear = 2026;
        Optional<Patient> mostExamined = analyticsService.findPatientWithMostExaminationsInYear(targetYear);
        mostExamined.ifPresentOrElse(
                p -> System.out.println("Patient with the most exams in " + targetYear + ": " + p.getName()),
                () -> System.out.println("No examinations found for the year " + targetYear)
        );

        BigDecimal maxSurgeryCost = analyticsService.calculateHighestSurgeryCost();
        System.out.println("Highest surgery cost recorded: " + maxSurgeryCost + " TRY");
    }
}

/* ===================================================================================
 * CORE DOMAIN ENTITIES & VALUE OBJECTS
 * Represents the business models, strict validation, and core relationships.
 * =================================================================================== */

abstract class Person {
    private final Long id;
    private final String name;

    public Person(Long id, String name) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Id must be greater than zero.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be null or empty.");
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }
}

class Patient extends Person {
    public Patient(Long id, String name) {
        super(id, name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patient patient = (Patient) o;
        return getId().equals(patient.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}

class Doctor extends Person {
    private final boolean operator;
    private final BigDecimal surgeryFee;

    public Doctor(Long id, String name, boolean operator, BigDecimal surgeryFee) {
        super(id, name);
        this.operator = operator;
        this.surgeryFee = surgeryFee;
    }

    public boolean isOperator() {
        return operator;
    }

    public BigDecimal getSurgeryFee() {
        return surgeryFee;
    }
}

class Nurse extends Person {
    public Nurse(Long id, String name) {
        super(id, name);
    }
}

class SurgeryMaterial {
    private final String name;
    private final int quantity;
    private final BigDecimal unitPrice;

    public SurgeryMaterial(String name, int quantity, BigDecimal unitPrice) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be null or empty.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Unit price must be greater than zero.");

        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}

abstract class Appointment {
    private final Patient patient;
    private final LocalDate date;

    public Appointment(Patient patient, LocalDate date) {
        if (patient == null || date == null) {
            throw new IllegalArgumentException("Patient and date cannot be null.");
        }
        this.patient = patient;
        this.date = date;
    }

    public Patient getPatient() {
        return patient;
    }

    public LocalDate getDate() {
        return date;
    }
}

class Examination extends Appointment {
    public Examination(Patient patient, LocalDate date) {
        super(patient, date);
    }
}

class Surgery extends Appointment {
    private final Set<Doctor> doctors = new HashSet<>();
    private final Set<Nurse> nurses = new HashSet<>();
    private final List<SurgeryMaterial> materials = new ArrayList<>();

    public Surgery(Patient patient, LocalDate date) {
        super(patient, date);
    }

    public void addDoctor(Doctor doctor) {
        if (doctor == null || !doctor.isOperator()) {
            throw new BusinessRuleException("Only operator doctors can participate in surgeries.");
        }
        doctors.add(doctor);
    }

    public void addNurse(Nurse nurse) {
        if (nurse == null) {
            throw new IllegalArgumentException("Nurse cannot be null.");
        }
        if (nurses.size() >= 5) {
            throw new BusinessRuleException("A maximum of 5 nurses can participate in a surgery.");
        }
        nurses.add(nurse);
    }

    public void addMaterial(SurgeryMaterial material) {
        if (material == null) {
            throw new IllegalArgumentException("Material cannot be null.");
        }
        materials.add(material);
    }

    public BigDecimal calculateTotalCost() {
        BigDecimal materialCost = materials.stream()
                .map(m -> m.getUnitPrice().multiply(BigDecimal.valueOf(m.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal doctorCost = doctors.stream()
                .map(Doctor::getSurgeryFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return materialCost.add(doctorCost);
    }

    public Set<Doctor> getDoctors() {
        return Collections.unmodifiableSet(doctors);
    }

    public Set<Nurse> getNurses() {
        return Collections.unmodifiableSet(nurses);
    }
}

/* ===================================================================================
 * BUSINESS EXCEPTIONS
 * Custom exceptions to handle domain-specific rule violations.
 * =================================================================================== */

class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}

/* ===================================================================================
 * REPOSITORY INTERFACES (DATA ACCESS CONTRACTS)
 * Abstracts the data persistence mechanisms to support Dependency Inversion.
 * =================================================================================== */

interface ExaminationRepository {
    void save(Examination examination);
    long countByPatientAndMonth(Patient patient, YearMonth month);
    List<Examination> findAll();
}

interface SurgeryRepository {
    void save(Surgery surgery);
    boolean hasSurgeryInYear(Patient patient, int year);
    List<Surgery> findAll();
}

/* ===================================================================================
 * IN-MEMORY REPOSITORY IMPLEMENTATIONS
 * Concrete implementations of the repositories for simulation purposes.
 * =================================================================================== */

class InMemoryExaminationRepository implements ExaminationRepository {
    private final List<Examination> examinations = new ArrayList<>();

    @Override
    public void save(Examination examination) {
        examinations.add(examination);
    }

    @Override
    public long countByPatientAndMonth(Patient patient, YearMonth month) {
        return examinations.stream()
                .filter(e -> e.getPatient().equals(patient) && YearMonth.from(e.getDate()).equals(month))
                .count();
    }

    @Override
    public List<Examination> findAll() {
        return new ArrayList<>(examinations);
    }
}

class InMemorySurgeryRepository implements SurgeryRepository {
    private final List<Surgery> surgeries = new ArrayList<>();

    @Override
    public void save(Surgery surgery) {
        surgeries.add(surgery);
    }

    @Override
    public boolean hasSurgeryInYear(Patient patient, int year) {
        return surgeries.stream()
                .anyMatch(s -> s.getPatient().equals(patient) && s.getDate().getYear() == year);
    }

    @Override
    public List<Surgery> findAll() {
        return new ArrayList<>(surgeries);
    }
}

/* ===================================================================================
 * BUSINESS LOGIC / SERVICE LAYER
 * Orchestrates business use cases, enforcing domain rules and utilizing repositories.
 * =================================================================================== */

class HospitalAnalyticsService {
    private final ExaminationRepository examinationRepository;
    private final SurgeryRepository surgeryRepository;

    public HospitalAnalyticsService(ExaminationRepository examinationRepository, SurgeryRepository surgeryRepository) {
        this.examinationRepository = examinationRepository;
        this.surgeryRepository = surgeryRepository;
    }

    public Optional<Patient> findPatientWithMostExaminationsInYear(int year) {
        return examinationRepository.findAll().stream()
                .filter(e -> e.getDate().getYear() == year)
                .collect(Collectors.groupingBy(Examination::getPatient, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public BigDecimal calculateHighestSurgeryCost() {
        return surgeryRepository.findAll().stream()
                .map(Surgery::calculateTotalCost)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }
}

class ExaminationService {
    private final ExaminationRepository repository;

    public ExaminationService(ExaminationRepository repository) {
        this.repository = repository;
    }

    public void recordExamination(Patient patient, LocalDate date) {
        YearMonth targetMonth = YearMonth.from(date);
        long exams = repository.countByPatientAndMonth(patient, targetMonth);

        if (exams >= 3) {
            throw new BusinessRuleException("A patient can have at most 3 exams per month.");
        }

        repository.save(new Examination(patient, date));
    }
}

class SurgeryService {
    private final SurgeryRepository repository;

    public SurgeryService(SurgeryRepository repository) {
        this.repository = repository;
    }

    public void performSurgery(Surgery surgery) {
        if (surgery.getDoctors().isEmpty()) {
            throw new BusinessRuleException("At least one operator doctor must participate in the surgery.");
        }

        boolean alreadyOperatedThisYear = repository.hasSurgeryInYear(surgery.getPatient(), surgery.getDate().getYear());
        if (alreadyOperatedThisYear) {
            throw new BusinessRuleException("A patient can only have one surgery per year.");
        }

        repository.save(surgery);
    }
}