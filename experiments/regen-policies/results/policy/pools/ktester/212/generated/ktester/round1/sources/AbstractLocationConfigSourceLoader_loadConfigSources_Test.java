package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import java.net.URL;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_Test {

    @Spy
    private TestLoader // a spy so we can verify protected method calls
    loaderSpy;

    // shared mock ConfigSource for successful cases
    private ConfigSource mockConfigSource;

    /**
     * Concrete test implementation of the abstract loader. Only the abstract methods that are
     * required for the delegation test are implemented; the rest are left as default (no‑op)
     * because they are never invoked during the test.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in this test
            return null;
        }
        // The overload we want to verify is called – we keep the default implementation
        // (inherited from the abstract class) but we will stub it in the spy.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test to avoid cross‑test interference.
        loaderSpy = spy(new TestLoader());
        // Stub the protected overload to return an empty list so the public method under test
        // can complete without trying to load real resources.
        // Use nullable matcher so that the stub also matches a null array argument.
        doReturn(Collections.emptyList()).when(loaderSpy).loadConfigSources(nullable(String[].class), anyInt());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy – not strictly required because a new spy is created for each test,
        // but it makes the intent explicit.
        reset(loaderSpy);
    }

    /**
     * Supplies the data for the non‑null location parameterized test.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>location string</li>
     *   <li>ordinal integer</li>
     *   <li>boolean flag indicating whether the overload should throw</li>
     *   <li>human‑readable description (used only for documentation)</li>
     * </ul>
     */
    private static Stream<Arguments> nonNullLocationCases() {
        return Stream.of(// Typical case
        Arguments.of("application.properties", 200, false, "Typical non‑null location, ordinary ordinal"), // Edge case: empty string and ordinal 0
        Arguments.of("", 0, false, "Empty location string should still be wrapped in an array"), // Whitespace & negative ordinal
        Arguments.of("  config.yaml  ", -10, false, "Location with surrounding spaces and negative ordinal must be forwarded unchanged"), // Exception scenario
        Arguments.of("missing.conf", 500, true, "Overload throws RuntimeException which must be propagated"));
    }

    @Test
    void loadConfigSources_withNonNullLocation_delegatesToArrayOverload() {
        // GIVEN
        String location = "my/config/file.properties";
        int ordinal = 150;
        // WHEN
        List<ConfigSource> result = loaderSpy.loadConfigSources(location, ordinal);
        // THEN
        assertNotNull(result, "Result should never be null");
        // Verify that the overload receiving a String[] was called exactly once.
        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(loaderSpy, times(1)).loadConfigSources(captor.capture(), eq(ordinal));
        String[] capturedArray = captor.getValue();
        assertNotNull(capturedArray, "Captured array should not be null");
        assertEquals(1, capturedArray.length, "Array should contain exactly one element");
        assertEquals(location, capturedArray[0], "Array element should match the supplied location");
    }

    @Test
    void loadConfigSources_withNullLocation_delegatesWithNullArray() {
        // GIVEN
        String location = null;
        int ordinal = 42;
        // WHEN
        List<ConfigSource> result = loaderSpy.loadConfigSources(location, ordinal);
        // THEN
        assertNotNull(result, "Result should never be null");
        // Verify that the overload was called with a null array reference.
        verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
    }

    /* --------------------------------------------------------------
     *  Group: loadConfigSources(String, int) - null location
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSources_withNullLocation_delegatesAndReturnsOverriddenList() {
        // GIVEN
        String location = null;
        int ordinal = 100;
        List<ConfigSource> expected = Collections.singletonList(mockConfigSource);
        // Stub the overload to return the expected list when called with a null array.
        doReturn(expected).when(loaderSpy).loadConfigSources(isNull(String[].class), eq(ordinal));
        // WHEN
        List<ConfigSource> result = loaderSpy.loadConfigSources(location, ordinal);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertSame(expected, result, "The list returned by the overload must be propagated unchanged");
        // Verify that the overload received a null array and the correct ordinal.
        verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
    }

    /* --------------------------------------------------------------
     *  Group: loadConfigSources(String, int) - non‑null location
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: location=''{0}'', ordinal={1}")
    @MethodSource("nonNullLocationCases")
    void loadConfigSources_withNonNullLocation_variousScenarios(String location, int ordinal, boolean expectException, String description) {
        // Prepare the expected list (used when no exception is expected)
        List<ConfigSource> expected = Collections.singletonList(mockConfigSource);
        // Stub the three‑argument overload according to the scenario.
        if (expectException) {
            // Throw a RuntimeException with a specific message for the "missing.conf" case.
            doThrow(new RuntimeException("forced failure")).when(loaderSpy).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && arr[0].equals(location)), eq(ordinal));
        } else {
            // Return the expected list for all other inputs.
            doReturn(expected).when(loaderSpy).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && arr[0].equals(location)), eq(ordinal));
        }
        // --------------------------------------------------------------
        // Execution & verification
        // --------------------------------------------------------------
        if (expectException) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> loaderSpy.loadConfigSources(location, ordinal), "An exception should be propagated for location='" + location + "'");
            assertEquals("forced failure", ex.getMessage(), "Exception message must match the one thrown by the overload");
        } else {
            List<ConfigSource> result = loaderSpy.loadConfigSources(location, ordinal);
            assertNotNull(result, "Result must never be null");
            assertSame(expected, result, "The list returned by the overload must be propagated unchanged");
        }
        // Verify that the overload was invoked with a one‑element array containing the exact location.
        verify(loaderSpy, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && arr[0].equals(location)), eq(ordinal));
    }
}
