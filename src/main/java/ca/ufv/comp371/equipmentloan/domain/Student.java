package ca.ufv.comp371.equipmentloan.domain;

public class Student {
    private final String studentID;
    private final String studentName;
    private final GradLevel gradLevel;
    private final StudentStatus status;

    public Student(String studentID, String studentName, GradLevel gradLevel, StudentStatus status) {
        this.studentID = studentID;
        this.studentName = studentName;
        this.gradLevel = gradLevel;
        this.status = status;
    }

    public String getStudentID() { return studentID; }
    public String getStudentName() { return studentName; }
    public GradLevel getGradLevel() { return gradLevel; }
    public StudentStatus getStatus() { return status; }

    public boolean isActive() { return status == StudentStatus.ACTIVE; }
}