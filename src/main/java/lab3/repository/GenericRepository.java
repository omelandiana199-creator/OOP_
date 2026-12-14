package lab3.repository;

import lab3.model.Identifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// Узагальнений клас із обмеженням
public class GenericRepository<T extends Identifiable<String>> {
    private final List<T> dataList = new ArrayList<>();

    public void save(T entity) {
        Objects.requireNonNull(entity, "Сутність не може бути null");
        dataList.add(entity);
    }

    public List<T> findAll() {
        return new ArrayList<>(dataList); // Повертаємо копію для безпеки
    }

    public void replaceAll(List<T> newData) {
        Objects.requireNonNull(newData, "Список даних не може бути null");

        List<T> validatedCopy = new ArrayList<>(newData.size());
        for (T entity : newData) {
            validatedCopy.add(Objects.requireNonNull(entity, "Елемент списку не може бути null"));
        }

        dataList.clear();
        dataList.addAll(validatedCopy);
    }

    public boolean removeById(String id) {
        if (id == null) {
            return false;
        }
        return dataList.removeIf(entity -> Objects.equals(entity.getId(), id));
    }

    // ЛР 5: Використання Optional
    public Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return dataList.stream()
                .filter(entity -> Objects.equals(entity.getId(), id))
                .findFirst();
    }
}
