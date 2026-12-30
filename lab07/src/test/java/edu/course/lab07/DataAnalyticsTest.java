package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private List<Sample> samples() {
        return List.of(
                new Sample("S-2", "cat", "camera-1", 128, SampleStatus.READY),
                new Sample("S-1", "dog", "camera-2", 64, SampleStatus.NEW),
                new Sample("S-3", "bird", "camera-1", 128, SampleStatus.READY),
                new Sample("S-4", "fish", "camera-3", 32, SampleStatus.NEW)
        );
    }

    @Test
    void emptyListFilterReturnsEmpty() {
        assertTrue(DataAnalytics.filterByStatus(List.of(), SampleStatus.READY).isEmpty());
    }

    @Test
    void singleElementFilter() {
        List<Sample> one = List.of(new Sample("S-1", "dog", "camera-1", 64, SampleStatus.NEW));
        assertEquals(1, DataAnalytics.filterByStatus(one, SampleStatus.NEW).size());
        assertTrue(DataAnalytics.filterByStatus(one, SampleStatus.READY).isEmpty());
    }

    @Test
    void filterByStatus() {
        List<Sample> ready = DataAnalytics.filterByStatus(samples(), SampleStatus.READY);
        assertEquals(2, ready.size());
    }

    @Test
    void sortedNormalizedSources() {
        assertEquals(
                List.of("camera-1", "camera-2", "camera-3"),
                DataAnalytics.sortedNormalizedSources(samples()));
    }

    @Test
    void countBySource() {
        Map<String, Long> counts = DataAnalytics.countBySource(samples());
        assertEquals(2L, counts.get("camera-1"));
        assertEquals(1L, counts.get("camera-2"));
        assertEquals(1L, counts.get("camera-3"));
    }

    @Test
    void maxByFeatureCountPresent() {
        Optional<Sample> max = DataAnalytics.maxByFeatureCount(samples());
        assertTrue(max.isPresent());
        assertEquals(128, max.get().getFeatureCount());
    }

    @Test
    void maxByFeatureCountEmpty() {
        Optional<Sample> max = DataAnalytics.maxByFeatureCount(List.of());
        assertTrue(max.isEmpty());
    }

    @Test
    void sortedByFeatureCountAndIdWithTies() {
        List<Sample> sorted = DataAnalytics.sortedByFeatureCountAndId(samples());
        assertEquals("S-4", sorted.get(0).getId());
        assertEquals("S-1", sorted.get(1).getId());
        assertEquals("S-2", sorted.get(2).getId());
        assertEquals("S-3", sorted.get(3).getId());
    }

    @Test
    void originalListIsNotModified() {
        List<Sample> original = samples();
        List<Sample> copyBefore = List.copyOf(original);
        DataAnalytics.sortedByFeatureCountAndId(original);
        assertEquals(copyBefore, original);
    }
}