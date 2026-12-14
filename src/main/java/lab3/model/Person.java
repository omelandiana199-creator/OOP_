package lab3.model;

import java.util.Objects;

public abstract class Person implements Identifiable<String> {
    private final String id;
    private String name;

    protected Person(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID не може бути порожнім");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ім'я не може бути порожнім");
        }
        this.id = id;
        this.name = name;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ім'я не може бути порожнім");
        }
        this.name = name;
    }

    // Абстрактні методи (ЛР 4)
    public abstract String getRole();

    public abstract String getDailyTask();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s [ID: %s, Ім'я: %s]", getRole(), id, name);
    }
}
