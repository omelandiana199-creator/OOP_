package lab3.pattern.facade;

import lab3.model.Faculty;
import lab3.pattern.decorator.BasicReport;
import lab3.pattern.decorator.FooterReportDecorator;
import lab3.pattern.decorator.HeaderReportDecorator;
import lab3.pattern.decorator.Report;
import lab3.pattern.decorator.TimestampReportDecorator;
import lab3.service.FileExportService;
import lab3.service.ReportService;
import lab3.service.UniversityService;

import java.util.Objects;

public class UniversityApiFacade {
    private static final String DEFAULT_DATA_FILE = "api_data.dat";
    private static final String DEFAULT_BACKUP_ARCHIVE = "api_backup.zip";
    private static final String IT_FACULTY_KEY = "IT";

    private final UniversityService universityService;
    private final FileExportService fileService;
    private final ReportService reportService;
    private final Report decoratedReport;

    public UniversityApiFacade(
            UniversityService universityService,
            FileExportService fileService,
            ReportService reportService) {
        this.universityService = Objects.requireNonNull(universityService, "UniversityService не може бути null");
        this.fileService = Objects.requireNonNull(fileService, "FileExportService не може бути null");
        this.reportService = Objects.requireNonNull(reportService, "ReportService не може бути null");
        this.decoratedReport = buildDecoratedReport();
    }

    public void registerNewStudent(String id, String name, String facultyType) {
        if (facultyType == null || facultyType.isBlank()) {
            throw new IllegalArgumentException("Тип факультету не може бути порожнім");
        }
        Faculty faculty = IT_FACULTY_KEY.equalsIgnoreCase(facultyType.trim())
                ? Faculty.IT
                : Faculty.HUMANITARIAN;
        universityService.addStudent(id, name, faculty);
    }

    public void executeSystemBackup() {
        fileService.createZipBackup(DEFAULT_DATA_FILE, DEFAULT_BACKUP_ARCHIVE);
    }

    public String getFullyDecoratedReport() {
        return decoratedReport.generate(reportService.generateUniversityReport());
    }

    private Report buildDecoratedReport() {
        Report report = new BasicReport();
        report = new HeaderReportDecorator(report);
        report = new FooterReportDecorator(report);
        report = new TimestampReportDecorator(report);
        return report;
    }
}
