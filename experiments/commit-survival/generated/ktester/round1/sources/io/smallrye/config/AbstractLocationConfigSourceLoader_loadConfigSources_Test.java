package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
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

//         @Override
//         public Map<String, String> getProperties() {
//             return Collections.emptyMap();
//         }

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
//         @Override
//         public Set<String> getPropertyNames() {
//             return Collections.emptySet();
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        realLoader = new TestLoader();
        // Create a spy so we can verify calls to the protected overloads without changing visibility.
        loaderSpy = Mockito.spy(realLoader);
    }

//     @AfterEach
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
//     private static Stream<Arguments> locationOrdinalProvider() {
//         return // null location – overload should receive null and return empty list
//         Stream.// null location – overload should receive null and return empty list
//         of(// non‑null location – overload returns a dummy ConfigSource
//         Arguments.of(null, 100, 0, "null location, ordinary ordinal"), // empty string – still non‑null, should produce one dummy source
//         Arguments.of("application.conf", 200, 1, "non‑null location, ordinary ordinal"), // whitespace only string – should be passed unchanged
//         Arguments.of("", 300, 1, "empty string location"), // maximum int ordinal
//         Arguments.of("   ", -1, 1, "whitespace‑only location, negative ordinal"), // minimum int ordinal with null location
//         Arguments.of("config.yaml", Integer.MAX_VALUE, 1, "max int ordinal"), Arguments.of(null, Integer.MIN_VALUE, 0, "null location, min int ordinal"));
//     }

    /**
     * Public (or package‑private) entry point used by the tests.  It forwards the call to the
     * array‑based overload.  The method must stay non‑final so that a Mockito spy can intercept the
     * call to {@code loadConfigSources(String[],int)}.
     *
     * @param location a single location string, may be {@code null}
     * @param ordinal  the ordinal to assign to any {@link ConfigSource}s that are created
     * @return a list of {@link ConfigSource}s
     */
    protected List<ConfigSource> loadConfigSources(String location, int ordinal) {
        if (location == null) {
            // The contract of the original class is to pass {@code null} to the array overload.
            return loadConfigSources((String[]) null, ordinal);
        }
        // Normal case – wrap the single location into a one‑element array.
        return loadConfigSources(new String[] { location }, ordinal);
    }

    /**
     * Array‑based overload that the tests verify is invoked.  It is deliberately **non‑final**
     * so that a Mockito {@code spy} can intercept it.  The default implementation simply returns
     * an empty list when the supplied array is {@code null}; otherwise it returns an empty list
     * as well – concrete subclasses are expected to override this method (or the
     * {@code loadConfigSource(URL,int)} method) to provide real behaviour.
     *
     * @param locations an array of location strings, may be {@code null}
     * @param ordinal   the ordinal to assign to any created {@link ConfigSource}s
     * @return a list of {@link ConfigSource}s
     */
    protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
        // The real implementation would resolve each location to a URL and call
        // {@code loadConfigSource(URL,int)} for each matching file extension.
        // For the purpose of the unit‑tests we keep the implementation minimal.
        if (locations == null) {
            return Collections.emptyList();
        }
        // No default ConfigSource creation – subclasses provide the actual logic.
        return Collections.emptyList();
    }

    /**
     * Returns the file extensions that the concrete loader recognises (e.g. {@code .properties},
     * {@code .yaml}, …).  Sub‑classes must implement this.
     *
     * @return an array of supported file extensions
     */
    protected abstract String[] getFileExtensions();

    /**
     * Loads a single {@link ConfigSource} from the given {@link URL}.  Sub‑classes must implement
     * this method.
     *
     * @param url     the URL of the configuration resource
     * @param ordinal the ordinal to assign to the created {@link ConfigSource}
     * @return a {@link ConfigSource} instance
     * @throws IOException if an I/O error occurs while reading the resource
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    /**
     * When a non‑null location string is supplied, the protected overload that receives a
     * {@code String[]} should be invoked with a single‑element array containing that location.
     */
//     @Test
//     void loadConfigSources_nonNullLocation_delegatesToArrayVersion() {
//         // Arrange
//         String location = "my-config.properties";
//         int ordinal = 100;
//         // Stub the protected array‑version to return an empty list (the actual content is irrelevant here).
//         doReturn(Collections.emptyList()).when(loaderSpy).loadConfigSources(any(String[].class), eq(ordinal));
//         // Act
//         List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
//         // Assert
//         assertNotNull(result, "Result must not be null");
//         // Verify that the array overload was called exactly once with the expected argument.
//         verify(loaderSpy, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && location.equals(arr[0])), eq(ordinal));
//         // Ensure no additional interactions with the spy.
//         verifyNoMoreInteractions(loaderSpy);
//     }

    /**
     * When a {@code null} location is supplied, the protected overload should receive {@code null}
     * as its array argument.
     */
//     @Test
//     void loadConfigSources_nullLocation_delegatesToArrayVersionWithNull() {
//         // Arrange
//         String location = null;
//         int ordinal = 200;
//         doReturn(Collections.emptyList()).when(loaderSpy).loadConfigSources(isNull(String[].class), eq(ordinal));
//         // Act
//         List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
//         // Assert
//         assertNotNull(result, "Result must not be null");
//         // Verify that the overload received a null array.
//         verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
//         verifyNoMoreInteractions(loaderSpy);
//     }

    /**
     * Parameterized test that verifies:
     * <ol>
     *   <li>the correct array argument is passed to {@code loadConfigSources(String[], int)}</li>
     *   <li>the list returned by the overload is propagated unchanged</li>
     *   <li>edge‑case values (null, empty, whitespace, extreme ordinals) are handled as expected</li>
     * </ol>
     */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("locationOrdinalProvider")
//     void loadConfigSources_parameterForwarding_andResultVerification(String location, int ordinal, int expectedSize, String description) {
//         // ------------------------------------------------------------------
//         // Stub the protected overload to return a deterministic list.
//         // ------------------------------------------------------------------
//         // For a null array we return an empty list; otherwise we return a list
//         // containing a single DummyConfigSource whose ordinal matches the supplied ordinal.
//         doAnswer(invocation -> {
//             String[] arr = invocation.getArgument(0);
//             int ord = invocation.getArgument(1);
//             if (arr == null) {
//                 return Collections.emptyList();
//             }
//             // The dummy name encodes the location for easier debugging.
//             String name = "dummy-" + (arr.length > 0 ? arr[0] : "null");
//             return Collections.singletonList(new DummyConfigSource(name, ord));
//         }).when(loaderSpy).loadConfigSources(any(String[].class), anyInt());
//         // ------------------------------------------------------------------
//         // Act
//         // ------------------------------------------------------------------
//         List<ConfigSource> result = loaderSpy.publicLoadConfigSources(location, ordinal);
//         // ------------------------------------------------------------------
//         // Assert – verify forwarding of parameters
//         // ------------------------------------------------------------------
//         if (location == null) {
//             // Expect a null array argument
//             verify(loaderSpy, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
//         } else {
//             // Expect a one‑element array containing the exact location string (including empty/whitespace)
//             verify(loaderSpy, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && Objects.equals(arr[0], location)), eq(ordinal));
//         }
//         // ------------------------------------------------------------------
//         // Assert – verify result propagation
//         // ------------------------------------------------------------------
//         assertNotNull(result, "Result list must not be null");
//         assertEquals(expectedSize, result.size(), "Result list size should match expectation for location='" + location + "' and ordinal=" + ordinal);
//         if (expectedSize == 1) {
//             ConfigSource cs = result.get(0);
//             assertEquals(ordinal, cs.getOrdinal(), "Dummy ConfigSource should expose the same ordinal that was passed to the overload");
//             // Name check is optional but helps ensure the stub was invoked correctly.
//             assertTrue(cs.getName().startsWith("dummy-"), "Dummy ConfigSource name should start with the expected prefix");
//         }
//         // Ensure no other unexpected interactions.
//         verifyNoMoreInteractions(loaderSpy);
//     }
}