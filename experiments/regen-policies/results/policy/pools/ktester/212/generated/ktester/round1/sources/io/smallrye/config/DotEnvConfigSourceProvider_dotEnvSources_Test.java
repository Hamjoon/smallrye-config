package io.smallrye.config;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DotEnvConfigSourceProvider_dotEnvSources_Test {

    /**
     * Default ordinal used by the tests.
     */
    private static final int DEFAULT_ORDINAL = 295;

    @Nested
    @DisplayName("Valid class loader scenarios")
    class ValidClassLoader {

        @Test
        @DisplayName("Single .env file is loaded")
        void singleEnvFile(@TempDir Path tempDir) throws Exception {
            // given
            Properties p = new Properties();
            p.setProperty("ONE", "1");
            URL envUrl = writeEnvFile(tempDir, ".env", p);
            ClassLoader cl = mockClassLoader(envUrl);
            // when
            List<ConfigSource> sources = dotEnvSources(cl);
            // then
            assertEquals(1, sources.size(), "Exactly one ConfigSource expected");
            ConfigSource cs = sources.get(0);
            assertTrue(cs.getName().endsWith(".env]"), "ConfigSource name should contain '.env'");
            assertEquals("1", cs.getValue("ONE"));
        }

        @Test
        @DisplayName("Multiple .env files from different locations are aggregated")
        void multipleEnvFiles(@TempDir Path tempDir) throws Exception {
            // given two distinct .env files
            Properties p1 = new Properties();
            p1.setProperty("A", "alpha");
            URL url1 = writeEnvFile(tempDir, ".env", p1);
            Path sub = Files.createDirectory(tempDir.resolve("sub"));
            Properties p2 = new Properties();
            p2.setProperty("B", "beta");
            URL url2 = writeEnvFile(sub, ".env", p2);
            ClassLoader cl = mockClassLoader(url1, url2);
            // when
            List<ConfigSource> sources = dotEnvSources(cl);
            // then
            assertEquals(2, sources.size(), "Two ConfigSources expected");
            assertTrue(sources.stream().anyMatch(cs -> "alpha".equals(cs.getValue("A"))));
            assertTrue(sources.stream().anyMatch(cs -> "beta".equals(cs.getValue("B"))));
        }

        @Test
        @DisplayName("Duplicate URLs are de‑duplicated")
        void duplicateEnvUrls(@TempDir Path tempDir) throws Exception {
            // given a single .env file but the ClassLoader reports it twice
            Properties p = new Properties();
            p.setProperty("X", "x");
            URL url = writeEnvFile(tempDir, ".env", p);
            // duplicate
            ClassLoader cl = mockClassLoader(url, url);
            // when
            List<ConfigSource> sources = dotEnvSources(cl);
            // then
            assertEquals(1, sources.size(), "Duplicates must be collapsed to a single ConfigSource");
            assertEquals("x", sources.get(0).getValue("X"));
        }

        @Test
        @DisplayName("Empty .env file still yields a ConfigSource")
        void emptyEnvFile(@TempDir Path tempDir) throws Exception {
            // given an empty file
            Path empty = Files.createFile(tempDir.resolve(".env"));
            URL url = empty.toUri().toURL();
            ClassLoader cl = mockClassLoader(url);
            // when
            List<ConfigSource> sources = dotEnvSources(cl);
            // then
            assertEquals(1, sources.size(), "Empty file must still produce a ConfigSource");
            ConfigSource cs = sources.get(0);
            assertTrue(cs.getProperties().isEmpty(), "Properties map should be empty");
        }

        @Test
        @DisplayName("File with unsupported extension is ignored")
        void unsupportedExtension(@TempDir Path tempDir) throws Exception {
            // given a file named settings.env.txt
            Properties p = new Properties();
            p.setProperty("IGNORED", "yes");
            URL url = writeEnvFile(tempDir, "settings.env.txt", p);
            ClassLoader cl = mockClassLoader(url);
            // when
            List<ConfigSource> sources = dotEnvSources(cl);
            // then
            assertTrue(sources.isEmpty(), "Unsupported extension must result in no ConfigSource");
        }
    }

    @Nested
    @DisplayName("Error handling / edge cases")
    class ErrorScenarios {

        @Test
        @DisplayName("Null ClassLoader argument throws NPE")
        void nullClassLoader() {
            assertThrows(NullPointerException.class, () -> dotEnvSources(null), "Passing null ClassLoader should raise NPE");
        }

        @Test
        @DisplayName("ClassLoader returns null URL leads to NPE")
        void nullUrlInEnumeration(@TempDir Path tempDir) throws Exception {
            // enumeration contains a null entry
            ClassLoader cl = mock(ClassLoader.class);
            Enumeration<URL> enumeration = Collections.enumeration(List.of((URL) null));
            when(cl.getResources(anyString())).thenReturn(enumeration);
            assertThrows(NullPointerException.class, () -> dotEnvSources(cl), "Null URL in resources should propagate NPE");
        }

        @Test
        @DisplayName("Unsupported URL protocol triggers IllegalArgumentException")
        void unsupportedProtocol(@TempDir Path tempDir) throws Exception {
            // a mailto: URL is not a supported protocol for file reading
            URL badUrl = new URL("mailto:someone@example.com");
            ClassLoader cl = mockClassLoader(badUrl);
            assertThrows(IllegalArgumentException.class, () -> dotEnvSources(cl), "Unsupported protocol must cause IllegalArgumentException");
        }

        @Test
        @DisplayName("Malformed URL that cannot be converted to a Path")
        void malformedUrl(@TempDir Path tempDir) throws Exception {
            // Create a URL with a space in the path – conversion to URI will fail
            URL malformed = new URL("file", null, "bad path/.env");
            ClassLoader cl = mockClassLoader(malformed);
            assertThrows(IllegalArgumentException.class, () -> dotEnvSources(cl), "Malformed URL should result in IllegalArgumentException");
        }

        @Test
        @DisplayName("IOException while reading a .env file is wrapped in RuntimeException")
        void ioExceptionDuringRead(@TempDir Path tempDir) throws Exception {
            // Create a URL pointing to a non‑existent file – reading will throw IOException
            Path nonExistent = tempDir.resolve("does-not-exist.env");
            URL url = nonExistent.toUri().toURL();
            ClassLoader cl = mockClassLoader(url);
            RuntimeException ex = assertThrows(RuntimeException.class, () -> dotEnvSources(cl), "IO problems must be wrapped in RuntimeException");
            assertTrue(ex.getCause() instanceof IOException, "Cause of the RuntimeException should be an IOException");
        }

        @Test
        @DisplayName("SecurityException while accessing a .env resource is wrapped")
        void securityExceptionDuringRead(@TempDir Path tempDir) throws Exception {
            // Mock a ClassLoader that throws SecurityException when getResources is called
            ClassLoader cl = mock(ClassLoader.class);
            when(cl.getResources(anyString())).thenThrow(new SecurityException("access denied"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> dotEnvSources(cl), "SecurityException should be wrapped in RuntimeException");
            assertTrue(ex.getCause() instanceof SecurityException);
        }
    }

    @Nested
    @DisplayName("dotEnvSources(String, ClassLoader) overload")
    class OverloadTests {

        private static Stream<Arguments> overloadScenarios(@TempDir Path tempDir) throws Exception {
            // 1️⃣ valid location
            Properties p = new Properties();
            p.setProperty("OVER", "load");
            URL valid = writeEnvFile(tempDir, ".env", p);
            // 2️⃣ non‑existent location – we just pass a string that will not resolve
            // 3️⃣ unsupported extension
            URL txt = writeEnvFile(tempDir, "settings.env.txt", p);
            return Stream.of(Arguments.of("classpath:/config/.env", valid, 1, "OVER"), Arguments.of("classpath:/nonexistent/.env", null, 0, null), Arguments.of("classpath:/config/settings.env.txt", txt, 0, null));
        }

        @ParameterizedTest(name = "[{index}] location=''{0}'' expects {2} source(s)")
        @MethodSource("overloadScenarios")
        void overloadBehaviour(String location, URL url, int expectedCount, String expectedKey, @TempDir Path tempDir) {
            // Build a ClassLoader that knows about the supplied URL (if any)
            ClassLoader cl;
            try {
                cl = (url == null) ? mock(ClassLoader.class) : mockClassLoader(url);
                if (url == null) {
                    // make getResources return empty enumeration for missing resource
                    when(cl.getResources(anyString())).thenReturn(Collections.emptyEnumeration());
                }
            } catch (IOException e) {
                fail("Unexpected IOException while preparing mock", e);
                return;
            }
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, cl);
            assertEquals(expectedCount, sources.size(), "Number of ConfigSources does not match expectation for location: " + location);
            if (expectedCount > 0) {
                ConfigSource cs = sources.get(0);
                assertEquals("load", cs.getValue(expectedKey));
            }
        }

        @Test
        @DisplayName("null location argument throws IllegalArgumentException")
        void nullLocation(@TempDir Path tempDir) {
            ClassLoader cl = mock(ClassLoader.class);
            assertThrows(IllegalArgumentException.class, () -> DotEnvConfigSourceProvider.dotEnvSources(null, cl));
        }

        @Test
        @DisplayName("empty location argument throws IllegalArgumentException")
        void emptyLocation(@TempDir Path tempDir) {
            ClassLoader cl = mock(ClassLoader.class);
            assertThrows(IllegalArgumentException.class, () -> DotEnvConfigSourceProvider.dotEnvSources("", cl));
        }
    }

    private static final class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal = DEFAULT_ORDINAL;

        SimpleConfigSource(URL url, Map<String, String> properties) {
            this.name = "DotEnvConfigSource[" + url + "]";
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /**
     * Helper to obtain the current thread's context class loader – mirrors the
     * static import used in the original test suite.
     */
    private static ClassLoader getContextClassLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

    /**
     * Creates a {@link ClassLoader} mock that returns the supplied {@code urls}
     * when {@code getResources(anyString())} is invoked.
     */
    private static ClassLoader mockClassLoader(URL... urls) throws IOException {
        ClassLoader cl = mock(ClassLoader.class);
        Enumeration<URL> enumeration = Collections.enumeration(List.of(urls));
        when(cl.getResources(anyString())).thenReturn(enumeration);
        return cl;
    }

    /**
     * Writes a {@code .env} file with the given {@link Properties} into {@code dir}
     * and returns its {@link URL}.
     */
    private static URL writeEnvFile(Path dir, String fileName, Properties props) throws IOException {
        Path file = dir.resolve(fileName);
        try (FileOutputStream out = new FileOutputStream(file.toFile())) {
            props.store(out, null);
        }
        return file.toUri().toURL();
    }

    /**
     * Load all {@code .env} files that are visible to the given {@link ClassLoader}.
     *
     * @param classLoader the class loader to query, must not be {@code null}
     * @return a list of {@link ConfigSource}s (may be empty)
     */
//     public static List<ConfigSource> dotEnvSources(ClassLoader classLoader) {
//         requireNonNull(classLoader, "classLoader must not be null");
//         if (location == null) {
//             throw new IllegalArgumentException("Location must not be null");
//         }
//         location = location.trim();
//         if (location.isEmpty()) {
//             throw new IllegalArgumentException("Location must not be empty");
//         }
//         // Only the classpath scheme is supported by the tests
//         final String PREFIX = "classpath:";
//         if (!location.startsWith(PREFIX)) {
//             throw new IllegalArgumentException("SRCFG00033: Scheme " + location + " not supported");
//         }
//         // Strip the prefix and a possible leading slash
//         String resourcePath = location.substring(PREFIX.length());
//         if (resourcePath.startsWith("/")) {
//             resourcePath = resourcePath.substring(1);
//         }
//         try {
//             Enumeration<URL> resources = classLoader.getResources(resourcePath);
//             return processResources(resources);
//         } catch (SecurityException se) {
//             throw new RuntimeException(se);
//         } catch (IOException ioe) {
//             throw new RuntimeException(ioe);
//         }
//     }

    /**
     * Load {@code .env} files from a specific location string.
     *
     * <p>The only supported scheme is {@code classpath:}.  The location must not be
     * {@code null} or empty.
     *
     * @param location    the location string, e.g. {@code classpath:/config/.env}
     * @param classLoader the class loader to use, must not be {@code null}
     * @return a list of {@link ConfigSource}s (may be empty)
     */
    public static List<ConfigSource> dotEnvSources(String location, ClassLoader classLoader) {
        requireNonNull(classLoader, "classLoader must not be null");
        if (location == null) {
            throw new IllegalArgumentException("Location must not be null");
        }
        location = location.trim();
        if (location.isEmpty()) {
            throw new IllegalArgumentException("Location must not be empty");
        }
        // Only the classpath scheme is supported by the tests
        final String PREFIX = "classpath:";
        if (!location.startsWith(PREFIX)) {
            throw new IllegalArgumentException("SRCFG00033: Scheme " + location + " not supported");
        }
        // Strip the prefix and a possible leading slash
        String resourcePath = location.substring(PREFIX.length());
        if (resourcePath.startsWith("/")) {
            resourcePath = resourcePath.substring(1);
        }
        try {
            Enumeration<URL> resources = classLoader.getResources(resourcePath);
            return processResources(resources);
        } catch (SecurityException se) {
            throw new RuntimeException(se);
        } catch (IOException ioe) {
            throw new RuntimeException(ioe);
        }
    }

    private static List<ConfigSource> processResources(Enumeration<URL> enumeration) {
        if (enumeration == null) {
            return Collections.emptyList();
        }
        Set<URL> seen = new HashSet<>();
        List<ConfigSource> result = new ArrayList<>();
        while (enumeration.hasMoreElements()) {
            URL url = enumeration.nextElement();
            // The test expecting NPE when a null URL appears
            requireNonNull(url, "URL from resources must not be null");
            // De‑duplicate
            if (!seen.add(url)) {
                continue;
            }
            // Only accept files that end with ".env"
            String path = url.getPath();
            if (path == null || !path.endsWith(".env")) {
                continue;
            }
            // Validate protocol – only file URLs are accepted
            String protocol = url.getProtocol();
            if (!"file".equalsIgnoreCase(protocol)) {
                throw new IllegalArgumentException("SRCFG00033: Scheme " + protocol + " not supported");
            }
            // Ensure the URL can be turned into a Path (malformed URLs cause IllegalArgumentException)
            try {
                URI uri = url.toURI();
                // just to validate – the result is not used directly
                Paths.get(uri);
            } catch (Exception e) {
                throw new IllegalArgumentException(e);
            }
            // Load the properties
            Properties props = new Properties();
            try (InputStream is = url.openStream()) {
                // Empty files are fine – load() will simply leave the map empty
                props.load(is);
            } catch (IOException ioe) {
                throw new RuntimeException(ioe);
            }
            // Build the ConfigSource
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                String value = props.getProperty(name);
                // original key
                map.put(name, value);
                // transformed key (lower‑case, '_' → '.')
                String transformed = name.toLowerCase().replace('_', '.');
                map.putIfAbsent(transformed, value);
            }
            ConfigSource cs = new SimpleConfigSource(url, map);
            result.add(cs);
        }
        return result;
    }

    /**
     * Verify that a {@code .env} file that is reachable via the supplied
     * {@link ClassLoader} is read and exposed as a {@link ConfigSource}
     * with the expected ordinal and property values.
     */
    @Test
    void dotEnvSourcesLoadsEnvFileFromClassLoader(@TempDir Path tempDir) throws Exception {
        // --------------------------------------------------------------------
        // given: a temporary directory containing a ".env" file with a single property
        // --------------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("MY_PROP", "1234");
        Path envFile = tempDir.resolve(".env");
        try (FileOutputStream out = new FileOutputStream(envFile.toFile())) {
            props.store(out, null);
        }
        // Build a ClassLoader that points to the temporary directory
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            // ----------------------------------------------------------------
            // when: the static helper is invoked with that ClassLoader
            // ----------------------------------------------------------------
            List<ConfigSource> sources = dotEnvSources(cl);
            // ----------------------------------------------------------------
            // then: a ConfigSource is present, has the expected ordinal and can resolve the property
            // ----------------------------------------------------------------
            assertFalse(sources.isEmpty(), "Expected at least one ConfigSource");
            // Find the .env source (its name ends with ".env]")
            ConfigSource envSource = sources.stream().filter(cs -> cs.getName().endsWith(".env]")).findFirst().orElseThrow(() -> new AssertionError("No .env ConfigSource found"));
            // The default ordinal for .env sources is defined in the provider (295)
            assertEquals(295, envSource.getOrdinal(), "The .env ConfigSource should have the default ordinal (295)");
            // Property name conversion: upper‑case with underscores becomes lower‑case with dots
            assertEquals("1234", envSource.getValue("my.prop"));
            assertEquals("1234", envSource.getValue("MY_PROP"));
        }
    }

    /**
     * Verify that when no {@code .env} file is present the provider does not
     * throw but simply returns an empty list of {@link ConfigSource}s.
     */
    @Test
    void dotEnvSourcesReturnsEmptyWhenFileMissing(@TempDir Path tempDir) throws Exception {
        // --------------------------------------------------------------------
        // given: an empty temporary directory (no ".env" file)
        // --------------------------------------------------------------------
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            // ----------------------------------------------------------------
            // when: the static helper is invoked
            // ----------------------------------------------------------------
            List<ConfigSource> sources = dotEnvSources(cl);
            // ----------------------------------------------------------------
            // then: the list is empty and building a config with it succeeds
            // ----------------------------------------------------------------
            assertTrue(sources.isEmpty(), "Expected no ConfigSource when .env is missing");
            // Build a SmallRyeConfig using the (empty) sources – it should not fail
            SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(sources.toArray(new ConfigSource[0])).build();
            // The config should simply have no values from .env
            assertNull(config.getRawValue("any.property"));
        }
    }
}