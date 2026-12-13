package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_Test {

    // the real instance (used for spying)
    private TestLoader realLoader;

    // spy that allows verification of protected overloads
    private TestLoader loaderSpy;

    /**
     * Concrete test implementation that delegates the protected method we want to test.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Public wrapper used by the test cases.
         */
        List<ConfigSource> publicLoadConfigSources(String location, int ordinal) {
            return super.loadConfigSources(location, ordinal);
        }

        /**
         * Minimal implementation of the abstract contract – not used in these tests.
         */
        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        /**
         * Minimal implementation – not used in these tests.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return null;
        }
    }

    /**
     * Simple dummy {@link ConfigSource} used for verification.
     */
    private static final class DummyConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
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

        // Added for MP Config 2.0+ compatibility
        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        realLoader = new TestLoader();
        // Create a spy so we can verify calls to the protected overloads without changing visibility.
        loaderSpy = Mockito.spy(realLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        Mockito.reset(loaderSpy);
    }

    /**
     * Provides a stream of test arguments covering the scenarios described in the JSON
     * test case definition.
     *
     * Each argument consists of:
     * <ul>
     *   <li>location (String, may be null, empty or whitespace)</li>
     *   <li>ordinal (int, may be extreme values)</li>
     *   <li>expectedSize (int) – size of the list returned by the overload</li>
     *   <li>description (String) – for readability in the test output</li>
     * </ul>
     */
    private static Stream<Arguments> locationOrdinalProvider() {
        return Stream.of(// null location – overload should receive null and return empty list
        Arguments.of(null, 100, 0, "null location, ordinary ordinal"), // non‑null location – overload returns a dummy ConfigSource
        Arguments.of("application.conf", 200, 1, "non‑null location, ordinary ordinal"), // empty string – still non‑null, should produce one dummy source
        Arguments.of("", 300, 1, "empty string location"), // whitespace only string – should be passed unchanged
        Arguments.of("   ", -1, 1, "whitespace‑only location, negative ordinal"), // maximum int ordinal
        Arguments.of("config.yaml", Integer.MAX_VALUE, 1, "max int ordinal"), // minimum int ordinal with null location
        Arguments.of(null, Integer.MIN_VALUE, 0, "null location, min int ordinal"));
    }

    /**
     * When a non‑null location string is supplied, the protected overload that receives a
     * {@code String[]} should be invoked with a single‑element array containing that location.
     */
    @Test
    void loadConfigSources_nonNullLocation_delegatesToArrayVersion() {
        // Arrange
        String location = "my-config.properties";
        int ordinal = 100;
        // Stub the protected array‑version to return an empty list (the actual content is irrelevant here).
        doReturn(Collections.emptyList()).when(loaderSpy).loadConfigSources(any(String[].class), eq(ordinal));
        // Act
        List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
        // Assert
        assertNotNull(result, "Result must not be null");
        // Verify that the array overload was called exactly once with the expected argument.
        verify(loaderSpy, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && location.equals(arr[0])), eq(ordinal));
        // Ensure no additional interactions with the spy.
        verifyNoMoreInteractions(loaderSpy);
    }

    /**
     * When a {@code null} location is supplied, the protected overload should receive {@code null}
     * as its array argument.
     */
    @Test
    void loadConfigSources_nullLocation_delegatesToArrayVersionWithNull() {
        // Arrange
        String location = null;
        int ordinal = 200;
        doReturn(Collections.emptyList()).when(loaderSpy).loadConfigSources(isNull(String[].class), eq(ordinal));
        // Act
        List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
        // Assert
        assertNotNull(result, "Result must not be null");
        // Verify that the overload received a null array.
        verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
        verifyNoMoreInteractions(loaderSpy);
    }

    /**
     * Parameterized test that verifies:
     * <ol>
     *   <li>the correct array argument is passed to {@code loadConfigSources(String[], int)}</li>
     *   <li>the list returned by the overload is propagated unchanged</li>
     *   <li>edge‑case values (null, empty, whitespace, extreme ordinals) are handled as expected</li>
     * </ol>
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("locationOrdinalProvider")
    void loadConfigSources_parameterForwarding_andResultVerification(String location, int ordinal, int expectedSize, String description) {
        // ------------------------------------------------------------------
        // Stub the protected overload to return a deterministic list.
        // ------------------------------------------------------------------
        // For a null array we return an empty list; otherwise we return a list
        // containing a single DummyConfigSource whose ordinal matches the supplied ordinal.
        doAnswer(invocation -> {
            String[] arr = invocation.getArgument(0);
            int ord = invocation.getArgument(1);
            if (arr == null) {
                return Collections.emptyList();
            }
            // The dummy name encodes the location for easier debugging.
            String name = "dummy-" + (arr.length > 0 ? arr[0] : "null");
            return Collections.singletonList(new DummyConfigSource(name, ord));
        }).when(loaderSpy).loadConfigSources(any(String[].class), anyInt());
        // ------------------------------------------------------------------
        // Act
        // ------------------------------------------------------------------
        List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
        // ------------------------------------------------------------------
        // Assert – verify forwarding of parameters
        // ------------------------------------------------------------------
        if (location == null) {
            // Expect a null array argument
            verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
        } else {
            // Expect a one‑element array containing the exact location string (including empty/whitespace)
            verify(loaderSpy, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && Objects.equals(arr[0], location)), eq(ordinal));
        }
        // ------------------------------------------------------------------
        // Assert – verify result propagation
        // ------------------------------------------------------------------
        assertNotNull(result, "Result list must not be null");
        assertEquals(expectedSize, result.size(), "Result list size should match expectation for location='" + location + "' and ordinal=" + ordinal);
        if (expectedSize == 1) {
            ConfigSource cs = result.get(0);
            assertEquals(ordinal, cs.getOrdinal(), "Dummy ConfigSource should expose the same ordinal that was passed to the overload");
            // Name check is optional but helps ensure the stub was invoked correctly.
            assertTrue(cs.getName().startsWith("dummy-"), "Dummy ConfigSource name should start with the expected prefix");
        }
        // Ensure no other unexpected interactions.
        verifyNoMoreInteractions(loaderSpy);
    }
}
