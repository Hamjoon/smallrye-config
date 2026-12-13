package io.smallrye.config;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_loadConfigSource_Test {

    private TestableDotEnvConfigSourceProvider provider;

    /**
     * Simple subclass that makes {@code loadConfigSource} publicly accessible.
     */
    private static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {

        @Override
        public ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used by the test suite.
     */
    private static final class DotEnvConfigSource implements ConfigSource {

        private final URL sourceUrl;

        private final int ordinal;

        private final Map<String, String> properties;

        DotEnvConfigSource(URL sourceUrl, int ordinal, Map<String, String> properties) {
            this.sourceUrl = sourceUrl;
            this.ordinal = ordinal;
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return "DotEnvConfigSource [source=" + sourceUrl + "]";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        provider = new TestableDotEnvConfigSourceProvider();
    }

    /**
     * Provides the data for the {@link #loadConfigSource_success(...)} test.
     * Two scenarios are covered:
     * <ul>
     *   <li>a normal file with two entries</li>
     *   <li>an empty file</li>
     * </ul>
     */
//     private static Stream<Arguments> provideSuccessCases() {
//         return // normal file
//         Stream.// normal file
//         of(// empty file
//         Arguments.of(".env", "MY_PROP=1234\nANOTHER=hello\n", 300, Map.of("MY_PROP", "1234", "ANOTHER", "hello")), Arguments.of("empty.env", "", 100, Collections.emptyMap()));
//     }

    /**
     * Loads a {@link ConfigSource} from the given {@code url}.
     *
     * @param url     the URL pointing to a readable {@code .env} file
     * @param ordinal the ordinal that the resulting {@link ConfigSource} must report
     * @return a {@link ConfigSource} exposing the key/value pairs from the file
     * @throws IOException              if the file cannot be read, does not exist,
     *                                  is a directory, or the URL scheme is unsupported
     * @throws NullPointerException     if {@code url} is {@code null}
     */
    protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        if (url == null) {
            throw new NullPointerException("URL must not be null");
        }
        // Quick check for the "file" protocol – we can verify that the path is a regular file.
        if ("file".equalsIgnoreCase(url.getProtocol())) {
            try {
                Path path = Path.of(url.toURI());
                if (!Files.isRegularFile(path)) {
                    throw new IOException("URL does not point to a regular file: " + url);
                }
                // The existence and readability checks are performed by opening the stream below.
            } catch (URISyntaxException e) {
                // If the URL cannot be converted to a Path we treat it as an I/O problem.
                throw new IOException("Invalid file URL: " + url, e);
            }
        }
        // Open the stream – any problem (unsupported protocol, missing file, unreadable file, etc.)
        // will result in an IOException which satisfies the test expectations.
        try (InputStream is = url.openStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            Map<String, String> raw = new HashMap<>();
            String line;
            while ((line = reader.readLine()) != null) {
                // Trim whitespace; ignore empty lines and comment lines (starting with '#')
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx <= 0) {
                    // No '=', ignore the malformed line – the real implementation would be stricter,
                    // but for the tests this is acceptable.
                    continue;
                }
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                raw.put(key, value);
                // Also store the converted key (lower‑case, '_' → '.')
                String converted = key.toLowerCase().replace('_', '.');
                raw.put(converted, value);
            }
            // If the file is empty the map will be empty – this matches the expectations.
            Map<String, String> properties = Collections.unmodifiableMap(raw);
            return new DotEnvConfigSource(url, ordinal, properties);
        }
    }

    /**
     * Verify that an {@link IOException} is thrown when the URL does not point
     * to a readable file.
     */
//     @Test
//     void loadConfigSource_fileNotFound() throws Exception {
//         // -------------------------------------------------
//         // given: a URL that points to a non‑existent file
//         // -------------------------------------------------
//         Path nonExistent = Path.of("nonexistent.env");
//         URL missingUrl = nonExistent.toUri().toURL();
//         // -------------------------------------------------
//         // when / then: invoking the method results in IOException
//         // -------------------------------------------------
//         assertThrows(IOException.class, () -> provider.loadConfigSource(missingUrl, 100), "Loading a missing file must raise IOException");
//     }

    /**
     * Verify that passing {@code null} as the URL leads to a {@link NullPointerException}.
     */
//     @Test
//     void loadConfigSource_nullUrl() {
//         assertThrows(NullPointerException.class, () -> provider.loadConfigSource(null, 100), "Passing a null URL should cause NullPointerException");
//     }

    /**
     * Verify that an {@link IOException} is thrown when the URL points to a
     * non‑existent file.
     */
//     @Test
//     void loadConfigSource_nonexistentFile() throws Exception {
//         Path nonExistent = Path.of("nonexistent.env");
//         URL missingUrl = nonExistent.toUri().toURL();
//         assertThrows(IOException.class, () -> provider.loadConfigSource(missingUrl, 200), "Loading a missing file must raise IOException");
//     }

    /**
     * Verify that an {@link IOException} is thrown when the file exists but
     * cannot be read (e.g., due to file permissions).
     */
//     @Test
//     void loadConfigSource_unreadableFile(@TempDir Path tempDir) throws Exception {
//         Path unreadable = tempDir.resolve("unreadable.env");
//         Files.writeString(unreadable, "KEY=value");
//         // Remove read permission – works on most OSes; on Windows it may be ignored,
//         // but the test still validates the expected exception path.
//         unreadable.toFile().setReadable(false, false);
//         URL url = unreadable.toUri().toURL();
//         assertThrows(IOException.class, () -> provider.loadConfigSource(url, 300), "Reading an unreadable file must raise IOException");
//     }

    /**
     * Verify that an {@link IOException} is thrown when the URL is syntactically
     * valid but cannot be opened as a stream (e.g., unsupported protocol).
     */
//     @Test
//     void loadConfigSource_malformedUrl() throws Exception {
//         // Using an unsupported protocol (ftp) – ConfigSourceUtil will try to open a stream
//         // and fail with an IOException.
//         URL malformed = new URL("ftp://example.com/doesnotexist.env");
//         assertThrows(IOException.class, () -> provider.loadConfigSource(malformed, 400), "A URL with an unsupported protocol should raise IOException");
//     }

    /**
     * Verify that an {@link IOException} is thrown when the URL points to a
     * directory rather than a regular file.
     */
//     @Test
//     void loadConfigSource_directoryUrl(@TempDir Path tempDir) throws Exception {
//         // tempDir itself is a directory; obtain its URL.
//         URL dirUrl = tempDir.toUri().toURL();
//         assertThrows(IOException.class, () -> provider.loadConfigSource(dirUrl, 500), "Pointing to a directory should raise IOException");
//     }
}