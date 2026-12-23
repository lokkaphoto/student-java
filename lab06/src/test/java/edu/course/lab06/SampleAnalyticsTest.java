package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private List<Sample> samples() {
        return List.of(
            new Sample("S-2", "cat", "camera-1", 128, SampleStatus.READY),
            new Sample("S-1", "dog", "camera-2", 64, SampleStatus.NEW),
            new Sample("S-3", "bird", "camera-1", 128, SampleStatus.READY),
            new Sample("S-4", "fish", "camera-3", 32, SampleStatus.NEW)
        );
    }

    @Test
    void countsByStatus() {
        Map<SampleStatus, Integer> counts = SampleAnalytics.countByStatus(samples());
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(2, counts.get(SampleStatus.NEW));
        assertNull(counts.get(SampleStatus.VALIDATED));
    }

    @Test
    void uniqueSources() {
        Set<String> sources = SampleAnalytics.uniqueSources(samples());
        assertEquals(Set.of("camera-1", "camera-2", "camera-3"), sources);
    }

    @Test
    void sortedByFeatureCountAndId() {
        List<Sample> sorted = SampleAnalytics.sortedByFeatureCountAndId(samples());
        assertEquals("S-4", sorted.get(0).getId());
        assertEquals("S-1", sorted.get(1).getId());
        assertEquals("S-2", sorted.get(2).getId());
        assertEquals("S-3", sorted.get(3).getId());
    }

    @Test
    void originalListIsNotModified() {
        List<Sample> original = samples();
        List<Sample> copyBefore = List.copyOf(original);
        SampleAnalytics.sortedByFeatureCountAndId(original);
        assertEquals(copyBefore, original);
    }
}