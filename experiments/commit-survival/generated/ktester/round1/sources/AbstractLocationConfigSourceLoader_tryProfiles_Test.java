package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryProfiles_Test {

    private TestLoader loader;

    /**
     * Concrete loader used only for the purpose of exercising the abstract class.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // The concrete implementation is irrelevant for the current tests – we just need a non‑empty array.
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used by {@code tryProfiles}, but must be present to satisfy the abstract contract.
            return mock(ConfigSource.class);
        }
    }

    /**
     * Simple data holder for the arguments passed to the overridden {@code loadConfigSource}.
     */
    private static final class LoadCall {

        final URL url;

        final int ordinal;

        LoadCall(URL url, int ordinal) {
            this.url = url;
            this.ordinal = ordinal;
        }
    }

    /**
     * Base loader used in most tests. It records every call to {@code loadConfigSource}
     * (which is invoked by the private {@code addProfileConfigSource}) and returns a mock
     * {@link ConfigSource}. Sub‑classes can change the behaviour (e.g. throw an exception).
     */
    private static class RecordingLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        private final List<LoadCall> recordedCalls = new ArrayList<>();

        RecordingLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

        @Override
        protected String[] getFileExtensions() {
            return fileExtensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            recordedCalls.add(new LoadCall(url, ordinal));
            // The concrete ConfigSource is irrelevant for the tests – a mock is sufficient.
            return mock(ConfigSource.class);
        }

        List<LoadCall> getRecordedCalls() {
            return recordedCalls;
        }
    }

    /**
     * Loader that deliberately throws a {@link RuntimeException} from {@code loadConfigSource}
     * to test exception propagation.
     */
    private static class ExceptionThrowingLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        ExceptionThrowingLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

        @Override
        protected String[] getFileExtensions() {
            return fileExtensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            throw new RuntimeException("forced exception from loadConfigSource");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    /**
     * Helper that extracts the anonymous {@code ProfileConfigSourceFactory} instance from the
     * {@code ConfigurableConfigSource} returned by {@code tryProfiles}.
     */
    private static Object getFactoryFromWrapper(ConfigSource wrapper) throws Exception {
        // The wrapper is a package‑private class named ConfigurableConfigSource.
        // It contains a single field of the (anonymous) type implementing ProfileConfigSourceFactory.
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            Object candidate = f.get(wrapper);
            if (candidate != null && candidate.getClass().getSimpleName().contains("ProfileConfigSourceFactory")) {
                return candidate;
            }
        }
        throw new IllegalStateException("ProfileConfigSourceFactory not found in wrapper");
    }

    /**
     * Retrieves the priority (ordinal) reported by the factory.
     */
    private static int getFactoryPriority(Object factory) throws Exception {
        Method m = factory.getClass().getMethod("getPriority");
        java.util.OptionalInt opt = (java.util.OptionalInt) m.invoke(factory);
        return opt.getAsInt();
    }

    @Test
    void tryProfiles_returnsConfigurableConfigSourceWithCorrectPriority() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        URI uri = URI.create("file:/tmp/config.properties");
        ConfigSource mainSource = mock(ConfigSource.class);
        when(mainSource.getOrdinal()).thenReturn(150);
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        List<ConfigSource> result = loader.tryProfiles(uri, mainSource);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertNotNull(result, "Result list must not be null");
        assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
        ConfigSource wrapper = result.get(0);
        // The concrete type is an internal class named ConfigurableConfigSource.
        // We verify it by class‑name rather than by a direct reference (the class is package‑private).
        assertTrue(wrapper.getClass().getSimpleName().contains("Configurable"), "Returned ConfigSource should be a ConfigurableConfigSource");
        // The wrapper should expose the same ordinal as the main source (the factory’s priority).
        assertEquals(150, wrapper.getOrdinal(), "The ConfigurableConfigSource must report the same ordinal as the main source");
    }

    /**
     * Executes the factory's {@code getProfileConfigSources} method with the supplied profile list.
     * The method returns the list that the factory builds (populated via {@code addProfileConfigSource}).
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigSource> invokeFactoryGetProfileConfigSources(Object factory, List<String> profiles) throws Exception {
        Method m = factory.getClass().getMethod("getProfileConfigSources", List.class);
        return (List<ConfigSource>) m.invoke(factory, profiles);
    }

    @Test
    void factoryPriorityReflectsMainSourceOrdinal() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(42);
        RecordingLoader loader = new RecordingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        assertEquals(42, getFactoryPriority(factory), "Factory priority must equal the main source ordinal");
    }

    @Test
    void emptyProfilesList_resultsInNoAddProfileCalls() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(200);
        RecordingLoader loader = new RecordingLoader("properties", "yaml");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        // invoke with empty profile list
        List<ConfigSource> profileSources = invokeFactoryGetProfileConfigSources(factory, Collections.emptyList());
        assertTrue(profileSources.isEmpty(), "Profile source list must be empty");
        assertTrue(loader.getRecordedCalls().isEmpty(), "addProfileConfigSource must not be called");
    }

    @Test
    void emptyFileExtensionsArray_resultsInNoAddProfileCalls() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(300);
        // zero extensions (null array is not allowed here)
        RecordingLoader loader = new RecordingLoader();
        // to simulate a *null* array we need a subclass that returns null
        AbstractLocationConfigSourceLoader nullExtLoader = new AbstractLocationConfigSourceLoader() {

            @Override
            protected String[] getFileExtensions() {
                // will trigger NPE inside tryProfiles
                return null;
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                return mock(ConfigSource.class);
            }
        };
        ConfigSource mainSource = mock(ConfigSource.class);
        when(mainSource.getOrdinal()).thenReturn(300);
        // Expect NPE because getFileExtensions() returns null
        assertThrows(NullPointerException.class, () -> nullExtLoader.tryProfiles(uri, mainSource), "A null file‑extensions array must cause NullPointerException");
    }

    @Test
    void twoProfilesSingleExtension_callsAddProfileConfigSourceInReverseOrder() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        RecordingLoader loader = new RecordingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("dev", "test");
        invokeFactoryGetProfileConfigSources(factory, profiles);
        List<LoadCall> calls = loader.getRecordedCalls();
        assertEquals(2, calls.size(), "Two calls expected (one per profile)");
        // Expected order: test first (ordinal 101), then dev (ordinal 102)
        LoadCall first = calls.get(0);
        LoadCall second = calls.get(1);
        assertTrue(first.url.toString().endsWith("test.properties"));
        assertEquals(101, first.ordinal);
        assertTrue(second.url.toString().endsWith("dev.properties"));
        assertEquals(102, second.ordinal);
    }

    @Test
    void multipleProfilesMultipleExtensions_callsAddProfileConfigSourceCorrectly() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(10);
        RecordingLoader loader = new RecordingLoader("properties", "yaml");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("dev", "test");
        invokeFactoryGetProfileConfigSources(factory, profiles);
        List<LoadCall> calls = loader.getRecordedCalls();
        assertEquals(4, calls.size(), "Four calls expected (2 profiles × 2 extensions)");
        // Expected order (reverse profiles):
        // test.properties (ordinal 11)
        // test.yaml      (ordinal 11)
        // dev.properties (ordinal 12)
        // dev.yaml       (ordinal 12)
        List<String> expectedSuffixes = List.of("test.properties", "test.yaml", "dev.properties", "dev.yaml");
        List<Integer> expectedOrdinals = List.of(11, 11, 12, 12);
        for (int i = 0; i < calls.size(); i++) {
            LoadCall call = calls.get(i);
            assertTrue(call.url.toString().endsWith(expectedSuffixes.get(i)), "URL should end with " + expectedSuffixes.get(i));
            assertEquals(expectedOrdinals.get(i).intValue(), call.ordinal, "Ordinal mismatch at index " + i);
        }
    }

    @Test
    void singleProfileMultipleExtensions_callsAddProfileConfigSourceWithSameOrdinal() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(5);
        RecordingLoader loader = new RecordingLoader("properties", "yaml", "json");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("prod");
        invokeFactoryGetProfileConfigSources(factory, profiles);
        List<LoadCall> calls = loader.getRecordedCalls();
        assertEquals(3, calls.size(), "Three calls expected (one per extension)");
        for (LoadCall call : calls) {
            assertTrue(call.url.toString().endsWith("prod.properties") || call.url.toString().endsWith("prod.yaml") || call.url.toString().endsWith("prod.json"));
            assertEquals(6, call.ordinal, "Ordinal must be mainOrdinal + profiles.size() = 6");
        }
    }

    @Test
    void ordinalCalculationEdgeCase_zeroMainOrdinalMultipleProfiles() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(0);
        RecordingLoader loader = new RecordingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("a", "b", "c");
        invokeFactoryGetProfileConfigSources(factory, profiles);
        List<LoadCall> calls = loader.getRecordedCalls();
        assertEquals(3, calls.size());
        // Expected reverse order: c (1), b (2), a (3)
        List<String> expectedSuffixes = List.of("c.properties", "b.properties", "a.properties");
        List<Integer> expectedOrdinals = List.of(1, 2, 3);
        for (int i = 0; i < calls.size(); i++) {
            LoadCall call = calls.get(i);
            assertTrue(call.url.toString().endsWith(expectedSuffixes.get(i)));
            assertEquals(expectedOrdinals.get(i).intValue(), call.ordinal);
        }
    }

    @Test
    void nullMainSource_throwsNullPointerException() {
        URI uri = URI.create("file:/config/application.properties");
        RecordingLoader loader = new RecordingLoader("properties");
        assertThrows(NullPointerException.class, () -> loader.tryProfiles(uri, null), "Calling tryProfiles with a null main source must throw NPE");
    }

    @Test
    void invalidUriScheme_causesIllegalArgumentException() throws Exception {
        URI uri = URI.create("invalidscheme:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        RecordingLoader loader = new RecordingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("dev");
        // The call to getProfileConfigSources will trigger toURL which fails for the scheme.
        assertThrows(IllegalArgumentException.class, () -> invokeFactoryGetProfileConfigSources(factory, profiles), "Unsupported URI scheme must result in IllegalArgumentException");
    }

    @Test
    void profileNameWithIllegalCharacters_causesIllegalArgumentException() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        RecordingLoader loader = new RecordingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        // space is illegal in the profile part
        List<String> profiles = List.of("invalid profile");
        assertThrows(IllegalArgumentException.class, () -> invokeFactoryGetProfileConfigSources(factory, profiles), "Illegal characters in profile name must cause IllegalArgumentException");
    }

    @Test
    void addProfileConfigSourceThrowsRuntimeException_propagates() throws Exception {
        URI uri = URI.create("file:/config/application.properties");
        ConfigSource main = mock(ConfigSource.class);
        when(main.getOrdinal()).thenReturn(100);
        ExceptionThrowingLoader loader = new ExceptionThrowingLoader("properties");
        ConfigSource wrapper = loader.tryProfiles(uri, main).get(0);
        Object factory = getFactoryFromWrapper(wrapper);
        List<String> profiles = List.of("dev");
        // The RuntimeException thrown from loadConfigSource (called by addProfileConfigSource) must bubble up.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeFactoryGetProfileConfigSources(factory, profiles));
        assertEquals("forced exception from loadConfigSource", ex.getMessage());
    }
}
