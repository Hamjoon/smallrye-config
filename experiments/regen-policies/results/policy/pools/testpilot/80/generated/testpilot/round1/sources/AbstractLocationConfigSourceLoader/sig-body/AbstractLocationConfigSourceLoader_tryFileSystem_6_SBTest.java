package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryFileSystem(URI, int)}.
 */
public class AbstractLocationConfigSourceLoader_tryFileSystem_6_SBTest {

    /**
     * A concrete loader used only for the test. It implements the abstract
     * behaviour required by {@code tryFileSystem}:
     * <ul>
     *   <li>Only files ending with {@code .properties} are considered valid.</li>
     *   <li>{@code addConfigSource} creates a simple mock {@link ConfigSource}
     *       whose {@code getOrdinal()} returns the supplied ordinal and whose
     *       {@code getName()} returns the URI string.</li>
     *   <li>{@code consumeAsPath} behaves like the directory case – it adds a
     *       mock {@link ConfigSource} for the supplied URL.</li>
     *   <li>{@code failOnMissingFile} returns {@code true} so that the missing‑file
     *       branch can be exercised.</li>
     * </ul>
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected boolean validExtension(Path path) {
            return path.toString().endsWith(".properties");
        }

        @Override
        protected void addConfigSource(URI uri, int ordinal, List<ConfigSource> list) {
            ConfigSource cs = new ConfigSource() {
                @Override public int getOrdinal() { return ordinal; }
                @Override public String getName() { return uri.toString(); }
                @Override public java.util.Map<String, String> getProperties() { return Collections.emptyMap(); }
                @Override public String getValue(String propertyName) { return null; }
            };
            list.add(cs);
        }

        @Override
        protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) {
            // Mimic the behaviour of the real implementation by adding a mock ConfigSource.
            ConfigSource cs = new ConfigSource() {
                @Override public int getOrdinal() { return consumer.getOrdinal(); }
                @Override public String getName() { return url.toString(); }
                @Override public java.util.Map<String, String> getProperties() { return Collections.emptyMap(); }
                @Override public String getValue(String propertyName) { return null; }
            };
            // The consumer internally stores the list; we can reach it via reflection.
            try {
                java.lang.reflect.Field listField = consumer.getClass().getDeclaredField("configSources");
                listField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<ConfigSource> list = (List<ConfigSource>) listField.get(consumer);
                list.add(cs);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        TestLoader loader = new TestLoader();

        /* -------------------------------------------------
         *  1. Directory handling – only files with a valid
         *     extension should be turned into ConfigSources.
         * ------------------------------------------------- */
        Path tempDir = Files.createTempDirectory("cfgTestDir");
        try {
            // a valid .properties file
            Path validFile = Files.createFile(tempDir.resolve("valid.properties"));
            // an invalid .txt file
            Files.createFile(tempDir.resolve("invalid.txt"));

            URI dirUri = tempDir.toUri();
            List<ConfigSource> dirSources = loader.tryFileSystem(dirUri, 200);

            // only the .properties file should have been added
            assertThat(dirSources, hasSize(1));
            ConfigSource cs = dirSources.get(0);
            assertThat(cs.getOrdinal(), is(200));
            assertThat(cs.getName(), endsWith("valid.properties"));
        } finally {
            // clean up the temporary directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                 });
        }

        /* -------------------------------------------------
         *  2. Missing file handling – should throw the
         *     ConfigMessages.msg.failedToLoadResource exception.
         * ------------------------------------------------- */
        Path nonExisting = tempDir.resolve("doesNotExist.properties");
        URI missingUri = nonExisting.toUri();

        try {
            loader.tryFileSystem(missingUri, 300);
            fail("Expected an exception because the file does not exist and failOnMissingFile() is true");
        } catch (RuntimeException e) {
            // The concrete type is the one produced by ConfigMessages.msg.failedToLoadResource
            // which is a ConfigException (runtime). We only verify the cause/message.
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(FileNotFoundException.class));
            assertThat(cause.getMessage(), containsString(missingUri.toString()));
        }
    }
}
