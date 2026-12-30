package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    private DataAnalytics() {
    }

    public static List<Sample> filterByStatus(List<Sample> samples, SampleStatus status) {
        return samples.stream()
                .filter(s -> s.getStatus() == status)
                .toList();
    }

    public static List<String> sortedNormalizedSources(List<Sample> samples) {
        return samples.stream()
                .map(Sample::getSource)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }

    public static Map<String, Long> countBySource(List<Sample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        Sample::getSource,
                        Collectors.counting()));
    }

    public static Optional<Sample> maxByFeatureCount(List<Sample> samples) {
        return samples.stream()
                .max(Comparator.comparingInt(Sample::getFeatureCount));
    }

    public static List<Sample> sortedByFeatureCountAndId(List<Sample> samples) {
        return samples.stream()
                .sorted(Comparator
                        .comparingInt(Sample::getFeatureCount)
                        .thenComparing(Sample::getId))
                .toList();
    }
}