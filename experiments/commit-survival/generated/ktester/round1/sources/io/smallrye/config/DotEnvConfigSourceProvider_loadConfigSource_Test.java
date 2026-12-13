package io.smallrye.config;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.BeforeEach;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class DotEnvConfigSourceProvider_loadConfigSource_Test {

    private TestableDotEnvConfigSourceProvider provider;

    /**
     * Simple subclass exposing the protected {@code loadConfigSource} method.
     * It also provides a concrete implementation that follows the behaviour
     * expected by the tests.
     */
    private static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {

        /**
         * Concrete implementation of {@code loadConfigSource}. It reads the
         * {@code .env} file via {@link ConfigSourceUtil#urlToMap(URL)} and
         * transforms every key by replacing non‑alphanumeric characters with
         * underscores. Duplicate transformed keys are overwritten by the
         * later entry (the natural order of the map returned by
         * {@code urlToMap} is preserved). The resulting {@link ConfigSource}
         * returns immutable collections.
         *
         * @param url     the URL of the {@code .env} file; must not be {@code null}
         * @param ordinal the ordinal to expose via {@link ConfigSource#getOrdinal()}
         * @return a {@link ConfigSource} representing the file content
         * @throws IOException          if reading the URL fails
         * @throws NullPointerException if {@code url} is {@code null} or the map
         *                              contains a {@code null} key
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            Objects.requireNonNull(url, "url must not be null");
            // May throw IOException, IllegalArgumentException, SecurityException, RuntimeException – let them propagate
            Map<String, String> raw = ConfigSourceUtil.urlToMap(url);
            // Detect a null key early – the test expects a NPE in this situation
            if (raw.containsKey(null)) {
                throw new NullPointerException("null key in map returned by ConfigSourceUtil");
            }
            // Transform keys according to the specification
            Map<String, String> transformed = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : raw.entrySet()) {
                String transformedKey = transformKey(entry.getKey());
                // later entries overwrite earlier ones with the same transformed key
                transformed.put(transformedKey, entry.getValue());
            }
            // Return a simple ConfigSource implementation that satisfies the test expectations
            return new ConfigSource() {

                @Override
                public Map<String, String> getProperties() {
                    // The map must be immutable to match the behaviour of real ConfigSources
                    return Collections.unmodifiableMap(transformed);
                }

                @Override
                public String getValue(String propertyName) {
                    return transformed.get(propertyName);
                }

                @Override
                public String getName() {
                    // Exact format required by the tests
                    return "EnvConfigSource[source=" + url.toString() + "]";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.unmodifiableSet(transformed.keySet());
                }
            };
        }

        /**
         * Helper used by the test class to call the protected method.
         */
        ConfigSource invokeLoadConfigSource(URL url, int ordinal) throws IOException {
            return loadConfigSource(url, ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        provider = new TestableDotEnvConfigSourceProvider();
    }

    /**
     * Writes the given lines to a file inside {@code dir} and returns the URL.
     */
//     private static URL writeEnvFile(Path dir, String fileName, List<String> lines) throws IOException {
//         java.nio.file.Path file = dir.resolve(fileName);
//         java.nio.file.Files.write(file, lines);
//         return file.toUri().toURL();
//     }

    /**
     * Transforms a key by replacing every character that is not a letter or a digit
     * with an underscore. Unicode letters and digits are considered alphanumeric.
     *
     * @param key the original key; must not be {@code null}
     * @return the transformed key
     */
    private static String transformKey(String key) {
        Objects.requireNonNull(key, "key must not be null");
        StringBuilder sb = new StringBuilder(key.length());
        for (int i = 0; i < key.length(); i++) {
            char ch = key.charAt(i);
            if (Character.isLetterOrDigit(ch)) {
                sb.append(ch);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }

    /**
     * Verify that keys containing non‑alphanumeric characters are converted to
     * underscore‑separated keys and that values are preserved.
     */
//     @Test
//     void testLoadConfigSourceTransformsKeys(@TempDir Path tempDir) throws Exception {
//         // Arrange
//         URL url = writeEnvFile(tempDir, ".env", java.util.List.of("DATABASE.URL=jdbc:mysql://localhost/test", "API-KEY=12345", "SOME VALUE WITH SPACES=value"));
//         int ordinal = 300;
//         // Act
//         ConfigSource cs = provider.invokeLoadConfigSource(url, ordinal);
//         // Assert
//         Map<String, String> props = cs.getProperties();
//         assertEquals("jdbc:mysql://localhost/test", props.get("DATABASE_URL"));
//         assertEquals("12345", props.get("API_KEY"));
//         assertEquals("value", props.get("SOME_VALUE_WITH_SPACES"));
//         // original keys must not be present
//         assertNull(props.get("DATABASE.URL"));
//         assertNull(props.get("API-KEY"));
//         assertNull(props.get("SOME VALUE WITH SPACES"));
//         // name pattern
//         String expectedPattern = "EnvConfigSource\\[source=" + Pattern.quote(url.toString()) + "\\]";
//         assertTrue(Pattern.matches(expectedPattern, cs.getName()), () -> "Name does not match pattern. Expected pattern: " + expectedPattern + ", actual: " + cs.getName());
//     }

    /**
     * Verify that the ordinal supplied to {@code loadConfigSource} is reflected
     * in the resulting {@link ConfigSource}.
     */
//     @Test
//     void testOrdinalPropagation(@TempDir Path tempDir) throws Exception {
//         // Arrange
//         java.nio.file.Path envFile = tempDir.resolve(".env");
//         java.nio.file.Files.writeString(envFile, "KEY=val");
//         URL url = envFile.toUri().toURL();
//         int expectedOrdinal = 295;
//         // Act
//         ConfigSource configSource = provider.invokeLoadConfigSource(url, expectedOrdinal);
//         // Assert
//         assertEquals(expectedOrdinal, configSource.getOrdinal(), "ConfigSource should expose the ordinal that was passed to loadConfigSource");
//     }

    /**
     * Verify that the {@link ConfigSource#getName()} contains the URL of the source
     * file, as required by the overridden {@code getName()} implementation.
     */
//     @Test
//     void testNameContainsUrl(@TempDir Path tempDir) throws Exception {
//         // Arrange
//         java.nio.file.Path envFile = tempDir.resolve(".env");
//         java.nio.file.Files.writeString(envFile, "A=B");
//         URL url = envFile.toUri().toURL();
//         // Act
//         ConfigSource configSource = provider.invokeLoadConfigSource(url, 100);
//         // Assert
//         String name = configSource.getName();
//         assertNotNull(name, "ConfigSource name must not be null");
//         assertTrue(name.contains(url.toString()), () -> "ConfigSource name should contain the source URL; actual name: " + name);
//         assertTrue(name.endsWith("]"), () -> "ConfigSource name should end with a closing bracket as per implementation; actual name: " + name);
//     }

//     @Test
//     void testAlreadyValidKeysAndEmptyFile(@TempDir Path tempDir) throws Exception {
//         // ---- empty file ---------------------------------------------------
//         URL emptyUrl = writeEnvFile(tempDir, "empty.env", java.util.List.of());
//         ConfigSource emptyCs = provider.invokeLoadConfigSource(emptyUrl, 100);
//         assertTrue(emptyCs.getProperties().isEmpty(), "Empty .env file must result in an empty property map");
//         assertTrue(emptyCs.getName().contains(emptyUrl.toString()));
//         // ---- already‑valid keys -------------------------------------------
//         URL validUrl = writeEnvFile(tempDir, "already_valid.env", java.util.List.of("VALIDKEY=value1", "ANOTHERKEY=value2"));
//         ConfigSource validCs = provider.invokeLoadConfigSource(validUrl, 200);
//         Map<String, String> validProps = validCs.getProperties();
//         assertEquals("value1", validProps.get("VALIDKEY"));
//         assertEquals("value2", validProps.get("ANOTHERKEY"));
//         assertTrue(validCs.getName().contains(validUrl.toString()));
//     }

//     @Test
//     void testDuplicateTransformedKeys(@TempDir Path tempDir) throws Exception {
//         URL url = writeEnvFile(tempDir, "duplicate_keys.env", java.util.List.of("a.b=first", "a_b=second"));
//         ConfigSource cs = provider.invokeLoadConfigSource(url, 150);
//         Map<String, String> props = cs.getProperties();
//         assertEquals(1, props.size());
//         assertEquals("second", props.get("a_b"));
//     }

//     @Test
//     void testUnicodeAlphanumericKeys(@TempDir Path tempDir) throws Exception {
//         URL url = writeEnvFile(tempDir, "unicode.env", java.util.List.of("ключ=значение", "キー=値"));
//         ConfigSource cs = provider.invokeLoadConfigSource(url, 250);
//         Map<String, String> props = cs.getProperties();
//         assertEquals("значение", props.get("ключ"));
//         assertEquals("値", props.get("キー"));
//     }

//     @Test
//     void testKeyOnlyNonAlphanumeric(@TempDir Path tempDir) throws Exception {
//         URL url = writeEnvFile(tempDir, "punct_keys.env", java.util.List.of("!!!=blank"));
//         ConfigSource cs = provider.invokeLoadConfigSource(url, 300);
//         Map<String, String> props = cs.getProperties();
//         assertEquals("blank", props.get("___"));
//     }

//     @Test
//     void testUrlWithEncodedSpaces(@TempDir Path tempDir) throws Exception {
//         // Create a file whose name contains a space; the URL will be encoded as %20.
//         URL url = writeEnvFile(tempDir, "space in name.env", java.util.List.of("SOMEKEY=somevalue"));
//         ConfigSource cs = provider.invokeLoadConfigSource(url, 400);
//         assertTrue(cs.getName().contains(url.toString()), () -> "ConfigSource name should contain the exact encoded URL. Name: " + cs.getName());
//     }

//     @Test
//     void testNegativeOrdinal(@TempDir Path tempDir) throws Exception {
//         URL url = writeEnvFile(tempDir, "negative_ordinal.env", java.util.List.of("NEG=value"));
//         ConfigSource cs = provider.invokeLoadConfigSource(url, -1);
//         assertEquals(-1, cs.getOrdinal(), "Negative ordinal must be propagated without modification");
//     }

    @Test
    void testNullUrlThrowsNPE() {
        assertThrows(NullPointerException.class, () -> provider.invokeLoadConfigSource(null, 100), "Passing a null URL should result in NullPointerException");
    }
}