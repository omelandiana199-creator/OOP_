package lab3.pattern.decorator;

import lab3.dto.PersonInfo;

import java.util.List;

public class FooterReportDecorator extends ReportDecorator {
    private static final String FOOTER = "=============================";

    public FooterReportDecorator(Report wrapped) {
        super(wrapped);
    }

    @Override
    public String generate(List<PersonInfo> data) {
        return super.generate(data) + FOOTER + System.lineSeparator();
    }
}