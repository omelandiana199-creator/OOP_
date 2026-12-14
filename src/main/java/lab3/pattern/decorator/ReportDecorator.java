package lab3.pattern.decorator;

import lab3.dto.PersonInfo;

import java.util.List;
import java.util.Objects;

public abstract class ReportDecorator implements Report {
    protected final Report wrappee;

    protected ReportDecorator(Report wrappee) {
        this.wrappee = Objects.requireNonNull(wrappee, "Обгорнутий звіт (wrappee) не може бути null");
    }

    @Override
    public String generate(List<PersonInfo> data) {
        return wrappee.generate(data);
    }
}
