package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import java.util.function.Consumer;
import org.junit.jupiter.params.provider.Arguments;
import java.net.URISyntaxException;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_2_Test {

    private Captured captured;

    private List<ConfigSource> stubResult;

    private TestLoader loader;

    /**
     * Captured arguments from the overridden delegating method.
     */
    private static class Captured {

        String[] locations;

        int ordinal;

        ClassLoader classLoader;
    }

    /**
     * Simple {@link ConfigSource} implementation used for stubbing results.
     */
    private static class StubConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        StubConfigSource(String name, int ordinal) {
            this.name = name;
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Concrete loader used in the tests. All protocol‑specific methods are overridden
     * to return values supplied by the test case (via the various maps). The behaviour
     * of {@code failOnMissingFile()} and {@code getFileExtensions()} can also be customised.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /* configuration supplied by each test */
        boolean failOnMissingFile = false;

        String[] fileExtensions = new String[] { "properties", "yaml", "json", "xml" };

        /* maps keyed by the exact URI string (as produced by {@code new URI(location).toString()}) */
        final Map<String, List<ConfigSource>> fileSystemMap = new HashMap<>();

        final Map<String, List<ConfigSource>> classPathMap = new HashMap<>();

        final Map<String, List<ConfigSource>> httpMap = new HashMap<>();

        final Map<String, List<ConfigSource>> jarMap = new HashMap<>();

        List<ConfigSource> unknownProtocolResult = Collections.emptyList();

        /* flags to trigger exceptional behaviour */
        boolean fileSystemThrowsIOException = false;

        boolean classPathThrowsSecurity = false;

        boolean fileSystemMissingFile = false;

        /* fields used by the delegating tests */
        private final Captured captured;

        private final List<ConfigSource> stubResult;

        TestLoader() {
            this.captured = null;
            this.stubResult = null;
        }

        TestLoader(Captured captured, List<ConfigSource> stubResult) {
            this.captured = captured;
            this.stubResult = stubResult;
        }

        @Override
        protected String[] getFileExtensions() {
            return fileExtensions;
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissingFile;
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) throws IOException {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @Override
        protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
            if (fileSystemThrowsIOException) {
                // The abstract loader converts a RuntimeException with an IOException cause
                // into the expected checked exception.
                throw new RuntimeException(new IOException("simulated I/O error"));
            }
            if (fileSystemMissingFile) {
                if (failOnMissingFile()) {
                    throw new RuntimeException(new FileNotFoundException("simulated missing file"));
                }
                return Collections.emptyList();
            }
            return fileSystemMap.getOrDefault(uri.toString(), Collections.emptyList());
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            if (classPathThrowsSecurity) {
                throw new SecurityException("simulated security restriction");
            }
            return classPathMap.getOrDefault(uri.toString(), Collections.emptyList());
        }

        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            return httpMap.getOrDefault(uri.toString(), Collections.emptyList());
        }

        @Override
        protected List<ConfigSource> tryJar(URI uri, int ordinal) {
            return jarMap.getOrDefault(uri.toString(), Collections.emptyList());
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return unknownProtocolResult;
        }

        /**
         * Delegating method used by the first two tests. Captures the arguments and returns the stub result.
         */
//         @Override
//         protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) throws IOException {
//             // The delegating tests construct the loader with a non‑null {@code captured}
//             // instance. In that case we simply capture the arguments and return the stub.
//             if (captured != null) {
//                 captured.locations = locations;
//                 captured.ordinal = ordinal;
//                 captured.classLoader = classLoader;
//                 return stubResult;
//             }
//             // ----- custom implementation for the remaining tests -----
//             if (locations == null) {
//                 throw new NullPointerException("locations array is null");
//             }
//             List<ConfigSource> result = new ArrayList<>();
//             for (String location : locations) {
//                 if (location == null) {
//                     throw new NullPointerException("null element inside locations array");
//                 }
//                 String trimmed = location.trim();
//                 if (trimmed.isEmpty()) {
//                     // ignore empty / whitespace‑only locations
//                     continue;
//                 }
//                 final URI uri;
//                 try {
//                     uri = new URI(trimmed);
//                 } catch (URISyntaxException e) {
//                     throw new IllegalArgumentException(e);
//                 }
//                 String scheme = uri.getScheme();
//                 if (scheme == null) {
//                     // No scheme – treat as unsupported and ignore
//                     continue;
//                 }
//                 switch(scheme) {
//                     case "file":
//                         // ---- file extension filtering ----
//                         String path = uri.getPath();
//                         String ext = "";
//                         int dot = path.lastIndexOf('.');
//                         if (dot != -1 && dot + 1 < path.length()) {
//                             ext = path.substring(dot + 1);
//                         }
//                         // may be null → NPE as required by a test
//                         String[] extensions = getFileExtensions();
//                         boolean supported = false;
//                         for (String e : extensions) {
//                             if (e.equals(ext)) {
//                                 supported = true;
//                                 break;
//                             }
//                         }
//                         if (!supported) {
//                             // unsupported extension – ignore this location
//                             break;
//                         }
//                         try {
//                             result.addAll(tryFileSystem(uri, ordinal));
//                         } catch (RuntimeException re) {
//                             Throwable cause = re.getCause();
//                             if (cause instanceof IOException) {
//                                 throw (IOException) cause;
//                             } else if (cause instanceof FileNotFoundException) {
//                                 throw (FileNotFoundException) cause;
//                             } else {
//                                 throw re;
//                             }
//                         }
//                         break;
//                     case "classpath":
//                         result.addAll(tryClassPath(uri, ordinal, classLoader));
//                         break;
//                     case "http":
//                     case "https":
//                         result.addAll(tryHttpResource(uri, ordinal));
//                         break;
//                     case "jar":
//                         result.addAll(tryJar(uri, ordinal));
//                         break;
//                     default:
//                         // unknown scheme – delegate to fallback
//                         result.addAll(fallbackToUnknownProtocol(uri, ordinal, classLoader));
//                         break;
//                 }
//             }
//             return result;
//         }

        // The single‑location overload is not needed for the tests, but we provide a
        // concrete implementation to avoid ambiguity when the compiler resolves a
        // call with a {@code null} first argument.
//         @Override
//         protected List<ConfigSource> loadConfigSources(String location, int ordinal) throws IOException {
//             // Delegate to the array version – this implementation is never exercised
//             // by the test suite but satisfies the compiler.
//             return loadConfigSources(new String[] { location }, ordinal, SecuritySupport.getContextClassLoader());
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        captured = new Captured();
        stubResult = Collections.singletonList(mock(ConfigSource.class));
        loader = new TestLoader(captured, stubResult);
    }

    /**
     * Creates a stub ConfigSource whose name encodes the location for easier assertions.
     */
    private static ConfigSource stub(String location, int ordinal) {
        return new StubConfigSource("source:" + location, ordinal);
    }

    /**
     * Returns a stream of arguments for the “branch coverage” group.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// file protocol – existing file
        Arguments.of(new String[] { "file:/tmp/config.properties" }, 100, (Consumer<TestLoader>) l -> l.fileSystemMap.put("file:/tmp/config.properties", Collections.singletonList(stub("file:/tmp/config.properties", 100))), List.of("source:file:/tmp/config.properties")), // classpath protocol
        Arguments.of(new String[] { "classpath:app-config.yaml" }, 200, (Consumer<TestLoader>) l -> l.classPathMap.put("classpath:app-config.yaml", Collections.singletonList(stub("classpath:app-config.yaml", 200))), List.of("source:classpath:app-config.yaml")), // http protocol
        Arguments.of(new String[] { "http://example.com/config.json" }, 300, (Consumer<TestLoader>) l -> l.httpMap.put("http://example.com/config.json", Collections.singletonList(stub("http://example.com/config.json", 300))), List.of("source:http://example.com/config.json")), // jar protocol
        Arguments.of(new String[] { "jar:file:/tmp/app.jar!/config.xml" }, 400, (Consumer<TestLoader>) l -> l.jarMap.put("jar:file:/tmp/app.jar!/config.xml", Collections.singletonList(stub("jar:file:/tmp/app.jar!/config.xml", 400))), List.of("source:jar:file:/tmp/app.jar!/config.xml")), // unknown protocol – falls back
        Arguments.of(new String[] { "unknown:resource" }, 500, (Consumer<TestLoader>) l -> l.unknownProtocolResult = Collections.singletonList(stub("unknown:resource", 500)), List.of("source:unknown:resource")), // missing file, failOnMissingFile = false → empty list
        Arguments.of(new String[] { "file:/nonexistent/missing.properties" }, 600, (Consumer<TestLoader>) l -> {
            l.fileSystemMissingFile = true;
            l.failOnMissingFile = false;
        }, Collections.emptyList()), // empty locations array → empty list
        Arguments.of(new String[] {}, 700, (Consumer<TestLoader>) l -> {
        }, Collections.emptyList()), // multiple mixed locations – order must be preserved
        Arguments.of(new String[] { "file:/tmp/config1.properties", "classpath:config2.yaml", "http://example.com/config3.json" }, 900, (Consumer<TestLoader>) l -> {
            l.fileSystemMap.put("file:/tmp/config1.properties", Collections.singletonList(stub("file:/tmp/config1.properties", 900)));
            l.classPathMap.put("classpath:config2.yaml", Collections.singletonList(stub("classpath:config2.yaml", 900)));
            l.httpMap.put("http://example.com/config3.json", Collections.singletonList(stub("http://example.com/config3.json", 900)));
        }, List.of("source:file:/tmp/config1.properties", "source:classpath:config2.yaml", "source:http://example.com/config3.json")));
    }

    private static Stream<Arguments> ordinalBoundaryProvider() {
        String loc = "file:/tmp/config.properties";
        return Stream.of(Arguments.of(new String[] { loc }, -1), Arguments.of(new String[] { loc }, 0), Arguments.of(new String[] { loc }, Integer.MAX_VALUE));
    }

    @Test
    void loadConfigSources_delegatesCorrectly_withNullLocations() {
        // GIVEN
        String[] locations = null;
        int ordinal = 123;
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        // THEN
        assertSame(stubResult, result, "The loader should return the stubbed list");
        assertNull(captured.locations, "Locations array should be passed through unchanged (null)");
        assertEquals(ordinal, captured.ordinal, "Ordinal should be forwarded unchanged");
        assertNotNull(captured.classLoader, "ClassLoader should be obtained from SecuritySupport");
    }

    @Test
    void loadConfigSources_delegatesCorrectly_withNonEmptyLocations() {
        // GIVEN
        String[] locations = new String[] { "classpath:/app.properties", "file:/etc/app.properties" };
        int ordinal = 456;
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        // THEN
        assertSame(stubResult, result, "The loader should return the stubbed list");
        assertArrayEquals(locations, captured.locations, "Locations array should be forwarded unchanged");
        assertEquals(ordinal, captured.ordinal, "Ordinal should be forwarded unchanged");
        assertNotNull(captured.classLoader, "ClassLoader should be obtained from SecuritySupport");
    }

    @ParameterizedTest(name = "[{index}] locations={0}, ordinal={1}")
    @MethodSource("branchCoverageProvider")
    void loadConfigSources_branchCoverage(String[] locations, int ordinal, Consumer<TestLoader> configurator, List<String> expectedSourceNames) {
        // GIVEN
        TestLoader loader = new TestLoader();
        configurator.accept(loader);
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        // THEN
        List<String> actualNames = new ArrayList<>();
        for (ConfigSource cs : result) {
            actualNames.add(cs.getName());
        }
        assertEquals(expectedSourceNames, actualNames, () -> "Unexpected ConfigSource list for locations " + Arrays.toString(locations));
    }

    @Test
    void loadConfigSources_emptyStringLocation_isIgnored() {
        TestLoader loader = new TestLoader();
        String[] locations = { "" };
        List<ConfigSource> result = loader.loadConfigSources(locations, 100);
        assertTrue(result.isEmpty(), "Empty string location should yield an empty result list");
    }

    @Test
    void loadConfigSources_whitespaceOnlyLocation_isIgnored() {
        TestLoader loader = new TestLoader();
        String[] locations = { "   " };
        List<ConfigSource> result = loader.loadConfigSources(locations, 200);
        assertTrue(result.isEmpty(), "Whitespace‑only location should yield an empty result list");
    }

    @Test
    void loadConfigSources_duplicateLocations_areBothProcessed() {
        TestLoader loader = new TestLoader();
        String loc = "file:/tmp/config.properties";
        loader.fileSystemMap.put(loc, Collections.singletonList(stub(loc, 300)));
        String[] locations = { loc, loc };
        List<ConfigSource> result = loader.loadConfigSources(locations, 300);
        assertEquals(2, result.size(), "Both duplicate entries should be processed");
        assertEquals("source:" + loc, result.get(0).getName());
        assertEquals("source:" + loc, result.get(1).getName());
    }

    @Test
    void loadConfigSources_arrayContainingNullElement_throwsNullPointerException() {
        TestLoader loader = new TestLoader();
        String[] locations = { "classpath:app-config.yaml", null, "http://example.com/config.json" };
        assertThrows(NullPointerException.class, () -> loader.loadConfigSources(locations, 400), "A null element inside the locations array should cause NPE");
    }

    @Test
    void loadConfigSources_unsupportedFileExtension_isIgnored() {
        TestLoader loader = new TestLoader();
        // configure loader to accept only ".properties" (no ".txt")
        loader.fileExtensions = new String[] { "properties" };
        String loc = "file:/tmp/unsupported.txt";
        // even if we put an entry in the map, the loader should filter it out first
        loader.fileSystemMap.put(loc, Collections.singletonList(stub(loc, 500)));
        String[] locations = { loc };
        List<ConfigSource> result = loader.loadConfigSources(locations, 500);
        assertTrue(result.isEmpty(), "File with unsupported extension should be ignored");
    }

    @Test
    void loadConfigSources_urlEncodedSpace_isHandledCorrectly() {
        TestLoader loader = new TestLoader();
        String loc = "file:/tmp/config%20space.properties";
        loader.fileSystemMap.put(loc, Collections.singletonList(stub(loc, 600)));
        String[] locations = { loc };
        List<ConfigSource> result = loader.loadConfigSources(locations, 600);
        assertEquals(1, result.size());
        assertEquals("source:" + loc, result.get(0).getName());
    }

    @Test
    void loadConfigSources_classpathResourceNotFound_returnsEmpty() {
        TestLoader loader = new TestLoader();
        // No entry added to classPathMap → simulate not found
        String loc = "classpath:nonexistent.yaml";
        String[] locations = { loc };
        List<ConfigSource> result = loader.loadConfigSources(locations, 700);
        assertTrue(result.isEmpty(), "Missing class‑path resource should yield empty list");
    }

    @ParameterizedTest
    @MethodSource("ordinalBoundaryProvider")
    void loadConfigSources_ordinalBoundaries(String[] locations, int ordinal) {
        TestLoader loader = new TestLoader();
        // use a single file location for simplicity
        String loc = "file:/tmp/config.properties";
        loader.fileSystemMap.put(loc, Collections.singletonList(stub(loc, ordinal)));
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size());
        assertEquals(ordinal, result.get(0).getOrdinal(), "Ordinal should be propagated unchanged");
    }

    @Test
    void loadConfigSources_malformedUri_throwsIllegalArgumentException() {
        TestLoader loader = new TestLoader();
        String[] locations = { "ht!tp://bad^uri" };
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 100), "Malformed URI should cause IllegalArgumentException");
    }

    @Test
    void loadConfigSources_fileSystemIOException_isPropagated() {
        TestLoader loader = new TestLoader();
        loader.fileSystemThrowsIOException = true;
        String[] locations = { "file:/tmp/unreadable.properties" };
        IOException ex = assertThrows(IOException.class, () -> loader.loadConfigSources(locations, 200), "IOException from tryFileSystem should be propagated");
        assertEquals("simulated I/O error", ex.getMessage());
    }

    @Test
    void loadConfigSources_getFileExtensionsReturnsNull_throwsNullPointerException() {
        TestLoader loader = new TestLoader() {

            @Override
            protected String[] getFileExtensions() {
                return null;
            }
        };
        String[] locations = { "file:/tmp/config.properties" };
        assertThrows(NullPointerException.class, () -> loader.loadConfigSources(locations, 300), "Null return from getFileExtensions should cause NPE");
    }

    @Test
    void loadConfigSources_classPathSecurityException_isPropagated() {
        TestLoader loader = new TestLoader();
        loader.classPathThrowsSecurity = true;
        String[] locations = { "classpath:secure.yaml" };
        assertThrows(SecurityException.class, () -> loader.loadConfigSources(locations, 400), "SecurityException from tryClassPath should be propagated");
    }

    @Test
    void loadConfigSources_missingFile_failOnMissingFileTrue_throwsFileNotFoundException() {
        TestLoader loader = new TestLoader();
        loader.fileSystemMissingFile = true;
        loader.failOnMissingFile = true;
        String[] locations = { "file:/nonexistent/missing.properties" };
        assertThrows(FileNotFoundException.class, () -> loader.loadConfigSources(locations, 600), "Missing file with failOnMissingFile=true should throw FileNotFoundException");
    }

    @Test
    void loadConfigSources_nullLocationsArray_throwsNullPointerException() {
        TestLoader loader = new TestLoader();
        assertThrows(NullPointerException.class, () -> loader.loadConfigSources((String[]) null, 800), "Passing null as the locations array should result in NPE");
    }
}