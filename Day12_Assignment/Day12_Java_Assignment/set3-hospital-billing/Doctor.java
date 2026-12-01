public class Doctor {
    private final String name;
    private final String department;

    public Doctor(String name, String department) {
        if (name == null || name.trim().isEmpty() ||
            department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name and department are required.");
        }
        this.name = name;
        this.department = department;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }
}
