package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    private SampleAnalytics() {
    }

    public static Map<SampleStatus, Integer> countByStatus(List<Sample> samples) {
        Map<SampleStatus, Integer> result = new HashMap<>();
        for (Sample sample : samples) {
            SampleStatus status = sample.getStatus();
            if (result.containsKey(status)) {
                result.put(status, result.get(status) + 1);
            } else {
                result.put(status, 1);
            }
        }
        return result;
    }

    public static Set<String> uniqueSources(List<Sample> samples) {
        Set<String> sources = new HashSet<>();
        for (Sample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public static List<Sample> sortedByFeatureCountAndId(List<Sample> samples) {
        List<Sample> copy = new ArrayList<>(samples);
        copy.sort(Comparator
                .comparingInt(Sample::getFeatureCount)
                .thenComparing(Sample::getId));
        return copy;
    }
}