package lab3.pattern.decorator;

import lab3.dto.PersonInfo;

import java.util.List;

public class HeaderReportDecorator extends ReportDecorator {
    private static final String HEADER = "=== УНІВЕРСИТЕТСЬКИЙ ЗВІТ ===";

    public HeaderReportDecorator(Report wrappee) {
        super(wrappee);
    }

    @Override
    public String generate(List<PersonInfo> data) {
        return HEADER + System.lineSeparator() + super.generate(data);
    }
}
