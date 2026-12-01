public class Patient {
    private final String name;

    public Patient(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
