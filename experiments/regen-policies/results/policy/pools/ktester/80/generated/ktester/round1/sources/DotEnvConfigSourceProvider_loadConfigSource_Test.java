package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.net.MalformedURLException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DotEnvConfigSourceProvider_loadConfigSource_Test {

    private TestableDotEnvConfigSourceProvider provider;

    /**
     * Test‑specific subclass that makes the protected {@code loadConfigSource}
     * method publicly accessible.
     */
    private static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {

        /**
         * Delegates to the protected implementation in {@link DotEnvConfigSourceProvider}.
         *
         * @param url     the location of the .env file
         * @param ordinal the desired ordinal for the created {@link ConfigSource}
         * @return a {@link ConfigSource} representing the .env file
         * @throws IOException if the file cannot be read
         */
        ConfigSource invokeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        provider = new TestableDotEnvConfigSourceProvider();
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(// normal valid file
        Arguments.of(".env.valid", 250, "APP_NAME", "myapp", "Loads a valid .env file and checks property, ordinal and name"), // empty file (ordinal = 0)
        Arguments.of(".env.empty", 0, "ANY_KEY", null, "Loads an empty .env file; map should be empty"), // large ordinal (Integer.MAX_VALUE)
        Arguments.of(".env.largeOrdinal", Integer.MAX_VALUE, "APP_NAME", "myapp", "Loads a file with Integer.MAX_VALUE ordinal"), // negative ordinal
        Arguments.of(".env.negativeOrdinal", -5, "APP_NAME", "myapp", "Loads a file with negative ordinal"));
    }

    private static Stream<Arguments> errorCases() throws MalformedURLException {
        return Stream.of(// malformed content – good line should be read, bad line ignored
        Arguments.of("Malformed content – good line should be read, bad line ignored", createUrl("file:/tmp/.env.malformed"), 200, IOException.class), // null URL
        Arguments.of("Null URL should cause NPE", null, 10, NullPointerException.class), // HTTP scheme – not a file URL
        Arguments.of("HTTP scheme URL should cause IOException", new URL("http://example.com/.env"), 300, IOException.class));
    }

    /* --------------------------------------------------------------
     *  Utility method for creating file URLs used in the errorCases stream
     * -------------------------------------------------------------- */
    private static URL createUrl(String spec) {
        try {
            return new URL(spec);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Verifies that a valid {@code .env} file is turned into a {@link ConfigSource}
     * that:
     * <ul>
     *   <li>exposes the properties (both original and converted names),</li>
     *   <li>uses the supplied ordinal, and</li>
     *   <li>contains the source URL in its name.</li>
     * </ul>
     */
    @Test
    void loadConfigSource_readsPropertiesAndRespectsOrdinalAndName(@TempDir Path tempDir) throws Exception {
        // ----- given ---------------------------------------------------------
        Path envFile = tempDir.resolve(".env");
        Properties props = new Properties();
        props.setProperty("MY_PROP", "1234");
        try (OutputStream out = Files.newOutputStream(envFile)) {
            props.store(out, null);
        }
        URL envUrl = envFile.toUri().toURL();
        int expectedOrdinal = 295;
        // ----- when ----------------------------------------------------------
        ConfigSource configSource = provider.invokeLoadConfigSource(envUrl, expectedOrdinal);
        // ----- then ----------------------------------------------------------
        // Property lookup – original name (case‑preserving)
        assertEquals("1234", configSource.getValue("MY_PROP"));
        // Property lookup – converted to lower‑case / dot notation
        assertEquals("1234", configSource.getValue("my.prop"));
        // Ordinal must match the supplied value
        assertEquals(expectedOrdinal, configSource.getOrdinal());
        // Name must contain the URL as defined in the overridden getName()
        assertTrue(configSource.getName().contains("[source=" + envUrl + "]"), "ConfigSource name should contain the source URL");
    }

    /**
     * Ensures that an {@link IOException} is thrown when the supplied URL does not
     * point to an existing file.
     */
    @Test
    void loadConfigSource_throwsIOExceptionWhenFileMissing(@TempDir Path tempDir) throws Exception {
        // ----- given ---------------------------------------------------------
        Path nonExisting = tempDir.resolve("does-not-exist.env");
        URL missingUrl = nonExisting.toUri().toURL();
        int ordinal = 100;
        // ----- when / then ---------------------------------------------------
        assertThrows(IOException.class, () -> provider.invokeLoadConfigSource(missingUrl, ordinal), "Expected IOException when loading a non‑existent .env file");
    }

    /**
     * Covers the various successful loading scenarios:
     * <ul>
     *   <li>normal file with content,</li>
     *   <li>empty file,</li>
     *   <li>large ordinal,</li>
     *   <li>negative ordinal.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("successCases")
    void loadConfigSource_success(Path tempDir, String fileName, int ordinal, String keyToCheck, String expectedValue, String description) throws Exception {
        // ----- given ---------------------------------------------------------
        Path envFile = tempDir.resolve(fileName);
        // Write content only when we have something to write (skip for empty case)
        if (expectedValue != null) {
            Files.writeString(envFile, keyToCheck + "=" + expectedValue);
        } else {
            // empty file
            Files.createFile(envFile);
        }
        URL envUrl = envFile.toUri().toURL();
        // ----- when ----------------------------------------------------------
        ConfigSource cs = provider.invokeLoadConfigSource(envUrl, ordinal);
        // ----- then ----------------------------------------------------------
        assertEquals(ordinal, cs.getOrdinal(), "Ordinal should be forwarded unchanged");
        assertTrue(cs.getName().contains("[source=" + envUrl + "]"), "Name must contain the source URL");
        // If we expect a value, verify it; otherwise ensure the map is empty
        if (expectedValue != null) {
            assertEquals(expectedValue, cs.getValue(keyToCheck), "Property value should match the file content");
            // also test the lower‑case / dot notation conversion
            assertEquals(expectedValue, cs.getValue(keyToCheck.toLowerCase().replace('_', '.')), "Converted property name should also resolve");
        } else {
            assertNull(cs.getValue("ANY_KEY"), "Empty .env file should yield null for any key");
        }
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("errorCases")
    void loadConfigSource_errors(Path tempDir, String description, URL url, int ordinal, Class<? extends Exception> expectedException) {
        // ----- when / then ---------------------------------------------------
        Exception ex = assertThrows(expectedException, () -> provider.invokeLoadConfigSource(url, ordinal), description);
        // For IOException we can optionally assert a message fragment
        if (ex instanceof IOException) {
            assertTrue(ex.getMessage().toLowerCase().contains("file") || ex.getMessage().toLowerCase().contains("url"), "IOException message should hint at file/URL problem");
        }
    }

    /**
     * Specific test for malformed content where the file exists but contains
     * a malformed line. The parser should ignore the malformed line and load
     * the well‑formed one.
     */
    @Test
    void loadConfigSource_malformedContent(@TempDir Path tempDir) throws Exception {
        // ----- given ---------------------------------------------------------
        Path file = tempDir.resolve(".env.malformed");
        String content = "GOOD_KEY=goodvalue\nMALFORMED_LINE\n";
        Files.writeString(file, content);
        URL url = file.toUri().toURL();
        // ----- when ----------------------------------------------------------
        ConfigSource cs = provider.invokeLoadConfigSource(url, 200);
        // ----- then ----------------------------------------------------------
        assertEquals("goodvalue", cs.getValue("GOOD_KEY"));
        // The malformed line is treated as a key with an empty value.
        assertEquals("", cs.getValue("MALFORMED_LINE"), "Malformed line without '=' should be treated as empty value");
    }

    /**
     * Specific test for comments, blank lines and surrounding whitespace.
     */
    @Test
    void loadConfigSource_commentsAndWhitespace(@TempDir Path tempDir) throws Exception {
        // ----- given ---------------------------------------------------------
        Path file = tempDir.resolve(".env.comments");
        String content = """
            # This is a comment line
            
            KEY = value
            #IGNORED=shouldNotBeRead
            """;
        Files.writeString(file, content);
        URL url = file.toUri().toURL();
        // ----- when ----------------------------------------------------------
        ConfigSource cs = provider.invokeLoadConfigSource(url, 400);
        // ----- then ----------------------------------------------------------
        assertEquals("value", cs.getValue("KEY"));
        assertNull(cs.getValue("IGNORED"), "Commented line should be ignored");
    }

    /**
     * Specific test for a URL that points to a directory.
     */
    @Test
    void loadConfigSource_directoryUrl(@TempDir Path tempDir) throws Exception {
        // ----- given ---------------------------------------------------------
        Path dir = tempDir.resolve("envDir");
        Files.createDirectory(dir);
        URL dirUrl = dir.toUri().toURL();
        // ----- when / then ---------------------------------------------------
        assertThrows(java.io.UncheckedIOException.class, () -> provider.invokeLoadConfigSource(dirUrl, 100), "Loading a directory should result in UncheckedIOException");
    }
}
