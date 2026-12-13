package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import java.net.URL;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_getConfigSources_Test {

    /**
     * The factory under test – a concrete subclass of the abstract class.
     */
    private TestFactory factory;

    /**
     * Mocked {@link ConfigSourceContext} supplied to the method under test.
     */
    @Mock
    private ConfigSourceContext mockContext;

    /**
     * Mocked {@link ConfigValue} returned by the context.
     */
    @Mock
    private ConfigValue mockValue;

    /**
     * Concrete subclass that records arguments passed to {@code loadConfigSources}
     * and optionally throws an exception to test propagation semantics.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        /**
         * Captured locations array passed to {@code loadConfigSources}.
         */
        String[] capturedLocations;

        /**
         * Captured ordinal passed to {@code loadConfigSources}.
         */
        // sentinel value – cannot be {@code null}
        int capturedOrdinal = -1;

        /**
         * When true, {@code loadConfigSources} will throw {@link #exceptionToThrow}.
         */
        boolean throwOnLoad = false;

        /**
         * Exception to be thrown when {@code throwOnLoad} is true.
         */
        RuntimeException exceptionToThrow = new RuntimeException("loadConfigSources failure");

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        /**
         * The original abstract class also defines a {@code loadConfigSource(URL,int)} method.
         * For the purposes of these tests it can simply return a mock {@link ConfigSource}.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not exercised by the current test suite – return a mock.
            return mock(ConfigSource.class);
        }

        /**
         * Records the arguments and either returns a deterministic list or throws
         * the configured exception.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            if (throwOnLoad) {
                throw exceptionToThrow;
            }
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a deterministic non‑empty list.
            return Collections.singletonList(mock(ConfigSource.class));
        }

        /**
         * Required abstract method from {@link AbstractLocationConfigSourceLoader}.
         * For the test we do not need any specific file extensions, so we return an empty array.
         */
        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestFactory();
        // Reset the captured arguments before each test.
        factory.capturedLocations = null;
        factory.capturedOrdinal = -1;
    }

    /**
     * When the configuration property {@code SMALLRYE_CONFIG_LOCATIONS} is not present
     * (i.e. {@code ConfigValue#getValue()} returns {@code null}), the factory must return
     * an empty {@link Iterable}.
     */
    @Test
    void getConfigSources_whenLocationPropertyIsMissing_returnsEmptyIterable() {
        // given
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(null);
        // when
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(Collections.emptyList(), result, "Expected an empty iterable when no locations are configured");
        // loadConfigSources must not have been called
        assertNull(factory.capturedLocations, "loadConfigSources should not be invoked");
    }

    /**
     * When a non‑null configuration value is supplied, the factory must convert the CSV
     * string into a {@code String[]} and delegate to {@code loadConfigSources}.
     */
    @Test
    void getConfigSources_whenLocationPropertyIsPresent_delegatesToLoadConfigSources() {
        // given
        String csv = "file:/tmp/one.properties,file:/tmp/two.properties";
        int expectedOrdinal = 123;
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(expectedOrdinal);
        // when
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // then
        // Verify that the factory delegated to loadConfigSources with the correctly split array.
        assertNotNull(factory.capturedLocations, "loadConfigSources should have been called");
        assertArrayEquals(new String[] { "file:/tmp/one.properties", "file:/tmp/two.properties" }, factory.capturedLocations, "The CSV string must be split into a String[]");
        assertEquals(expectedOrdinal, factory.capturedOrdinal, "Ordinal must be passed through unchanged");
        // The concrete implementation returns a predefined list – verify that the same list is returned.
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        assertEquals(expected, result, "Result should be the iterable returned by loadConfigSources");
    }

    @Test
    void getConfigSources_whenValueIsEmptyString_callsLoadWithEmptyArray() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn("");
        when(mockValue.getConfigSourceOrdinal()).thenReturn(100);
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        assertNotNull(factory.capturedLocations);
        assertEquals(0, factory.capturedLocations.length, "Empty string should yield an empty array");
        assertEquals(100, factory.capturedOrdinal);
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        assertEquals(expected, result);
    }

    @Test
    void getConfigSources_whitespaceIsTrimmed() {
        String csv = "  classpath:app.properties ,  file:/tmp/config.yaml  ";
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(250);
        factory.getConfigSources(mockContext);
        assertArrayEquals(new String[] { "classpath:app.properties", "file:/tmp/config.yaml" }, factory.capturedLocations);
        assertEquals(250, factory.capturedOrdinal);
    }

    @Test
    void getConfigSources_trailingCommaProducesEmptyElement() {
        String csv = "classpath:app.properties,";
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(300);
        factory.getConfigSources(mockContext);
        assertArrayEquals(new String[] { "classpath:app.properties", "" }, factory.capturedLocations);
        assertEquals(300, factory.capturedOrdinal);
    }

    @Test
    void getConfigSources_duplicateLocationsArePreserved() {
        String csv = "classpath:app.properties,classpath:app.properties";
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(400);
        factory.getConfigSources(mockContext);
        assertArrayEquals(new String[] { "classpath:app.properties", "classpath:app.properties" }, factory.capturedLocations);
        assertEquals(400, factory.capturedOrdinal);
    }

    @ParameterizedTest(name = "ordinal={0}")
    @CsvSource({ "0", "-1", "2147483647" })
    void getConfigSources_ordinalEdgeValues_arePassedThrough(int ordinal) {
        String csv = "classpath:app.properties";
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(ordinal);
        factory.getConfigSources(mockContext);
        assertArrayEquals(new String[] { "classpath:app.properties" }, factory.capturedLocations);
        assertEquals(ordinal, factory.capturedOrdinal);
    }

    @Test
    void getConfigSources_multipleConsecutiveCommasYieldEmptyStringTokens() {
        String csv = "classpath:app.properties,,classpath:db.yaml";
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn(csv);
        when(mockValue.getConfigSourceOrdinal()).thenReturn(175);
        factory.getConfigSources(mockContext);
        assertArrayEquals(new String[] { "classpath:app.properties", "", "classpath:db.yaml" }, factory.capturedLocations);
        assertEquals(175, factory.capturedOrdinal);
    }

    @Test
    void getConfigSources_nullContext_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(null));
    }

    @Test
    void getConfigSources_contextGetValueThrows_exceptionPropagates() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.getConfigSources(mockContext));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getConfigSources_nullConfigValue_throwsNullPointerException() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(mockContext));
    }

    @Test
    void getConfigSources_ordinalAccessorThrows_exceptionPropagates() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn("classpath:app.properties");
        when(mockValue.getConfigSourceOrdinal()).thenThrow(new IllegalStateException("ordinal error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.getConfigSources(mockContext));
        assertEquals("ordinal error", ex.getMessage());
    }

    @Test
    void getConfigSources_loadConfigSourcesThrows_exceptionPropagates() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
        when(mockValue.getValue()).thenReturn("classpath:app.properties");
        when(mockValue.getConfigSourceOrdinal()).thenReturn(100);
        // make the stub throw
        factory.throwOnLoad = true;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.getConfigSources(mockContext));
        assertEquals("loadConfigSources failure", ex.getMessage());
    }

    @Test
    void getConfigSources_conversionFailure_propagatesException() {
        // The array converter is a static method; we mock it to throw.
        try (MockedStatic<Converters> mocked = mockStatic(Converters.class)) {
            mocked.when(() -> Converters.newArrayConverter(Converters.STRING_CONVERTER, String[].class)).thenThrow(new IllegalArgumentException("conversion error"));
            when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockValue);
            when(mockValue.getValue()).thenReturn("invalid@@uri");
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.getConfigSources(mockContext));
            assertEquals("conversion error", ex.getMessage());
        }
    }
}
