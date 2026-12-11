package hotelhub.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TextFileReportExporter implements ReportExporter {

    @Override
    public void export(Report r, Path path) {
        try {
            Files.writeString(path, r.format());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write report to " + path.toAbsolutePath(), e);
        }
    }
}
