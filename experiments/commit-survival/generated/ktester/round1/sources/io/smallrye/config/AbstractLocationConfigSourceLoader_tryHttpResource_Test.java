package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryHttpResource_Test {

    /**
     * Simple {@link ConfigSource} implementation used as a stub.
     */
//     private static final ConfigSource MAIN_SOURCE = new ConfigSource() {

        @Override
        public String getName() {
            return "main-source";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

//         @Override
//         public Optional<String> getValue(String key) {
//             return Optional.empty();
//         }

//         @Override
//         public Iterator<String> getPropertyNames() {
//             return Collections.emptyIterator();
//         }
    };

    /**
     * Simple concrete implementation used only for testing.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * The ConfigSource that will be returned by {@link #loadConfigSource(java.net.URL, int)}.
         */
        final ConfigSource mockConfigSource = new ConfigSource() {

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        /**
         * Returns the file extensions that are considered valid for this loader.
         */
        @Override
        protected String[] getFileExtensions() {
            // Only ".properties" files are accepted for the purpose of the test.
            return new String[] { "properties" };
        }

        /**
         * Creates a {@link ConfigSource} from the supplied URL.
         * The test implementation simply returns the pre‑created mock.
         */
        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            return mockConfigSource;
        }

        /**
         * Profile handling is not exercised in these tests, therefore we return an empty list.
         */
        @Override
        protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
            return Collections.emptyList();
        }
    }

    /**
     * Base loader that can be configured with extensions, a main source and profile sources.
     */
    private static class ConfigurableLoader extends AbstractLocationConfigSourceLoader {

        private final String[] extensions;

        private final ConfigSource mainSource;

        private final List<ConfigSource> profileSources;

        // if non‑null, loadConfigSource throws it
        private final RuntimeException loadException;

        ConfigurableLoader(String[] extensions, ConfigSource mainSource, List<ConfigSource> profileSources, RuntimeException loadException) {
            this.extensions = extensions;
            this.mainSource = mainSource;
            this.profileSources = profileSources;
            this.loadException = loadException;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            if (loadException != null) {
                throw loadException;
            }
            return mainSource;
        }

        @Override
        protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
            if (profileSources == null) {
                throw new RuntimeException("forced tryProfiles exception");
            }
            return profileSources;
        }
    }

    /**
     * Helper to create a dummy {@link ConfigSource} with a given name.
     */
    private static ConfigSource mockSource(String name) {
        return new ConfigSource() {

            @Override
            public String getName() {
                return name;
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
    }

    private static Stream<Arguments> validExtensionProvider() {
        return Stream.of(// simple .properties (case‑sensitive)
        Arguments.of("http://example.com/application.properties", 100, new String[] { "properties" }, 1, "simple .properties"), // upper‑case extension – case‑insensitive handling
        Arguments.of("http://example.com/CONFIG.PROPERTIES", 50, new String[] { "properties" }, 1, "upper‑case extension"), // multiple dots before extension
        Arguments.of("http://example.com/app.prod.yaml", 60, new String[] { "yaml", "yml" }, 1, "multiple dots"), // query string ignored
        Arguments.of("http://example.com/application.properties?env=dev", 70, new String[] { "properties" }, 1, "query string"), // fragment ignored
        Arguments.of("http://example.com/application.yml#section", 80, new String[] { "yml" }, 1, "fragment"), // unsupported scheme but valid extension
        Arguments.of("ftp://example.com/application.yaml", 100, new String[] { "yaml" }, 1, "unsupported scheme"), // negative ordinal – should be passed through unchanged
        Arguments.of("http://example.com/application.properties", -1, new String[] { "properties" }, 1, "negative ordinal"));
    }

    private static Stream<Arguments> invalidExtensionProvider() {
        return Stream.of(Arguments.of("http://example.com/config.txt", 10, new String[] { "properties" }, "unsupported .txt"), Arguments.of("http://example.com/", 20, new String[] { "properties" }, "no path component (\"/\")"), Arguments.of("http://example.com", 30, new String[] { "properties" }, "null path component"));
    }

    @Test
    void tryHttpResource_withValidExtension_returnsConfigSource() throws Exception {
        // GIVEN
        TestLoader loader = new TestLoader();
        URI uri = new URI("http://example.com/application.properties");
        int ordinal = 100;
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN
        Assertions.assertEquals(1, result.size(), "A valid HTTP resource should produce exactly one ConfigSource");
        Assertions.assertSame(loader.mockConfigSource, result.get(0), "The ConfigSource returned should be the one produced by loadConfigSource");
    }

    @Test
    void tryHttpResource_withInvalidExtension_returnsEmptyList() throws Exception {
        // GIVEN
        TestLoader loader = new TestLoader();
        // .txt is not a supported extension
        URI uri = new URI("http://example.com/application.txt");
        int ordinal = 100;
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN
        Assertions.assertTrue(result.isEmpty(), "An HTTP resource with an unsupported extension should yield an empty ConfigSource list");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validExtensionProvider")
    void tryHttpResource_validExtension_returnsMainSource(String uriStr, int ordinal, String[] extensions, int expectedSize, String description) throws Exception {
        // GIVEN
        ConfigurableLoader loader = new ConfigurableLoader(extensions, MAIN_SOURCE, Collections.emptyList(), null);
        URI uri = new URI(uriStr);
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN
        Assertions.assertEquals(expectedSize, result.size(), "Expected exactly " + expectedSize + " ConfigSource(s) for: " + description);
        if (expectedSize > 0) {
            Assertions.assertSame(MAIN_SOURCE, result.get(0), "The first ConfigSource must be the main source returned by loadConfigSource");
        }
    }

    @Test
    void tryHttpResource_validExtension_withProfilesMerged() throws Exception {
        // GIVEN – .yaml extension, two profile sources
        ConfigurableLoader loader = new ConfigurableLoader(new String[] { "yaml" }, MAIN_SOURCE, List.of(mockSource("profile-1"), mockSource("profile-2")), null);
        URI uri = new URI("http://example.com/application.yaml");
        int ordinal = 200;
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN – main source + two profiles
        Assertions.assertEquals(3, result.size(), "Expected main source plus two profile sources");
        Assertions.assertSame(MAIN_SOURCE, result.get(0), "First element should be the main source");
        Assertions.assertEquals("profile-1", result.get(1).getName());
        Assertions.assertEquals("profile-2", result.get(2).getName());
    }

    @Test
    void tryHttpResource_validExtension_mainSourceNull_profilesOnly() throws Exception {
        // GIVEN – loadConfigSource returns null, two profile sources
        ConfigurableLoader loader = new ConfigurableLoader(new String[] { "yml" }, null, List.of(mockSource("profile-A"), mockSource("profile-B")), null);
        URI uri = new URI("http://example.com/application.yml");
        int ordinal = 300;
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN – only the two profile sources should be present
        Assertions.assertEquals(2, result.size(), "When main source is null, only profile sources should be returned");
        Assertions.assertEquals("profile-A", result.get(0).getName());
        Assertions.assertEquals("profile-B", result.get(1).getName());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidExtensionProvider")
    void tryHttpResource_invalidExtension_returnsEmpty(String uriStr, int ordinal, String[] extensions, String description) throws Exception {
        // GIVEN
        ConfigurableLoader loader = new ConfigurableLoader(extensions, MAIN_SOURCE, Collections.emptyList(), null);
        URI uri = new URI(uriStr);
        // WHEN
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        // THEN
        Assertions.assertTrue(result.isEmpty(), "Expected empty list for invalid extension case: " + description);
    }

    @Test
    void tryHttpResource_emptyExtensionsArray_alwaysInvalid() throws Exception {
        ConfigurableLoader loader = new ConfigurableLoader(new String[0], MAIN_SOURCE, Collections.emptyList(), null);
        URI uri = new URI("http://example.com/application.properties");
        List<ConfigSource> result = loader.tryHttpResource(uri, 110);
        Assertions.assertTrue(result.isEmpty(), "With no supported extensions, any URI should yield an empty list");
    }

    @Test
    void tryHttpResource_nullUri_throwsNullPointerException() {
        ConfigurableLoader loader = new ConfigurableLoader(new String[] { "properties" }, MAIN_SOURCE, Collections.emptyList(), null);
        Executable call = () -> loader.tryHttpResource(null, 100);
        Assertions.assertThrows(NullPointerException.class, call, "Calling tryHttpResource with a null URI must throw NullPointerException");
    }

    @Test
    void tryHttpResource_addConfigSourceThrows_propagatesException() throws Exception {
        // loadConfigSource throws IllegalStateException which should bubble up
        ConfigurableLoader loader = new ConfigurableLoader(new String[] { "properties" }, null, Collections.emptyList(), new IllegalStateException("forced failure"));
        URI uri = new URI("http://example.com/application.properties");
        Executable call = () -> loader.tryHttpResource(uri, 200);
        Assertions.assertThrows(IllegalStateException.class, call, "Exception from loadConfigSource (addConfigSource) must propagate");
    }

    @Test
    void tryHttpResource_tryProfilesThrows_propagatesException() throws Exception {
        // tryProfiles is forced to throw RuntimeException
        ConfigurableLoader loader = new ConfigurableLoader(new String[] { "yaml" }, MAIN_SOURCE, null, null);
        URI uri = new URI("http://example.com/application.yaml");
        Executable call = () -> loader.tryHttpResource(uri, 300);
        Assertions.assertThrows(RuntimeException.class, call, "Exception from tryProfiles must propagate");
    }
}