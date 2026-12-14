package lab3.pattern.decorator;

import lab3.dto.PersonInfo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TimestampReportDecorator extends ReportDecorator {
    private static final String TIMESTAMP_PREFIX = "Час генерації: ";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public TimestampReportDecorator(Report wrappee) {
        super(wrappee);
    }

    @Override
    public String generate(List<PersonInfo> data) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        return super.generate(data) + TIMESTAMP_PREFIX + timestamp + System.lineSeparator();
    }
}
