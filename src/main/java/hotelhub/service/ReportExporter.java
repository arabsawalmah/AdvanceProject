package hotelhub.service;

import java.nio.file.Path;

public interface ReportExporter {

    void export(Report r, Path path);
}
