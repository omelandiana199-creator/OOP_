package lab3.model;

public enum CourseFormat {
    ONLINE("Дистанційне навчання", false),
    OFFLINE("Очне навчання", true),
    HYBRID("Змішане навчання", true);

    private final String description;
    private final boolean requiresClassroom;

    CourseFormat(String description, boolean requiresClassroom) {
        this.description = description;
        this.requiresClassroom = requiresClassroom;
    }

    public String getDescription() {
        return description;
    }

    public boolean requiresClassroom() {
        return requiresClassroom;
    }

    @Override
    public String toString() {
        return description;
    }
}
