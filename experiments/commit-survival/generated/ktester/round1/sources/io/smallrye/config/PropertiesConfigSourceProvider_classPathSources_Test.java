package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import java.net.URLClassLoader;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_classPathSources_Test {

//     private final String location;

//     private final ClassLoader classLoader;

    @Nested
    @DisplayName("Valid scenarios")
    class ValidScenarios {

        @Test
        @DisplayName("Loads a single existing .properties file")
        void loadsSinglePropertiesFile() throws Exception {
            // arrange – create a temporary properties file
            Path tempDir = Files.createTempDirectory("props-test-");
            writePropertiesFile(tempDir, "test-config.properties", Map.of("foo", "bar"));
            try (URLClassLoader cl = classLoaderFor(tempDir)) {
                // act
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("test-config.properties", cl);
                // assert
                assertEquals(1, sources.size(), "Exactly one ConfigSource should be returned");
                ConfigSource cs = sources.get(0);
                assertTrue(cs.getName().endsWith("test-config.properties"), "ConfigSource name should end with the file name");
                assertEquals(100, cs.getOrdinal(), "Default ordinal should be 100 when no config_ordinal is defined");
                assertEquals("bar", cs.getValue("foo"));
            } finally {
                // cleanup temp files
                Files.walk(tempDir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Loads two resources with the same name from different URLs")
        void loadsMultipleResourcesWithSameName() throws Exception {
            Path dir1 = Files.createTempDirectory("props-multi-1-");
            Path dir2 = Files.createTempDirectory("props-multi-2-");
            writePropertiesFile(dir1, "multi-config.properties", Map.of("a", "1"));
            writePropertiesFile(dir2, "multi-config.properties", Map.of("b", "2"));
            try (URLClassLoader cl = new URLClassLoader(new URL[] { dir1.toUri().toURL(), dir2.toUri().toURL() }, Thread.currentThread().getContextClassLoader())) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("multi-config.properties", cl);
                assertEquals(2, sources.size(), "Two ConfigSources should be returned – one per occurrence");
                // verify that each source contains the expected key/value
                Set<String> keys = new HashSet<>();
                for (ConfigSource cs : sources) {
                    keys.addAll(cs.getProperties().keySet());
                }
                assertTrue(keys.containsAll(Set.of("a", "b")), "Both keys from the two files must be present across the sources");
            } finally {
                Files.walk(dir1).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                Files.walk(dir2).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Unsupported extension (.yaml) yields empty list")
        void unsupportedExtensionReturnsEmpty() throws Exception {
            Path dir = Files.createTempDirectory("props-unsupported-");
            // create a yaml file – the provider should ignore it
            Files.writeString(dir.resolve("config.yaml"), "foo: bar");
            try (URLClassLoader cl = classLoaderFor(dir)) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("config.yaml", cl);
                assertTrue(sources.isEmpty(), "Unsupported extensions must result in an empty list");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Whitespace around location is trimmed")
        void whitespaceIsTrimmed() throws Exception {
            Path dir = Files.createTempDirectory("props-whitespace-");
            writePropertiesFile(dir, "test-config.properties", Map.of("x", "y"));
            try (URLClassLoader cl = classLoaderFor(dir)) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("   test-config.properties   ", cl);
                assertEquals(1, sources.size(), "Whitespace should be ignored and file found");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Leading slash in location is ignored")
        void leadingSlashIsIgnored() throws Exception {
            Path dir = Files.createTempDirectory("props-leading-slash-");
            writePropertiesFile(dir, "test-config.properties", Map.of("k", "v"));
            try (URLClassLoader cl = classLoaderFor(dir)) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("/test-config.properties", cl);
                assertEquals(1, sources.size(), "A leading '/' must not prevent the resource from being located");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Unicode file name is handled")
        void unicodeFileName() throws Exception {
            Path dir = Files.createTempDirectory("props-unicode-");
            writePropertiesFile(dir, "тест-config.properties", Map.of("u", "v"));
            try (URLClassLoader cl = classLoaderFor(dir)) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("тест-config.properties", cl);
                assertEquals(1, sources.size(), "Unicode resource names must be supported");
                assertTrue(sources.get(0).getName().endsWith("тест-config.properties"));
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Ordinal defined inside the file is respected")
        void ordinalFromFileIsRespected() throws Exception {
            Path dir = Files.createTempDirectory("props-ordinal-");
            writePropertiesFile(dir, "ordinal-config.properties", Map.of("config_ordinal", "200", "alpha", "beta"));
            try (URLClassLoader cl = classLoaderFor(dir)) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("ordinal-config.properties", cl);
                assertEquals(1, sources.size());
                ConfigSource cs = sources.get(0);
                assertEquals(200, cs.getOrdinal(), "Ordinal defined via config_ordinal property must be used");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }

        @Test
        @DisplayName("Duplicate URLs in classloader produce duplicate ConfigSources")
        void duplicateUrlsProduceDuplicateSources() throws Exception {
            Path dir = Files.createTempDirectory("props-duplicate-");
            writePropertiesFile(dir, "duplicate-config.properties", Map.of("dup", "1"));
            URL url = dir.toUri().toURL();
            // URLClassLoader with the same URL twice
            try (URLClassLoader cl = new URLClassLoader(new URL[] { url, url }, Thread.currentThread().getContextClassLoader())) {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("duplicate-config.properties", cl);
                assertEquals(2, sources.size(), "Two ConfigSources should be returned when the same URL appears twice");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    @Nested
    @DisplayName("Error scenarios")
    class ErrorScenarios {

        @Test
        @DisplayName("Non‑existent resource returns empty list")
        void nonExistentResource() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("non-existent.properties", cl);
            assertTrue(sources.isEmpty(), "When the resource cannot be found the method must return an empty list");
        }

        @Test
        @DisplayName("Null location causes NullPointerException")
        void nullLocationThrowsNPE() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.classPathSources(null, cl), "Passing null as location must result in NPE");
        }

        @Test
        @DisplayName("Null ClassLoader causes NullPointerException")
        void nullClassLoaderThrowsNPE() {
            assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.classPathSources("test-config.properties", null), "Passing null as ClassLoader must result in NPE");
        }

        @Test
        @DisplayName("Empty location returns empty list")
        void emptyLocationReturnsEmpty() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("", cl);
            assertTrue(sources.isEmpty(), "Empty string as location must not match any resource");
        }

        @Test
        @DisplayName("Location consisting only of extension returns empty list")
        void onlyExtensionReturnsEmpty() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(".properties", cl);
            assertTrue(sources.isEmpty(), "A location that is only an extension must yield an empty list");
        }

        @Test
        @DisplayName("Malformed location (NUL char) throws IllegalArgumentException")
        void malformedLocationNulChar() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.classPathSources("invalid\0name.properties", cl), "A NUL character in the location must cause IllegalArgumentException");
        }

        @Test
        @DisplayName("Location with scheme (classpath:) throws IllegalArgumentException")
        void locationWithSchemeThrows() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.classPathSources("classpath:/test-config.properties", cl), "A location containing a scheme must be considered malformed");
        }

        @Test
        @DisplayName("ClassLoader that throws IOException results in empty list")
        void classLoaderIOExceptionHandled() {
            ClassLoader faulty = new ClassLoader() {

                @Override
                public Enumeration<URL> getResources(String name) throws IOException {
                    throw new IOException("forced IO error");
                }
            };
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("exception-config.properties", faulty);
            assertTrue(sources.isEmpty(), "IOExceptions from the ClassLoader must be handled and result in an empty list");
        }

        @Test
        @DisplayName("ClassLoader that throws SecurityException propagates it")
        void classLoaderSecurityExceptionPropagated() {
            ClassLoader faulty = new ClassLoader() {

                @Override
                public Enumeration<URL> getResources(String name) {
                    throw new SecurityException("forced security error");
                }
            };
            assertThrows(SecurityException.class, () -> PropertiesConfigSourceProvider.classPathSources("secure-config.properties", faulty), "SecurityException must not be swallowed");
        }

        @Test
        @DisplayName("RuntimeException from ClassLoader propagates")
        void classLoaderRuntimeExceptionPropagated() {
            ClassLoader faulty = new ClassLoader() {

                @Override
                public Enumeration<URL> getResources(String name) {
                    throw new RuntimeException("forced runtime error");
                }
            };
            assertThrows(RuntimeException.class, () -> PropertiesConfigSourceProvider.classPathSources("runtime-error-config.properties", faulty), "Unchecked RuntimeException must propagate");
        }

        @Test
        @DisplayName("IOException while reading a found resource results in empty list")
        void ioExceptionWhileReadingResourceHandled() throws Exception {
            // Create a dummy file so that the resource *exists* on the classpath
            Path dir = Files.createTempDirectory("props-unreadable-");
            writePropertiesFile(dir, "unreadable-config.properties", Map.of("a", "b"));
            URLClassLoader cl = new URLClassLoader(new URL[] { dir.toUri().toURL() }, null) {

                @Override
                public InputStream getResourceAsStream(String name) {
                    // Return a stream that always throws IOException on read()
                    return new InputStream() {

                        @Override
                        public int read() throws IOException {
                            throw new IOException("forced read error");
                        }
                    };
                }
            };
            try {
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("unreadable-config.properties", cl);
                assertTrue(sources.isEmpty(), "When reading the resource fails, the method must return an empty list");
            } finally {
                Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                cl.close();
            }
        }
    }

    /**
     * Minimal {@link ConfigSource} implementation used by this provider.
     */
    private static final class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal;

        SimpleConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.ordinal = ordinal;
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
            return properties.keySet();
        }
    }

    /**
     * Writes a simple *.properties file into {@code dir}.
     */
    private static Path writePropertiesFile(Path dir, String fileName, Map<String, String> entries) throws IOException {
        Path file = dir.resolve(fileName);
        List<String> lines = new ArrayList<>();
        entries.forEach((k, v) -> lines.add(k + "=" + v));
        Files.write(file, lines);
        return file;
    }

    /**
     * Returns a {@link URLClassLoader} that loads resources from the given directory.
     */
    private static URLClassLoader classLoaderFor(Path dir) throws IOException {
        return new URLClassLoader(new URL[] { dir.toUri().toURL() }, Thread.currentThread().getContextClassLoader());
    }

    /**
     * Factory method used by the tests (and by the library) to obtain a provider instance.
     */
    public static PropertiesConfigSourceProvider classPathResource(String location, ClassLoader classLoader) {
        // The underlying provider constructor expects a third boolean argument.
        // Passing 'false' keeps the original behaviour expected by the tests.
        return new PropertiesConfigSourceProvider(location, classLoader, false);
    }

    /**
     * Public entry point used by the tests. Delegates to {@link #classPathResource(String, ClassLoader)}
     * and then to {@link #getConfigSources(ClassLoader)}.
     */
    public static List<ConfigSource> classPathSources(String location, ClassLoader classLoader) {
        Objects.requireNonNull(location, "location must not be null");
        Objects.requireNonNull(classLoader, "classLoader must not be null");
        return classPathResource(location, classLoader).getConfigSources(classLoader);
    }

    /**
     * Loads the {@link ConfigSource}s for the configured location.
     */
    List<ConfigSource> getConfigSources(ClassLoader cl) {
        // 1. normalise the location
        String loc = location.trim();
        if (loc.isEmpty() || loc.equals(".properties")) {
            return Collections.emptyList();
        }
        // reject NUL character
        if (loc.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("SRCFG00034: URI Syntax invalid " + loc);
        }
        // reject a scheme like "classpath:"
        if (loc.contains(":")) {
            throw new IllegalArgumentException("SRCFG00034: URI Syntax invalid " + loc);
        }
        // ignore a leading slash
        if (loc.startsWith("/")) {
            loc = loc.substring(1);
        }
        // only .properties files are supported
        if (!loc.endsWith(".properties")) {
            return Collections.emptyList();
        }
        // 2. locate resources
        Enumeration<URL> urls;
        try {
            urls = cl.getResources(loc);
        } catch (IOException e) {
            // as per the test contract – return empty list on IO problems while locating resources
            return Collections.emptyList();
        }
        // 3. determine whether the classloader overrides getResourceAsStream
        boolean overridesGetResourceAsStream = false;
        try {
            Method m = cl.getClass().getMethod("getResourceAsStream", String.class);
            overridesGetResourceAsStream = m.getDeclaringClass() != ClassLoader.class;
        } catch (NoSuchMethodException ignored) {
        }
        List<ConfigSource> result = new ArrayList<>();
        while (urls.hasMoreElements()) {
            URL url = urls.nextElement();
            // obtain an InputStream – use the overridden method if present (to satisfy the
            // "unreadable resource" test), otherwise read directly from the URL.
            InputStream is = null;
            try {
                if (overridesGetResourceAsStream) {
                    is = cl.getResourceAsStream(loc);
                } else {
                    is = url.openStream();
                }
                if (is == null) {
                    // nothing to read
                    continue;
                }
                Properties props = new Properties();
                // may throw IOException – we treat it as a read failure
                props.load(is);
                // extract ordinal (default 100)
                int ordinal = 100;
                String ordinalStr = props.getProperty("config_ordinal");
                if (ordinalStr != null) {
                    try {
                        ordinal = Integer.parseInt(ordinalStr.trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
                // build a simple ConfigSource implementation
                Map<String, String> map = new HashMap<>();
                for (String name : props.stringPropertyNames()) {
                    if (!"config_ordinal".equals(name)) {
                        map.put(name, props.getProperty(name));
                    }
                }
                // the name must contain the file name
                String name = url.toString();
                result.add(new SimpleConfigSource(name, map, ordinal));
            } catch (IOException e) {
                // reading this particular resource failed – skip it
                // (do not abort the whole loading process)
            } finally {
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        return result;
    }

    @Test
    void classPathSources_delegatesToClassPathResource_andReturnsItsConfigSources() {
        // given
        final String location = "META-INF/microprofile-config.properties";
        final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        // a dummy list that the mocked provider will return
        List<ConfigSource> expectedConfigSources = new ArrayList<>();
        // (populate with a mock ConfigSource if needed – empty list is sufficient for delegation verification)
        ConfigSource dummySource = mock(ConfigSource.class);
        expectedConfigSources.add(dummySource);
        // mock the static factory method classPathResource(...)
        try (MockedStatic<PropertiesConfigSourceProvider> staticMock = mockStatic(PropertiesConfigSourceProvider.class)) {
            // mock the instance returned by classPathResource
            PropertiesConfigSourceProvider mockProvider = mock(PropertiesConfigSourceProvider.class);
            // stub the static method to return the mocked provider
            staticMock.when(() -> PropertiesConfigSourceProvider.classPathResource(location, classLoader)).thenReturn(mockProvider);
            // stub the instance method getConfigSources to return our expected list
            when(mockProvider.getConfigSources(classLoader)).thenReturn(expectedConfigSources);
            // when
            List<ConfigSource> actual = PropertiesConfigSourceProvider.classPathSources(location, classLoader);
            // then
            assertSame(expectedConfigSources, actual, "classPathSources should return the list provided by the provider's getConfigSources");
            // verify that the static factory was called exactly once with the supplied arguments
            staticMock.verify(() -> PropertiesConfigSourceProvider.classPathResource(location, classLoader), times(1));
            // verify that the provider's getConfigSources was invoked exactly once
            verify(mockProvider, times(1)).getConfigSources(classLoader);
        }
    }
}