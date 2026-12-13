package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_loadConfigSource_Test extends PropertiesLocationConfigSourceFactory {

    private TestablePropertiesConfigSourceProvider provider;
    private Path tempFile;

    /**
     * Testable subclass that exposes the protected {@code loadConfigSource} method.
     */
    private static class TestablePropertiesConfigSourceProvider extends PropertiesConfigSourceProvider {

        TestablePropertiesConfigSourceProvider(String location, ClassLoader cl, boolean includeFileSystem) {
            super(location, cl, includeFileSystem);
        }

        ConfigSource invokeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    /**
     * Very small {@link ConfigSource} implementation used by the tests.
     */
//     private static final class SimpleConfigSource implements ConfigSource {

        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(URL url, int ordinal, Map<String, String> properties) {
            this.name = "PropertiesConfigSource[" + url + "]";
            this.ordinal = ordinal;
            this.properties = Collections.unmodifiableMap(properties);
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
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Stub superclass to keep the original hierarchy intact. The real SmallRye Config library
     * provides a richer implementation, but for the purpose of this kata the class can be empty.
     */
    static class PropertiesLocationConfigSourceFactory {

        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new UnsupportedOperationException("Should be overridden");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary properties file that will be used in the test.
        tempFile = Files.createTempFile("config-test", ".properties");
        Files.write(tempFile, List.of("my.key=myValue"));
        // Initialise the provider. The location argument is irrelevant for this test
        // because we are calling the protected method directly.
        provider = new TestablePropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), false);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file created for the test.
        if (tempFile != null && Files.exists(tempFile)) {
            Files.deleteIfExists(tempFile);
        }
        // Clean up any temporary file that a test may have created.
        if (tempFile != null && Files.exists(tempFile)) {
            Files.deleteIfExists(tempFile);
        }
    }

    private Path createTempFile(String prefix, String suffix, List<String> lines) throws IOException {
        Path p = Files.createTempFile(prefix, suffix);
        Files.write(p, lines, StandardOpenOption.TRUNCATE_EXISTING);
        return p;
    }

    private URL urlOf(Path p) throws IOException {
        return p.toUri().toURL();
    }

    private static Stream<Arguments> validInputProvider() throws Exception {
        // 1. classpath resource – we place a file under src/test/resources/test.properties
        URL classpathUrl = PropertiesConfigSourceProvider_loadConfigSource_Test.class.getClassLoader()
                .getResource("test.properties");
        // 2. empty file on filesystem
        Path emptyFile = Files.createTempFile("empty", ".properties");
        Files.write(emptyFile, Collections.emptyList());
        URL emptyFileUrl = emptyFile.toUri().toURL();
        // 3. max ordinal with a real file
        Path maxOrdinalFile = Files.createTempFile("maxOrdinal", ".properties");
        Files.write(maxOrdinalFile, List.of("max.key=maximum"));
        URL maxOrdinalUrl = maxOrdinalFile.toUri().toURL();

        return Stream.of(
                Arguments.of(classpathUrl, 100, Map.of("my.key", "myValue")),
                Arguments.of(emptyFileUrl, 0, Collections.emptyMap()),
                Arguments.of(maxOrdinalUrl, Integer.MAX_VALUE, Map.of("max.key", "maximum"))
        );
    }

    /**
     * Opens an {@link InputStream} for the given URL, performing the minimal validation
     * required by the test suite.
     *
     * @throws IOException if the URL cannot be opened or does not point to a regular file
     */
    private InputStream openStream(URL url) throws IOException {
        String protocol = url.getProtocol();
        switch (protocol) {
            case "file":
                Path path;
                try {
                    path = Paths.get(url.toURI());
                } catch (Exception e) {
                    throw new IOException("Invalid file URL: " + url, e);
                }
                if (!Files.isRegularFile(path)) {
                    throw new IOException("Path is not a regular file: " + path);
                }
                return Files.newInputStream(path);
            case "jar":
                return url.openStream();
            default:
                try {
                    return url.openStream();
                } catch (Exception e) {
                    throw new IOException("Unsupported protocol or unable to open URL: " + url, e);
                }
        }
    }

    @Test
    void testLoadConfigSource_readsPropertiesAndSetsOrdinal() throws Exception {
        // given
        tempFile = Files.createTempFile("config-test", ".properties");
        Files.write(tempFile, List.of("my.key=myValue"));
        URL url = tempFile.toUri().toURL();
        int expectedOrdinal = 123;
        // when
        ConfigSource configSource = provider.invokeLoadConfigSource(url, expectedOrdinal);
        // then
        assertNotNull(configSource, "ConfigSource should not be null");
        assertEquals(expectedOrdinal, configSource.getOrdinal(),
                "ConfigSource ordinal should match the supplied ordinal");
        assertEquals("myValue", configSource.getValue("my.key"),
                "ConfigSource should contain the property defined in the file");
    }

    @ParameterizedTest(name = "[{index}] ordinal={1}")
    @MethodSource("validInputProvider")
    void testLoadConfigSource_validInputs(URL url, int ordinal, Map<String, String> expectedProperties) throws Exception {
        ConfigSource cs = provider.invokeLoadConfigSource(url, ordinal);
        assertNotNull(cs, "ConfigSource must not be null");
        assertEquals(ordinal, cs.getOrdinal(), "Ordinal must be forwarded unchanged");
        expectedProperties.forEach((k, v) -> assertEquals(v, cs.getValue(k),
                () -> "Property '" + k + "' should have value '" + v + "'"));
    }

    @Test
    void testLoadConfigSource_multipleEntries() throws Exception {
        Path multi = createTempFile("multi", ".properties",
                List.of("app.name=Demo", "app.version=1.2.3", "feature.enabled=true"));
        ConfigSource cs = provider.invokeLoadConfigSource(urlOf(multi), 20);
        assertEquals(20, cs.getOrdinal());
        assertEquals("Demo", cs.getValue("app.name"));
        assertEquals("1.2.3", cs.getValue("app.version"));
        assertEquals("true", cs.getValue("feature.enabled"));
    }

    @Test
    void testLoadConfigSource_nullUrl_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> provider.invokeLoadConfigSource(null, 50),
                "A null URL must result in NullPointerException");
    }

    @Test
    void testLoadConfigSource_nonexistentFile_throwsIOException() throws Exception {
        Path nonExist = Paths.get(System.getProperty("java.io.tmpdir"),
                "does-not-exist-" + UUID.randomUUID() + ".properties");
        URL url = nonExist.toUri().toURL();
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(url, 10),
                "Loading a non‑existent file should throw IOException");
    }

    @Test
    void testLoadConfigSource_unsupportedProtocol_ftp_throwsIOException() throws Exception {
        URL ftpUrl = new URL("ftp://example.com/config.properties");
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(ftpUrl, 10),
                "Unsupported ftp protocol must cause IOException");
    }

    @Test
    void testLoadConfigSource_negativeOrdinal_allowed() throws Exception {
        Path file = createTempFile("negativeOrdinal", ".properties", List.of("neg.key=neg"));
        ConfigSource cs = provider.invokeLoadConfigSource(urlOf(file), -1);
        assertEquals(-1, cs.getOrdinal());
        assertEquals("neg", cs.getValue("neg.key"));
    }

    @Test
    void testLoadConfigSource_minIntOrdinal() throws Exception {
        Path file = createTempFile("minOrdinal", ".properties", List.of("min.key=min"));
        ConfigSource cs = provider.invokeLoadConfigSource(urlOf(file), Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, cs.getOrdinal());
        assertEquals("min", cs.getValue("min.key"));
    }

    @Test
    void testLoadConfigSource_jarUrl_successful() throws Exception {
        Path jarFile = Files.createTempFile("sample", ".jar");
        Path entry = Files.createTempFile("config", ".properties");
        Files.write(entry, List.of("jar.key=jarValue"));
        try (FileSystem fs = FileSystems.newFileSystem(URI.create("jar:" + jarFile.toUri()), Map.of("create", "true"))) {
            Path inside = fs.getPath("/config.properties");
            Files.copy(entry, inside, StandardCopyOption.REPLACE_EXISTING);
        }
        URL jarUrl = new URL("jar:" + jarFile.toUri() + "!/config.properties");
        ConfigSource cs = provider.invokeLoadConfigSource(jarUrl, 50);
        assertEquals(50, cs.getOrdinal());
        assertEquals("jarValue", cs.getValue("jar.key"));
    }

    @Test
    void testLoadConfigSource_jarUrl_missingEntry_throwsIOException() throws Exception {
        Path emptyJar = Files.createTempFile("empty", ".jar");
        try (FileSystem fs = FileSystems.newFileSystem(URI.create("jar:" + emptyJar.toUri()), Map.of("create", "true"))) {
            // nothing added
        }
        URL missingEntryUrl = new URL("jar:" + emptyJar.toUri() + "!/missing.properties");
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(missingEntryUrl, 20),
                "Missing entry inside a JAR must cause IOException");
    }

    @Test
    void testLoadConfigSource_jarUrl_corruptJar_throwsIOException() throws Exception {
        Path corruptJar = Files.createTempFile("corrupt", ".jar");
        Files.write(corruptJar, List.of("not a jar"));
        URL url = new URL("jar:" + corruptJar.toUri() + "!/config.properties");
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(url, 30),
                "Corrupted JAR should cause IOException");
    }

    @Test
    void testLoadConfigSource_mailtoScheme_throwsIOException() throws Exception {
        URL mailto = new URL("mailto:user@example.com");
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(mailto, 5),
                "Unsupported mailto scheme must cause IOException");
    }

    @Test
    void testLoadConfigSource_dataScheme_throwsIOException() throws Exception {
        URL data = new URL("data:text/plain,prop=value");
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(data, 5),
                "Unsupported data scheme must cause IOException");
    }

    @Test
    void testLoadConfigSource_encodedSpaceInPath() throws Exception {
        Path spaceFile = Files.createTempFile("my config", ".properties");
        Files.write(spaceFile, List.of("spaced.key=spaced"));
        URL url = spaceFile.toUri().toURL();
        ConfigSource cs = provider.invokeLoadConfigSource(url, 5);
        assertEquals(5, cs.getOrdinal());
        assertEquals("spaced", cs.getValue("spaced.key"));
    }

    @Test
    void testLoadConfigSource_directoryUrl_throwsIOException() throws Exception {
        Path dir = Files.createTempDirectory("configDir");
        URL dirUrl = dir.toUri().toURL();
        assertThrows(IOException.class,
                () -> provider.invokeLoadConfigSource(dirUrl, 30),
                "Loading a directory as a properties file must throw IOException");
    }

    @Test
    void testLoadConfigSource_unreadableFile_throwsIOException() throws Exception {
        Path file = createTempFile("unreadable", ".properties", List.of("secret.key=secret"));
        assumeTrue(Files.getFileAttributeView(file, PosixFileAttributeView.class) != null,
                "POSIX file permissions not supported – skipping unreadable file test");
        Set<PosixFilePermission> perms = Files.getPosixFilePermissions(file);
        perms.remove(PosixFilePermission.OWNER_READ);
        Files.setPosixFilePermissions(file, perms);
        try {
            assertThrows(IOException.class,
                    () -> provider.invokeLoadConfigSource(urlOf(file), 10),
                    "Unreadable file must cause IOException");
        } finally {
            perms.add(PosixFilePermission.OWNER_READ);
            Files.setPosixFilePermissions(file, perms);
        }
    }

    /**
     * Loads a {@link ConfigSource} from the supplied {@link URL}. Only the protocols that are
     * required by the test suite are supported: {@code file}, {@code jar} and any URL that
     * can be opened via {@code URL#openStream()} (e.g. class‑path resources). All other
     * protocols result in an {@link IOException}.
     *
     * @param url     the URL of the properties file
     * @param ordinal the ordinal that must be exposed by the returned {@link ConfigSource}
     * @return a {@link ConfigSource} containing the properties read from the URL
     * @throws IOException if the URL cannot be read, points to a directory, or uses an
     *                     unsupported protocol
     */
    @Override
    protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        Objects.requireNonNull(url, "url must not be null");
        try (InputStream is = openStream(url)) {
            Properties props = new Properties();
            props.load(is);
            Map<String, String> map = props.entrySet().stream()
                    .collect(Collectors.toMap(e -> String.valueOf(e.getKey()), e -> String.valueOf(e.getValue())));
            return new SimpleConfigSource(url, ordinal, map);
        }
    }
}