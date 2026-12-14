package lab3.pattern.decorator;

import lab3.dto.PersonInfo;

import java.util.List;
import java.util.Objects;

public class BasicReport implements Report {
    @Override
    public String generate(List<PersonInfo> data) {
        Objects.requireNonNull(data, "Список даних для звіту не може бути null");

        StringBuilder sb = new StringBuilder();
        String lineSeparator = System.lineSeparator();

        for (PersonInfo info : data) {
            if (info == null) {
                continue;
            }
            sb.append(info.name())
                    .append(" | ")
                    .append(info.role())
                    .append(lineSeparator);
        }

        return sb.toString();
    }
}
