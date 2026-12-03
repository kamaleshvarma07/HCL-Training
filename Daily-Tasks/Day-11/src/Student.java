public final class Student {
    private final int id;
    private final String name;

    public Student(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object other) {
        return other instanceof Student student && id == student.id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}
