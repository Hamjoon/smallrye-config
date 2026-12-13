package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSourcePathConsumer;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryFileSystem_6_SBTest {

    // Simple ConfigSource implementation used by the test loader
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(URI uri, int ordinal) {
            this.name = uri.toString();
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    // Concrete loader that supplies the abstract behaviour needed for the test
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected ConfigSource loadConfigSource(URI uri, int ordinal) {
            return new DummyConfigSource(uri, ordinal);
        }

        @Override
        protected boolean validExtension(Path path) {
            // accept every file – the test does not care about extensions
            return true;
        }

        @Override
        protected URL toURL(URI uri) throws MalformedURLException {
            return uri.toURL();
        }

        @Override
        protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) {
            // The consumer simply adds a ConfigSource for the given URL
            consumer.accept(url);
        }

        @Override
        protected boolean failOnMissingFile() {
            // For the missing‑file scenario we want an exception to be thrown
            return true;
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        TestLoader loader = new TestLoader();

        // -------------------------------------------------
        // 1. Regular file – should produce a single ConfigSource
        // -------------------------------------------------
        Path tempFile = Files.createTempFile("sbtest", ".properties");
        Files.writeString(tempFile, "key=value");
        URI fileUri = tempFile.toUri();

        List<ConfigSource> fileSources = loader.tryFileSystem(fileUri, 100);
        assertEquals("Exactly one ConfigSource expected for a regular file", 1, fileSources.size());
        assertEquals("Ordinal must be propagated", 100, fileSources.get(0).getOrdinal());

        // -------------------------------------------------
        // 2. Directory – should produce a ConfigSource for each entry
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("sbtestDir");
        Path a = Files.createFile(tempDir.resolve("a.txt"));
        Path b = Files.createFile(tempDir.resolve("b.txt"));
        URI dirUri = tempDir.toUri();

        List<ConfigSource> dirSources = loader.tryFileSystem(dirUri, 200);
        assertEquals("Two ConfigSources expected for the two files in the directory", 2, dirSources.size());
        for (ConfigSource cs : dirSources) {
            assertEquals("Ordinal must be propagated for directory entries", 200, cs.getOrdinal());
        }

        // -------------------------------------------------
        // 3. Missing file with failOnMissingFile == true – should throw
        // -------------------------------------------------
        Path missing = tempDir.resolve("nonexistent.txt");
        URI missingUri = missing.toUri();

        try {
            loader.tryFileSystem(missingUri, 300);
            fail("Expected an exception when a missing file is processed and failOnMissingFile() returns true");
        } catch (RuntimeException e) {
            // Expected path – the exact type is ConfigException (a RuntimeException)
            assertTrue("Exception message should contain the missing URI",
                    e.getMessage().contains(missingUri.toString()));
        } finally {
            // Cleanup temporary resources
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(a);
            Files.deleteIfExists(b);
            Files.deleteIfExists(tempDir);
        }
    }
}
