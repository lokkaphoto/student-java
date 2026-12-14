package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    private static final String HEADER = "id;label;source;featureCount;status";

    private Path writeFile(String... lines) throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void loadsValidFile() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;cat;camera-1;128;READY"
        );
        LoadResult result = loader.load(file);

        assertEquals(1, result.getSamples().size());
        assertTrue(result.getErrors().isEmpty());

        Sample sample = result.getSamples().get(0);
        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void supportsCyrillicAndUnicode() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-102;кошка;камера-1;64;NEW"
        );
        LoadResult result = loader.load(file);

        assertEquals(1, result.getSamples().size());
        assertEquals("кошка", result.getSamples().get(0).getLabel());
    }

    @Test
    void emptyFieldIsError() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;;camera-1;128;READY"
        );
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("label", result.getErrors().get(0).getField());
    }

    @Test
    void wrongNumberIsError() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;cat;camera-1;abc;READY"
        );
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("featureCount", result.getErrors().get(0).getField());
    }

    @Test
    void unknownStatusIsError() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;cat;camera-1;128;UNKNOWN"
        );
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void wrongColumnCountIsError() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;cat;camera-1"
        );
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void validAndInvalidLinesTogether() throws IOException {
        Path file = writeFile(
            HEADER,
            "S-101;cat;camera-1;128;READY",
            "S-102;;camera-1;64;NEW",
            "S-103;dog;camera-2;256;VALIDATED"
        );
        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void missingFileThrowsDataLoadingException() {
        Path missing = tempDir.resolve("no-such-file.txt");
        DataLoadingException ex = assertThrows(
            DataLoadingException.class,
            () -> loader.load(missing)
        );
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IOException);
    }

    @Test
    void badHeaderThrowsDataLoadingException() throws IOException {
        Path file = writeFile("wrong;header", "S-101;cat;camera-1;128;READY");
        assertThrows(DataLoadingException.class, () -> loader.load(file));
    }
}