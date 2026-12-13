package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryProfiles_Test {

    private TestLoader loader;

    /**
     * Minimal concrete loader used in most tests.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        TestLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

        @Override
        protected String[] getFileExtensions() {
            return fileExtensions;
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Return a simple mock ConfigSource – the actual loading logic is irrelevant.
            ConfigSource cs = mock(ConfigSource.class);
            when(cs.getOrdinal()).thenReturn(ordinal);
            return cs;
        }
    }

    /**
     * Loader that throws a runtime exception from {@code loadConfigSource}.
     */
    static class ThrowingLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        ThrowingLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

        @Override
        protected String[] getFileExtensions() {
            return fileExtensions;
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            throw new IllegalStateException("simulated failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    /**
     * Extracts the {@link ProfileConfigSourceFactory} instance that is stored inside
     * the {@link ConfigurableConfigSource} returned by {@code tryProfiles}.
     */
    private static Object extractFactory(ConfigSource configurable) throws Exception {
        for (Field f : configurable.getClass().getDeclaredFields()) {
            if (ProfileConfigSourceFactory.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f.get(configurable);
            }
        }
        fail("ProfileConfigSourceFactory not found inside ConfigurableConfigSource");
        // unreachable
        return null;
    }

    /**
     * Calls {@code getPriority} on the supplied factory.
     */
    private static OptionalInt invokePriority(Object factory) throws Exception {
        Method method = factory.getClass().getMethod("getPriority");
        return (OptionalInt) method.invoke(factory);
    }

    /**
     * Verifies that {@code tryProfiles} returns a single {@link ConfigurableConfigSource}
     * and that the {@link ProfileConfigSourceFactory} created inside it reports the
     * correct priority (the ordinal of the supplied {@code mainSource}).
     */
    @Test
    void testTryProfilesReturnsConfigurableConfigSourceWithCorrectPriority() throws Exception {
        // ----- given ---------------------------------------------------------
        ConfigSource mainSource = mock(ConfigSource.class);
        when(mainSource.getOrdinal()).thenReturn(200);
        URI uri = new URI("file:/tmp/application.properties");
        // ----- when ----------------------------------------------------------
        List<ConfigSource> result = loader.tryProfiles(uri, mainSource);
        // ----- then ----------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "tryProfiles should return exactly one ConfigSource");
        ConfigSource configurable = result.get(0);
        assertNotNull(configurable, "Configurable ConfigSource must not be null");
        // The ConfigurableConfigSource holds an anonymous ProfileConfigSourceFactory.
        // We obtain it via reflection because the field is package‑private / private.
        Object factory = null;
        for (java.lang.reflect.Field f : configurable.getClass().getDeclaredFields()) {
            if (ProfileConfigSourceFactory.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                factory = f.get(configurable);
                break;
            }
        }
        assertNotNull(factory, "ProfileConfigSourceFactory should be present inside ConfigurableConfigSource");
        // Invoke getPriority() on the factory and verify it matches the main source ordinal.
        java.lang.reflect.Method getPriority = factory.getClass().getMethod("getPriority");
        Object optionalIntObj = getPriority.invoke(factory);
        assertTrue(optionalIntObj instanceof OptionalInt, "getPriority must return OptionalInt");
        OptionalInt optionalInt = (OptionalInt) optionalIntObj;
        assertTrue(optionalInt.isPresent(), "Priority should be present");
        assertEquals(200, optionalInt.getAsInt(), "Priority reported by the factory must equal the main source ordinal");
    }

    /**
     * Calls {@code getProfileConfigSources} on the supplied factory with the given profiles.
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigSource> invokeFactory(Object factory, List<String> profiles) throws Exception {
        Method method = factory.getClass().getMethod("getProfileConfigSources", List.class);
        return (List<ConfigSource>) method.invoke(factory, profiles);
    }

    /**
     * Verifies that the {@link ProfileConfigSourceFactory} reports the same priority
     * as the ordinal of the supplied main source.
     */
    @Test
    void testFactoryPriorityEqualsMainSourceOrdinal() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(777);
        URI uri = new URI("file:/tmp/app.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> result = loader.tryProfiles(uri, main);
        assertEquals(1, result.size());
        Object factory = extractFactory(result.get(0));
        OptionalInt priority = invokePriority(factory);
        assertTrue(priority.isPresent());
        assertEquals(777, priority.getAsInt());
    }

    /**
     * Empty profiles list – the factory must return an empty list and never invoke
     * {@code addProfileConfigSource}.
     */
    @Test
    void testEmptyProfilesList() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, Collections.emptyList());
        assertEquals(0, profileSources.size(), "When profiles list is empty the factory should produce no profile config sources");
    }

    /**
     * Single profile with a single file extension.
     */
    @Test
    void testSingleProfileSingleExtension() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(200);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev"));
        assertEquals(1, profileSources.size(), "Exactly one profile config source expected");
        ConfigSource cs = profileSources.get(0);
        assertEquals(201, cs.getOrdinal(), "Ordinal must be mainOrdinal + profilesCount (200 + 1)");
    }

    /**
     * Multiple profiles and multiple extensions – verifies reverse iteration and ordinal calculation.
     */
    @Test
    void testMultipleProfilesMultipleExtensions() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(50);
        URI uri = new URI("file:///config/application.yaml");
        // two extensions: .properties and .yaml (the loader returns them exactly as given)
        TestLoader loader = new TestLoader("properties", "yaml");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("test", "prod"));
        // expected 2 profiles * 2 extensions = 4 sources
        assertEquals(4, profileSources.size(), "Four profile config sources expected");
        // Capture the ordinals to verify the calculation order
        List<Integer> ordinals = new ArrayList<>();
        for (ConfigSource cs : profileSources) {
            ordinals.add(cs.getOrdinal());
        }
        // reverse order: prod first (i=1) -> ordinal = (50+2)-1 = 51, then test (i=0) -> 52
        // but because we have two extensions per profile, both share the same ordinal per profile
        // order produced by the loops
        List<Integer> expected = List.of(52, 52, 51, 51);
        assertEquals(expected, ordinals, "Ordinals must follow reverse‑profile iteration with (main+profilesCount)-i");
    }

    /**
     * No file extensions – the factory must not create any profile config sources.
     */
    @Test
    void testNoFileExtensions() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        URI uri = new URI("file:///config/application.properties");
        // empty array
        TestLoader loader = new TestLoader();
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev", "prod"));
        assertEquals(0, profileSources.size(), "When file extensions array is empty no profile config sources should be produced");
    }

    /**
     * Duplicate profile names – each occurrence is processed independently.
     */
    @Test
    void testDuplicateProfiles() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(150);
        URI uri = new URI("file:///config/application.yaml");
        TestLoader loader = new TestLoader("yaml");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev", "dev"));
        assertEquals(2, profileSources.size(), "Two profile config sources expected for duplicate profiles");
        // ordinals: (150+2)-1 = 151 for first (reverse) dev, then (150+2)-0 = 152 for second
        assertEquals(151, profileSources.get(0).getOrdinal());
        assertEquals(152, profileSources.get(1).getOrdinal());
    }

    /**
     * Profile name containing special characters (e.g., hyphen) must be kept intact.
     * We only verify that a config source is produced; the URI handling is internal.
     */
    @Test
    void testProfileNameWithSpecialCharacters() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(300);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("staging-env"));
        assertEquals(1, profileSources.size());
        assertEquals(301, profileSources.get(0).getOrdinal());
    }

    /**
     * Main source ordinal zero – verifies ordinal calculation still works.
     */
    @Test
    void testMainSourceOrdinalZero() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(0);
        URI uri = new URI("file:///config/application.yaml");
        TestLoader loader = new TestLoader("yaml");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("test", "prod"));
        assertEquals(2, profileSources.size());
        // profilesCount = 2; reverse order: prod -> (0+2)-1 = 1, test -> (0+2)-0 = 2
        assertEquals(1, profileSources.get(0).getOrdinal());
        assertEquals(2, profileSources.get(1).getOrdinal());
    }

    /**
     * Negative main source ordinal – both priority and profile ordinals must reflect the negative value.
     */
    @Test
    void testNegativeMainSourceOrdinal() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(-10);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        // Verify priority
        OptionalInt priority = invokePriority(factory);
        assertTrue(priority.isPresent());
        assertEquals(-10, priority.getAsInt());
        // Verify profile ordinals
        List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev"));
        assertEquals(1, profileSources.size());
        assertEquals(-9, profileSources.get(0).getOrdinal(), "Ordinal should be (-10 + 1) - 0 = -9");
    }

    /**
     * Null URI – the factory should throw {@link NullPointerException} before any profile processing.
     */
    @Test
    void testNullUriHandling() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(null, main);
        Object factory = extractFactory(wrapper.get(0));
        assertThrows(NullPointerException.class, () -> invokeFactory(factory, List.of("dev")), "Null URI must cause NullPointerException");
    }

    /**
     * Null main source – accessing its ordinal should raise {@link NullPointerException}.
     */
    @Test
    void testNullMainSourceHandling() throws Exception {
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        assertThrows(NullPointerException.class, () -> loader.tryProfiles(uri, null), "Passing a null mainSource should cause NullPointerException");
    }

    /**
     * getFileExtensions returns {@code null} – iterating over it must cause {@link NullPointerException}.
     */
    @Test
    void testNullFileExtensions() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        URI uri = new URI("file:///config/application.properties");
        // Loader that returns null for extensions
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {

            @Override
            protected String[] getFileExtensions() {
                return null;
            }

            @Override
            protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
                ConfigSource cs = mock(ConfigSource.class);
                when(cs.getOrdinal()).thenReturn(ordinal);
                return cs;
            }
        };
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        assertThrows(NullPointerException.class, () -> invokeFactory(factory, List.of("dev")), "Null file extensions array must cause NullPointerException");
    }

    /**
     * Null element inside the profiles list – should result in {@link NullPointerException}
     * when {@code addProfileName} receives a null profile.
     */
    @Test
    void testNullProfileElement() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(200);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        assertThrows(NullPointerException.class, () -> invokeFactory(factory, Arrays.asList((String) null)), "Null profile element must cause NullPointerException");
    }

    /**
     * Illegal profile name (contains a space) – {@code addProfileName} should throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testIllegalProfileNameCausingUriSyntaxError() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(300);
        URI uri = new URI("file:///config/application.properties");
        TestLoader loader = new TestLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        assertThrows(IllegalArgumentException.class, () -> invokeFactory(factory, List.of("invalid profile")), "Profile name with illegal characters must cause IllegalArgumentException");
    }

    /**
     * If a subclass throws an exception from {@code loadConfigSource},
     * the exception must propagate out of {@code getProfileConfigSources}.
     */
    @Test
    void testAddProfileConfigSourceRuntimeExceptionPropagation() throws Exception {
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(400);
        URI uri = new URI("file:///config/application.properties");
        ThrowingLoader loader = new ThrowingLoader("properties");
        List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
        Object factory = extractFactory(wrapper.get(0));
        assertThrows(IllegalStateException.class, () -> invokeFactory(factory, List.of("dev")), "Exception from loadConfigSource must propagate as IllegalStateException");
    }
}
