package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.net.URI;
import java.net.URL;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_3_Test {

    /**
     * The concrete loader used for the tests.
     */
    private TestLoader loader;

    /**
     * Mocked dependencies.
     */
    @Mock
    private ClassLoader mockClassLoader;

    @Mock
    private ConfigSource mockConfigSource;

    /**
     * A simple concrete implementation of the abstract class that records the arguments
     *  passed to {@code loadConfigSources(String[],int,ClassLoader)} and returns a
     *  deterministic list.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Captured arguments for verification in the test.
         */
        String[] capturedLocations;

        int capturedOrdinal;

        ClassLoader capturedClassLoader;

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not used in these tests – return null to satisfy the signature.
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.emptyList();
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            // Record the parameters so the test can assert on them.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            this.capturedClassLoader = classLoader;
            // Return a single‑element list containing a dummy ConfigSource.
            return Collections.singletonList(mock(ConfigSource.class));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test so we can verify interactions.
        loader = spy(new TestLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the garbage collector in long test suites.
        loader = null;
    }

    private static Stream<Arguments> nullLocationProvider() {
        return Stream.of(// case 1 – both classLoader and ordinal default
        Arguments.of(null, 100, null), // case 2 – custom class loader and ordinal 0
        Arguments.of(null, 0, mock(ClassLoader.class)));
    }

    private static Stream<Arguments> nonNullLocationProvider() {
        return Stream.of(// regular non‑null location
        Arguments.of("config.properties", 200, null), // empty string location
        Arguments.of("", 42, mock(ClassLoader.class)), // negative ordinal
        Arguments.of("file:/tmp/app.conf", -1, mock(ClassLoader.class)), // whitespace‑only location
        Arguments.of("   ", 0, null));
    }

    @Test
    void loadConfigSources_withNullLocation_delegatesWithNullArray() {
        // GIVEN
        String location = null;
        int ordinal = 100;
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, mockClassLoader);
        // THEN
        // Verify that the protected overload received a null array.
        assertNull(((TestLoader) loader).capturedLocations, "Expected capturedLocations to be null when input location is null");
        assertEquals(ordinal, ((TestLoader) loader).capturedOrdinal, "Ordinal should be passed unchanged");
        assertSame(mockClassLoader, ((TestLoader) loader).capturedClassLoader, "ClassLoader should be passed unchanged");
        // The method returns the list produced by the overridden overload.
        assertNotNull(result, "Resulting list must not be null");
        assertEquals(1, result.size(), "Resulting list should contain exactly one ConfigSource");
    }

    @Test
    void loadConfigSources_withNonNullLocation_delegatesWithSingleElementArray() {
        // GIVEN
        String location = "classpath:/my-config.properties";
        int ordinal = 200;
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, mockClassLoader);
        // THEN
        // Verify that the protected overload received an array containing the supplied location.
        String[] captured = ((TestLoader) loader).capturedLocations;
        assertNotNull(captured, "Captured locations array must not be null");
        assertEquals(1, captured.length, "Captured array should contain exactly one element");
        assertEquals(location, captured[0], "Captured location should match the supplied argument");
        assertEquals(ordinal, ((TestLoader) loader).capturedOrdinal, "Ordinal should be passed unchanged");
        assertSame(mockClassLoader, ((TestLoader) loader).capturedClassLoader, "ClassLoader should be passed unchanged");
        // Verify the returned list is the one produced by the overridden overload.
        assertNotNull(result, "Resulting list must not be null");
        assertEquals(1, result.size(), "Resulting list should contain exactly one ConfigSource");
    }

    /**
     * Null‑location branch – the three‑argument overload must receive a {@code null}
     * {@code String[]} and the ordinal / class loader must be forwarded unchanged.
     */
    @ParameterizedTest(name = "[{index}] location=null, ordinal={1}, classLoader={2}")
    @MethodSource("nullLocationProvider")
    void loadConfigSources_nullLocation(String location, int ordinal, ClassLoader classLoader) {
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, classLoader);
        // THEN – verify delegation
        assertNull(((TestLoader) loader).capturedLocations, "Captured locations should be null when input location is null");
        assertEquals(ordinal, ((TestLoader) loader).capturedOrdinal, "Ordinal must be forwarded unchanged");
        assertSame(classLoader, ((TestLoader) loader).capturedClassLoader, "ClassLoader must be forwarded unchanged");
        // The method returns exactly what the overridden overload produced.
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "Result list should contain exactly one ConfigSource");
    }

    /**
     * Non‑null location branch – the location must be wrapped into a single‑element array.
     * Various edge‑cases (empty string, whitespace, negative ordinal) are exercised.
     */
    @ParameterizedTest(name = "[{index}] location=\"{0}\", ordinal={1}, classLoader={2}")
    @MethodSource("nonNullLocationProvider")
    void loadConfigSources_nonNullLocation(String location, int ordinal, ClassLoader classLoader) {
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, classLoader);
        // THEN – verify delegation
        String[] captured = ((TestLoader) loader).capturedLocations;
        assertNotNull(captured, "Captured locations array must not be null");
        assertEquals(1, captured.length, "Captured array should contain exactly one element");
        assertEquals(location, captured[0], "Captured location must match the supplied argument");
        assertEquals(ordinal, ((TestLoader) loader).capturedOrdinal, "Ordinal must be forwarded unchanged");
        assertSame(classLoader, ((TestLoader) loader).capturedClassLoader, "ClassLoader must be forwarded unchanged");
        // Verify the returned list is the one produced by the overridden overload.
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "Result list should contain exactly one ConfigSource");
    }

    @Test
    void loadConfigSources_exceptionPropagation() {
        // GIVEN – stub the three‑argument overload to throw a runtime exception
        doThrow(new IllegalStateException("failed")).when(loader).loadConfigSources(any(String[].class), anyInt(), any(ClassLoader.class));
        // WHEN / THEN – the exception must propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> loader.loadConfigSources("config.yml", 10, null), "Exception from the delegated overload should propagate");
        assertEquals("failed", ex.getMessage());
    }

    @Test
    void loadConfigSources_nullReturnIsPreserved() {
        // GIVEN – stub the three‑argument overload to return null
        doReturn(null).when(loader).loadConfigSources(any(String[].class), anyInt(), any(ClassLoader.class));
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources("any", 5, mockClassLoader);
        // THEN – the null result must be returned unchanged
        assertNull(result, "Method should return null when delegated overload returns null");
    }

    @Test
    void loadConfigSources_extremeOrdinalValues_max() {
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources("extreme", Integer.MAX_VALUE, null);
        // THEN – verify the ordinal is passed unchanged
        assertEquals(Integer.MAX_VALUE, ((TestLoader) loader).capturedOrdinal, "Maximum int ordinal must be forwarded unchanged");
        assertNotNull(result, "Result must not be null");
    }

    @Test
    void loadConfigSources_extremeOrdinalValues_min() {
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources("extreme", Integer.MIN_VALUE, null);
        // THEN – verify the ordinal is passed unchanged
        assertEquals(Integer.MIN_VALUE, ((TestLoader) loader).capturedOrdinal, "Minimum int ordinal must be forwarded unchanged");
        assertNotNull(result, "Result must not be null");
    }
}
