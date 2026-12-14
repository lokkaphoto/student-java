package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {

    private static final String HEADER = "id;label;source;featureCount;status";

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        if (lines.isEmpty()) {
            throw new DataLoadingException("File is empty: " + path, null);
        }

        if (!HEADER.equals(lines.get(0).trim())) {
            throw new DataLoadingException(
                "Unexpected header: '" + lines.get(0) + "'", null);
        }

        List<Sample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            parseLine(line, lineNumber, samples, errors);
        }

        return new LoadResult(samples, errors);
    }

    private void parseLine(String line, int lineNumber,
                           List<Sample> samples, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);

        if (parts.length != 5) {
            errors.add(new ValidationError(lineNumber, null,
                "Expected 5 fields, got " + parts.length));
            return;
        }

        String id = parts[0].trim();
        String label = parts[1].trim();
        String source = parts[2].trim();
        String featureCountStr = parts[3].trim();
        String statusStr = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "id must not be empty"));
            return;
        }
        if (label.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "label", "label must not be empty"));
            return;
        }
        if (source.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "source", "source must not be empty"));
            return;
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(featureCountStr);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "featureCount",
                "Not an integer: '" + featureCountStr + "'"));
            return;
        }

        if (featureCount <= 0) {
            errors.add(new ValidationError(lineNumber, "featureCount",
                "Must be positive, got " + featureCount));
            return;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status",
                "Unknown status: '" + statusStr + "'"));
            return;
        }

        samples.add(new Sample(id, label, source, featureCount, status));
    }
}