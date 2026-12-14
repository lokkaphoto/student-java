package edu.course.lab05;

import java.util.List;

public final class LoadResult {
    private final List<Sample> samples;
    private final List<ValidationError> errors;

    public LoadResult(List<Sample> samples, List<ValidationError> errors) {
        this.samples = samples;
        this.errors = errors;
    }

    public List<Sample> getSamples() { return samples; }
    public List<ValidationError> getErrors() { return errors; }
}