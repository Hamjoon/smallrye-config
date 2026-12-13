package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_getConfigSources_Test {

    // -------------------------------------------------------------------------
    @Mock
    ConfigSourceContext mockContext;

    @Mock
    ConfigValue mockConfigValue;

    @Mock
    ConfigSource mockConfigSource;

    private TestFactory factory;

    /**
     * Concrete factory used in the majority of tests. It records the locations and
     * ordinal that the abstract class passes to {@code loadConfigSource}.
     */
//     static class TestFactory extends AbstractLocationConfigSourceFactory {

        /**
         * The ConfigSource that {@code loadConfigSource} will return.
         */
        ConfigSource returned;

        /**
         * Captured location strings (as passed to {@code loadConfigSource}).
         */
        String[] capturedLocations;

        /**
         * Captured ordinal (as passed to {@code loadConfigSource}).
         */
        int capturedOrdinal;

        TestFactory(ConfigSource returned) {
            this.returned = returned;
        }

        /**
         * Required implementation of the abstract method from {@link AbstractLocationConfigSourceLoader}.
         */
        @Override
        protected ConfigSource loadConfigSource(URL location, int ordinal) {
            // Record the location string (URL may be null for empty entries)
            String loc = (location == null) ? "" : location.toString();
            if (capturedLocations == null) {
                capturedLocations = new String[] { loc };
            } else {
                capturedLocations = Arrays.copyOf(capturedLocations, capturedLocations.length + 1);
                capturedLocations[capturedLocations.length - 1] = loc;
            }
            capturedOrdinal = ordinal;
            return returned;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        // The abstract method that the parent class requires.
//         @Override
//         protected Set<String> getFileExtensions() {
//             return Collections.emptySet();
//         }
    }

    /**
     * Factory that simply throws a supplied {@link RuntimeException} from the
     * {@code loadConfigSource} method.
     */
//     static class ThrowingFactory extends AbstractLocationConfigSourceFactory {

        final RuntimeException toThrow;

        ThrowingFactory(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        protected ConfigSource loadConfigSource(URL location, int ordinal) {
            throw toThrow;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        // Required abstract method implementation.
//         @Override
//         protected Set<String> getFileExtensions() {
//             return Collections.emptySet();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the factory returns the mocked ConfigSource.
        factory = new TestFactory(mockConfigSource);
    }

    private static Stream<Arguments> provideLocationScenarios() {
        return Stream.of(// Single location
        Arguments.of("Single location", "file:/tmp/config.properties", 250, new String[] { "file:/tmp/config.properties" }, 250), // Multiple locations
        Arguments.of("Multiple locations", "file:/a.properties,classpath:/b.properties", 300, new String[] { "file:/a.properties", "classpath:/b.properties" }, 300), // Empty string (should become empty array)
        Arguments.of("Empty string", "", 100, new String[] {}, 100), // Whitespace handling – values should be trimmed
        Arguments.of("Whitespace handling", "  file:/a.properties  ,  classpath:/b.properties  ", 150, new String[] { "file:/a.properties", "classpath:/b.properties" }, 150), // Whitespace only string – treated as empty array
        Arguments.of("Whitespace only string", "   ", 100, new String[] {}, 100), // Comma edge cases – preserve empty entries
        Arguments.of("Comma edge cases", ",file:/first.properties,,classpath:/second.properties,", 200, new String[] { "", "file:/first.properties", "", "classpath:/second.properties", "" }, 200), // Ordinal edge values – zero
        Arguments.of("Ordinal zero", "file:/edge.properties", 0, new String[] { "file:/edge.properties" }, 0), // Ordinal edge values – Integer.MAX_VALUE
        Arguments.of("Ordinal max int", "file:/max.properties", Integer.MAX_VALUE, new String[] { "file:/max.properties" }, Integer.MAX_VALUE), // Ordinal edge values – negative
        Arguments.of("Ordinal negative", "file:/negative.properties", -1, new String[] { "file:/negative.properties" }, -1), // Duplicate location entries
        Arguments.of("Duplicate entries", "file:/dup.properties,file:/dup.properties", 250, new String[] { "file:/dup.properties", "file:/dup.properties" }, 250), // Large number of locations (100 entries)
        Arguments.of("Large number of locations", generateLargeLocationString(100), 300, generateLargeLocationArray(100), 300));
    }

    // Helper methods to build a 100‑element comma‑separated string and corresponding array.
    private static String generateLargeLocationString(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append("file:/").append(i).append(".properties");
            if (i < count - 1)
                sb.append(',');
        }
        return sb.toString();
    }

    private static String[] generateLargeLocationArray(int count) {
        String[] arr = new String[count];
        for (int i = 0; i < count; i++) {
            arr[i] = "file:/" + i + ".properties";
        }
        return arr;
    }

    @Test
    void getConfigSources_whenValueIsNull_returnsEmptyIterable() {
        // given
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn(null);
        // when
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // then
        assertNotNull(result, "Result should never be null");
        assertFalse(result.iterator().hasNext(), "Iterable must be empty when the config value is null");
        // Ensure loadConfigSource was never invoked
        assertNull(factory.capturedLocations, "loadConfigSource should not have been called");
    }

    @Test
    void getConfigSources_whenValueIsPresent_delegatesToLoadConfigSources() {
        // given
        String locations = "file:/tmp/one.properties,file:/tmp/two.properties";
        int ordinal = 150;
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn(locations);
        when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(ordinal);
        // when
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // then
        assertNotNull(result, "Result must not be null");
        // The factory returns the predefined list
        assertSame(mockConfigSource, result.iterator().next(), "Factory should return the ConfigSource supplied by the overridden loadConfigSource");
        // Verify that loadConfigSource received the correctly split array and ordinal
        assertArrayEquals(new String[] { "file:/tmp/one.properties", "file:/tmp/two.properties" }, factory.capturedLocations, "The locations array passed to loadConfigSource is incorrect");
        assertEquals(ordinal, factory.capturedOrdinal, "The ordinal passed to loadConfigSource is incorrect");
    }

    @Test
    void getConfigSources_whenContextIsNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(null), "Passing a null ConfigSourceContext must result in NullPointerException");
    }

    @Test
    void getConfigSources_whenContextReturnsNullConfigValue_throwsNPE() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(mockContext), "If context.getValue returns null, a NullPointerException should be thrown");
    }

    @Test
    void getConfigSources_whenContextGetValueThrows_propagatesException() {
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.getConfigSources(mockContext));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getConfigSources_whenLoadConfigSourcesThrows_propagatesException() {
        RuntimeException cause = new RuntimeException("load failed");
        ThrowingFactory throwingFactory = new ThrowingFactory(cause);
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn("file:/invalid");
        when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(200);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingFactory.getConfigSources(mockContext));
        assertSame(cause, ex);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideLocationScenarios")
    void getConfigSources_variousLocationScenarios(String description, String configValue, int ordinal, String[] expectedArray, int expectedOrdinal) {
        // given
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn(configValue);
        when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(ordinal);
        // when
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // then
        assertNotNull(result, "Result must not be null");
        assertSame(mockConfigSource, result.iterator().next(), "Factory should return the ConfigSource supplied by loadConfigSource");
        assertArrayEquals(expectedArray, factory.capturedLocations, "Captured locations array does not match expectation");
        assertEquals(expectedOrdinal, factory.capturedOrdinal, "Captured ordinal does not match expectation");
    }

    @Test
    void getConfigSources_whenConfigValueIsNonString_throwsIllegalArgumentException() {
        // Simulate a non‑String value (Mockito allows returning an Integer even though the
        // method signature is String). The array converter will reject it.
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn((String) (Object) Integer.valueOf(12345));
        assertThrows(IllegalArgumentException.class, () -> factory.getConfigSources(mockContext), "Providing a non‑String value should cause the array converter to throw IllegalArgumentException");
    }

    @Test
    void getConfigSources_whenConfigValueIsMalformedArray_throwsIllegalArgumentException() {
        // The array converter expects a well‑formed comma‑separated list; an unbalanced
        // bracket should trigger an IllegalArgumentException.
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
        when(mockConfigValue.getValue()).thenReturn("[unclosed");
        assertThrows(IllegalArgumentException.class, () -> factory.getConfigSources(mockContext), "Malformed array syntax should result in IllegalArgumentException from the converter");
    }
}