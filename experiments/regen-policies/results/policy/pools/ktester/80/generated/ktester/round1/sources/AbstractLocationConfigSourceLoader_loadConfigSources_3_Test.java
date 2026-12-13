package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.net.URLClassLoader;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_3_Test {

    /**
     * Instance of the concrete test loader used in every test.
     */
    private TestLoader loader;

    /**
     * A dummy ConfigSource that will be returned by the overridden loader methods.
     */
    private ConfigSource dummyConfigSource;

    /**
     * Minimal concrete subclass that overrides only the abstract members and the
     * {@code loadConfigSources(String[], int, ClassLoader)} method so that we can
     * observe the delegation performed by the three‑argument overload.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * The list that will be returned by the overridden array‑version method.
         */
        final List<ConfigSource> predefinedResult;

        /**
         * Captured arguments for verification in the test.
         */
        String[] capturedLocations;

        int capturedOrdinal;

        ClassLoader capturedClassLoader;

        TestLoader(ConfigSource dummy) {
            // The predefined list contains the dummy ConfigSource supplied by the test.
            this.predefinedResult = Collections.singletonList(dummy);
        }

        /**
         * Public wrapper that simply calls the protected three‑argument method.
         */
        List<ConfigSource> invokeLoad(String location, int ordinal, ClassLoader cl) {
            return super.loadConfigSources(location, ordinal, cl);
        }

        // -------------------------------------------------------------------
        // Abstract members – provide trivial implementations sufficient for the test
        // -------------------------------------------------------------------
        @Override
        protected String[] getFileExtensions() {
            // Not used in this particular test scenario.
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used because we stub the array‑version directly.
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected boolean failOnMissingFile() {
            // Default behaviour – irrelevant for the delegation test.
            return false;
        }

        // -------------------------------------------------------------------
        // Overridden array‑version to capture parameters and return a known list
        // -------------------------------------------------------------------
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            this.capturedClassLoader = classLoader;
            return predefinedResult;
        }
        // The remaining protected methods are left with the default implementation
        // from AbstractLocationConfigSourceLoader; they are not exercised here.
    }

    @BeforeEach
    void setupBeforeEach() {
        dummyConfigSource = org.mockito.Mockito.mock(ConfigSource.class);
        loader = new TestLoader(dummyConfigSource);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required but keeps the pattern consistent.
        loader = null;
        dummyConfigSource = null;
    }

    static Stream<Arguments> nonNullLocationProvider() {
        return Stream.of(Arguments.of("app.properties", 200, Thread.currentThread().getContextClassLoader(), new String[] { "app.properties" }), Arguments.of("config.yaml", 0, null, new String[] { "config.yaml" }));
    }

    static Stream<Arguments> nullLocationProvider() {
        return Stream.of(Arguments.of(null, 150, Thread.currentThread().getContextClassLoader(), null), Arguments.of(null, -1, null, null));
    }

    static Stream<Arguments> emptyLocationProvider() {
        return Stream.of(Arguments.of("", 100, Thread.currentThread().getContextClassLoader(), new String[] { "" }), Arguments.of("", -10, null, new String[] { "" }));
    }

    static Stream<Arguments> whitespaceLocationProvider() {
        return Stream.of(Arguments.of("   ", 0, Thread.currentThread().getContextClassLoader(), new String[] { "   " }));
    }

    static Stream<Arguments> extremeOrdinalProvider() {
        return Stream.of(Arguments.of("config.properties", Integer.MAX_VALUE, null, new String[] { "config.properties" }), Arguments.of("config.properties", Integer.MIN_VALUE, Thread.currentThread().getContextClassLoader(), new String[] { "config.properties" }));
    }

    static Stream<Arguments> customClassLoaderProvider() {
        ClassLoader custom = new URLClassLoader(new URL[0], null);
        return Stream.of(Arguments.of("custom.yml", 50, custom, new String[] { "custom.yml" }));
    }

    /**
     * Verifies that {@code loadConfigSources(String, int, ClassLoader)} correctly forwards the
     * call to {@code loadConfigSources(String[], int, ClassLoader)} and returns the list
     * produced by the latter.
     */
    @Test
    void shouldDelegateToArrayVersionAndReturnResult() {
        // given
        String location = "test-location.properties";
        int ordinal = 42;
        ClassLoader classLoader = getClass().getClassLoader();
        // when
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, classLoader);
        // then
        assertSame(loader.predefinedResult, result, "The result must be exactly the list returned by the overridden array‑version method.");
        assertArrayEquals(new String[] { location }, loader.capturedLocations, "The location array passed to the array‑version must contain the single supplied location.");
        assertEquals(ordinal, loader.capturedOrdinal, "The ordinal passed to the array‑version must be unchanged.");
        assertSame(classLoader, loader.capturedClassLoader, "The ClassLoader must be forwarded unchanged.");
    }

    @ParameterizedTest(name = "[{index}] location={0}, ordinal={1}, classLoader={2}")
    @MethodSource("nonNullLocationProvider")
    @DisplayName("Location non‑null – normal delegation")
    void shouldDelegateNonNullLocation(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertArrayEquals(expectedArray, loader.capturedLocations);
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }

    @ParameterizedTest(name = "[{index}] location=null, ordinal={1}, classLoader={2}")
    @MethodSource("nullLocationProvider")
    @DisplayName("Location null – forward null array")
    void shouldDelegateNullLocation(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertNull(loader.capturedLocations, "When location is null the captured array must be null.");
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }

    @ParameterizedTest(name = "[{index}] empty location, ordinal={1}, classLoader={2}")
    @MethodSource("emptyLocationProvider")
    @DisplayName("Empty location string – treated as non‑null")
    void shouldDelegateEmptyLocation(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertArrayEquals(expectedArray, loader.capturedLocations);
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }

    @ParameterizedTest(name = "[{index}] whitespace location, ordinal={1}, classLoader={2}")
    @MethodSource("whitespaceLocationProvider")
    @DisplayName("Whitespace‑only location string – non‑null handling")
    void shouldDelegateWhitespaceLocation(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertArrayEquals(expectedArray, loader.capturedLocations);
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }

    @ParameterizedTest(name = "[{index}] extreme ordinal, location={0}, classLoader={2}")
    @MethodSource("extremeOrdinalProvider")
    @DisplayName("Extreme ordinal values")
    void shouldDelegateExtremeOrdinal(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertArrayEquals(expectedArray, loader.capturedLocations);
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }

    @ParameterizedTest(name = "[{index}] custom classloader, location={0}, ordinal={1}")
    @MethodSource("customClassLoaderProvider")
    @DisplayName("Custom ClassLoader instance")
    void shouldDelegateCustomClassLoader(String location, int ordinal, ClassLoader cl, String[] expectedArray) {
        List<ConfigSource> result = loader.invokeLoad(location, ordinal, cl);
        assertSame(loader.predefinedResult, result);
        assertArrayEquals(expectedArray, loader.capturedLocations);
        assertEquals(ordinal, loader.capturedOrdinal);
        assertSame(cl, loader.capturedClassLoader);
    }
}
