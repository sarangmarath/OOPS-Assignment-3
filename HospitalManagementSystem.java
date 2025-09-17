import java.time.LocalDate;
import java.util.*;

// ------------------- MAIN CLASS -------------------
public class HospitalManagementSystem {
    public static void main(String[] args) {
        // Create medical record
        MedicalRecord record = new MedicalRecord(
                "DNA12345",
                new String[]{"Peanuts", "Pollen"},
                new String[]{"Asthma"},
                LocalDate.of(1990, 5, 20),
                "O+"
        );

        // Create patient with standard admission
        Patient patient = new Patient("John Doe", "Emergency: 911", "HealthInsure", 101, "Dr. Smith", record);

        // Create staff
        Doctor doctor = new Doctor("LIC123", "Cardiology", Set.of("ACLS", "BLS"));
        Nurse nurse = new Nurse("NURSE001", "Night", List.of("RN", "CPR"));
        Administrator admin = new Administrator("ADMIN001", List.of("ViewReports", "ManageAdmissions"));

        // Admit patient using HospitalSystem
        HospitalSystem hospitalSystem = new HospitalSystem();
        hospitalSystem.admitPatient(patient, doctor);    // Should succeed
        hospitalSystem.admitPatient(patient, nurse);     // Should succeed
        hospitalSystem.admitPatient(patient, admin);     // Should succeed

        // Print public info
        System.out.println(patient.getPublicInfo());
        System.out.println("Allergic to Peanuts? " + record.isAllergicTo("Peanuts"));
    }
}

// ------------------- MEDICAL RECORD (Immutable) -------------------
final class MedicalRecord {
    private final String recordId;
    private final String patientDNA;
    private final String[] allergies;
    private final String[] medicalHistory;
    private final LocalDate birthDate;
    private final String bloodType;

    public MedicalRecord(String patientDNA, String[] allergies, String[] medicalHistory, LocalDate birthDate, String bloodType) {
        if (patientDNA == null || patientDNA.isEmpty()) throw new IllegalArgumentException("DNA cannot be empty");
        if (allergies == null) allergies = new String[0];
        if (medicalHistory == null) medicalHistory = new String[0];
        if (birthDate == null) throw new IllegalArgumentException("BirthDate required");
        if (bloodType == null || bloodType.isEmpty()) throw new IllegalArgumentException("BloodType required");

        this.recordId = UUID.randomUUID().toString();
        this.patientDNA = patientDNA;
        this.allergies = allergies.clone();
        this.medicalHistory = medicalHistory.clone();
        this.birthDate = birthDate;
        this.bloodType = bloodType;
    }

    public String getRecordId() { return recordId; }
    public String getPatientDNA() { return patientDNA; }
    public String[] getAllergies() { return allergies.clone(); }
    public String[] getMedicalHistory() { return medicalHistory.clone(); }
    public LocalDate getBirthDate() { return birthDate; }
    public String getBloodType() { return bloodType; }

    public final boolean isAllergicTo(String substance) {
        for (String a : allergies) {
            if (a.equalsIgnoreCase(substance)) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "MedicalRecord{" +
                "recordId='" + recordId + '\'' +
                ", birthDate=" + birthDate +
                ", bloodType='" + bloodType + '\'' +
                ", allergies=" + Arrays.toString(allergies) +
                ", history=" + Arrays.toString(medicalHistory) +
                '}';
    }
}

// ------------------- PATIENT CLASS -------------------
class Patient {
    private final String patientId;
    private final MedicalRecord medicalRecord;

    private String currentName;
    private String emergencyContact;
    private String insuranceInfo;
    private int roomNumber;
    private String attendingPhysician;

    static int counter = 1000;

    // Constructor chaining for emergency admission
    public Patient(String currentName, String emergencyContact) {
        this(currentName, emergencyContact, "", 0, "", null);
    }

    // Standard admission
    public Patient(String currentName, String emergencyContact, String insuranceInfo, int roomNumber, String attendingPhysician, MedicalRecord medicalRecord) {
        this.patientId = "PAT" + (++counter);
        this.currentName = currentName;
        this.emergencyContact = emergencyContact;
        this.insuranceInfo = insuranceInfo;
        this.roomNumber = roomNumber;
        this.attendingPhysician = attendingPhysician;
        this.medicalRecord = medicalRecord;
    }

    // Getters & Setters (JavaBean)
    public String getPatientId() { return patientId; }
    public MedicalRecord getMedicalRecord() { return medicalRecord; }

    public String getCurrentName() { return currentName; }
    public void setCurrentName(String currentName) { this.currentName = currentName; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getInsuranceInfo() { return insuranceInfo; }
    public void setInsuranceInfo(String insuranceInfo) { this.insuranceInfo = insuranceInfo; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getAttendingPhysician() { return attendingPhysician; }
    public void setAttendingPhysician(String attendingPhysician) { this.attendingPhysician = attendingPhysician; }

    // Package-private for staff
    String getBasicInfo() {
        return "Patient{" +
                "patientId='" + patientId + '\'' +
                ", name='" + currentName + '\'' +
                ", room=" + roomNumber +
                '}';
    }

    // Public for non-sensitive info
    public String getPublicInfo() {
        return "Patient Public Info: " +
                "Name='" + currentName + '\'' +
                ", Room=" + roomNumber;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "patientId='" + patientId + '\'' +
                ", name='" + currentName + '\'' +
                ", room=" + roomNumber +
                ", physician='" + attendingPhysician + '\'' +
                '}';
    }
}

// ------------------- MEDICAL STAFF CLASSES -------------------
class Doctor {
    private final String licenseNumber;
    private final String specialty;
    private final Set<String> certifications;

    public Doctor(String licenseNumber, String specialty, Set<String> certifications) {
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
        this.certifications = new HashSet<>(certifications);
    }

    public String getLicenseNumber() { return licenseNumber; }
    public String getSpecialty() { return specialty; }
    public Set<String> getCertifications() { return new HashSet<>(certifications); }
}

class Nurse {
    private final String nurseId;
    private final String shift;
    private final List<String> qualifications;

    public Nurse(String nurseId, String shift, List<String> qualifications) {
        this.nurseId = nurseId;
        this.shift = shift;
        this.qualifications = new ArrayList<>(qualifications);
    }

    public String getNurseId() { return nurseId; }
    public String getShift() { return shift; }
    public List<String> getQualifications() { return new ArrayList<>(qualifications); }
}

class Administrator {
    private final String adminId;
    private final List<String> accessPermissions;

    public Administrator(String adminId, List<String> accessPermissions) {
        this.adminId = adminId;
        this.accessPermissions = new ArrayList<>(accessPermissions);
    }

    public String getAdminId() { return adminId; }
    public List<String> getAccessPermissions() { return new ArrayList<>(accessPermissions); }
}

// ------------------- HOSPITAL SYSTEM -------------------
class HospitalSystem {
    private final Map<String, Object> patientRegistry = new HashMap<>();

    public boolean admitPatient(Object patient, Object staff) {
        if (validateStaffAccess(staff, patient)) {
            if (patient instanceof Patient p) {
                patientRegistry.put(p.getPatientId(), p);
                System.out.println("Patient admitted: " + p.getPatientId());
                return true;
            }
        } else {
            System.out.println("Staff cannot access patient data!");
        }
        return false;
    }

    private boolean validateStaffAccess(Object staff, Object patient) {
        // Simple role-based validation
        if (staff instanceof Doctor) return true;
        if (staff instanceof Nurse) return true;
        if (staff instanceof Administrator) return true;
        return false;
    }

    // Package-private method example
    void internalAudit() {
        System.out.println("Hospital Audit: Total patients = " + patientRegistry.size());
    }
}
