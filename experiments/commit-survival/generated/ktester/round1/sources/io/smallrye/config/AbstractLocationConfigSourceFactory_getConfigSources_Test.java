package io.smallrye.config;

import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_getConfigSources_Test {

    @Mock
    ConfigSourceContext mockContext;

    @Mock
    ConfigValue mockConfigValue;

    /**
     * The factory under test – created fresh for each test case.
     */
    TestFactory factory;

    /**
     * A dummy ConfigSource used as the stub result of {@code loadConfigSources}.
     */
    private ConfigSource dummyConfigSource;

    /**
     * Concrete factory used for the tests – captures arguments to {@code loadConfigSources}.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        /**
         * Captured locations string passed to {@code loadConfigSources}.
         */
        String capturedLocations;

        /**
         * Captured ordinal passed to {@code loadConfigSources}.
         */
        int capturedOrdinal;

        /**
         * The list that {@code loadConfigSources} will return.
         */
        final List<ConfigSource> stubResult;

        TestFactory(List<ConfigSource> stubResult) {
            this.stubResult = stubResult;
        }

        @Override
        protected boolean failOnMissingFile() {
            // For the purpose of the test we do not want the factory to fail on missing files.
            return false;
        }

        /**
         * Captures the arguments and returns the stub list.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(String locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return stubResult;
        }

        /**
         * Required abstract method from {@link AbstractLocationConfigSourceLoader}.
         * Not used in these tests, so we simply return an empty array.
         */
        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        /**
         * Required abstract method from {@link AbstractLocationConfigSourceLoader}.
         * Not used in these tests, so we simply return {@code null}.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }
    }

    /**
     * Variant that throws an exception from {@code loadConfigSources}.
     */
    private static class ExceptionThrowingFactory extends TestFactory {

        ExceptionThrowingFactory(List<ConfigSource> stubResult) {
            super(stubResult);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String locations, int ordinal) {
            throw new IllegalStateException("Unable to load config source");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a simple dummy ConfigSource (a Mockito mock is sufficient).
        dummyConfigSource = mock(ConfigSource.class);
        factory = new TestFactory(Collections.singletonList(dummyConfigSource));
        // Common stubbing for the context to return the mock ConfigValue when the
        // expected property key is queried.
        when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(mockConfigValue);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        clearInvocations(mockContext, mockConfigValue, dummyConfigSource);
    }

    /* --------------------------------------------------------------
     *  2. Parameterised tests for normal conversion scenarios
     * -------------------------------------------------------------- */
    private static Stream<Arguments> provideLocationScenarios() {
        return Stream.of(// Single location
        Arguments.of("file:/single/location.properties", 250, Collections.singletonList(mock(ConfigSource.class))), // Multiple locations
        Arguments.of("file:/a.properties,classpath:/b.properties,env:/c", 300, Collections.singletonList(mock(ConfigSource.class))), // Empty string (should produce empty result)
        Arguments.of("", 100, Collections.emptyList()), // Whitespace handling (converter does not trim)
        Arguments.of("  file:/x.properties  ,  classpath:/y.properties  ", 150, Collections.singletonList(mock(ConfigSource.class))), // Ordinal propagation verification
        Arguments.of("file:/z.properties", 42, Collections.singletonList(mock(ConfigSource.class))));
    }

//     @Test
//     void getConfigSources_returnsEmptyWhenLocationValueIsNull() {
//         // GIVEN: the ConfigValue reports a null string value.
//         when(mockConfigValue.getValue()).thenReturn(null);
//         // WHEN
//         Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
//         // THEN
//         assertNotNull(result, "Result must never be null");
//         assertFalse(result.iterator().hasNext(), "Result should be empty when no locations are configured");
//         // Ensure loadConfigSources was never invoked.
//         assertNull(factory.capturedLocations, "loadConfigSources should not have been called");
//     }

//     @Test
//     void getConfigSources_delegatesToLoadConfigSourcesWhenValuePresent() {
//         // GIVEN: a comma‑separated list of locations and a specific ordinal.
//         String locationsCsv = "file:/tmp/config1.properties,file:/tmp/config2.properties";
//         int expectedOrdinal = 250;
//         when(mockConfigValue.getValue()).thenReturn(locationsCsv);
//         when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(expectedOrdinal);
//         // WHEN
//         Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
//         // THEN
//         assertSame(Collections.singletonList(dummyConfigSource), result, "The factory must return exactly what loadConfigSources returns");
//         // Verify that the conversion produced the expected string.
//         assertEquals(locationsCsv, factory.capturedLocations, "The locations string passed to loadConfigSources must match the CSV value");
//         assertEquals(expectedOrdinal, factory.capturedOrdinal, "The ordinal passed to loadConfigSources must be the one from ConfigValue");
//     }

    @ParameterizedTest(name = "[{index}] locations=''{0}'' ordinal={2}")
    @MethodSource("provideLocationScenarios")
    void getConfigSources_delegatesCorrectly(String csv, String[] expectedArray, int ordinal, List<ConfigSource> stubResult) {
        // GIVEN
        when(mockConfigValue.getValue()).thenReturn(csv);
        when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(ordinal);
        // Use a fresh factory that returns the supplied stubResult
        factory = new TestFactory(stubResult);
        // WHEN
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);
        // THEN
        assertSame(stubResult, result, "The factory must return exactly what loadConfigSources returns");
        assertEquals(csv, factory.capturedLocations, "The locations string passed to loadConfigSources must match the expected conversion");
        assertEquals(ordinal, factory.capturedOrdinal, "The ordinal passed to loadConfigSources must be the one from ConfigValue");
    }

    /* --------------------------------------------------------------
     *  3. Null context argument
     * -------------------------------------------------------------- */
//     @Test
//     void getConfigSources_nullContext_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> factory.getConfigSources(null), "Calling getConfigSources with a null context must throw NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  4. Null ConfigValue returned from context
     * -------------------------------------------------------------- */
//     @Test
//     void getConfigSources_nullConfigValue_throwsNPE() {
//         // GIVEN: context returns null for the property key
//         when(mockContext.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.getConfigSources(mockContext), "If the context returns null ConfigValue, a NullPointerException should be thrown");
//     }

    /* --------------------------------------------------------------
     *  5. Conversion failure for malformed locations string
     * -------------------------------------------------------------- */
//     @Test
//     void getConfigSources_malformedLocationsString_propagatesIllegalArgumentException() {
//         // GIVEN: a value that the SmallRye array converter treats as malformed
//         when(mockConfigValue.getValue()).thenReturn("[unclosed,array");
//         when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(200);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.getConfigSources(mockContext), "A malformed locations string should cause the array converter to throw IllegalArgumentException");
//     }

    /* --------------------------------------------------------------
     *  6. Propagation of exception thrown by loadConfigSources
     * -------------------------------------------------------------- */
//     @Test
//     void getConfigSources_loadConfigSourcesThrows_propagatesException() {
//         // GIVEN: a normal value that will cause loadConfigSources to be invoked
//         when(mockConfigValue.getValue()).thenReturn("file:/nonexistent.properties");
//         when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(250);
//         // Use a factory that deliberately throws from loadConfigSources
//         factory = new ExceptionThrowingFactory(Collections.emptyList());
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> factory.getConfigSources(mockContext), "Exceptions from loadConfigSources must propagate unchanged");
//         assertEquals("Unable to load config source", thrown.getMessage());
//     }
}