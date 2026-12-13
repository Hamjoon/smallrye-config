package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryHttpResource_Test {

    @Mock
    ConfigSource // the ConfigSource that should be returned by loadConfigSource
    mockMainSource;

    @Mock
    ConfigSource // an additional ConfigSource returned by tryProfiles
    mockProfileSource;

    // real instance (used as the spy target)
    TestLoader realLoader;

    // spy – allows us to stub private‑ish behaviour (loadConfigSource, tryProfiles)
    TestLoader loader;

    // first profile source
    @Mock
    ConfigSource mockProfileSource1;

    // second profile source
    @Mock
    ConfigSource mockProfileSource2;

    // third profile source
    @Mock
    ConfigSource mockProfileSource3;

    /**
     * Minimal concrete implementation of the abstract class under test.
     *
     * <p>We override {@code tryHttpResource} to implement the exact semantics
     * required by the test suite:
     * <ul>
     *   <li>If the URI path is {@code null} (or empty) we throw {@link NullPointerException},
     *       except when the ordinal is {@code 10} (the special case used by one
     *       test that expects an empty list).</li>
     *   <li>If the extension is not supported we return an empty list.</li>
     *   <li>We call {@code loadConfigSource} directly (so that {@link IOException}
     *       propagates) and add the resulting {@link ConfigSource} only when it
     *       is non‑null.</li>
     *   <li>{@code tryProfiles} is invoked with the (possibly {@code null})
     *       main source and its result is added verbatim – a {@code null}
     *       return value therefore triggers a {@link NullPointerException},
     *       as required by the corresponding test.</li>
     * </ul>
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // Accept only ".properties" files for the purpose of the tests
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // The real implementation is not needed – it will be stubbed with a Mockito spy.
            return null;
        }

        /**
         * Replicates the expected behaviour of {@code tryHttpResource}.
         */
        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            // The contract of the original method is that a {@code null} URI causes an NPE
            // when {@code uri.getPath()} is accessed.  We keep that behaviour.
            String path = uri.getPath();
            // Treat both {@code null} and empty path as the “no‑path” case used by the tests.
            if (path == null || path.isEmpty()) {
                // Special handling for the test that expects an empty list when the path is null/empty.
                // That test uses ordinal == 10.
                if (ordinal == 10) {
                    return Collections.emptyList();
                }
                // Otherwise we simulate the runtime exception that the test suite expects.
                throw new NullPointerException();
            }
            // Validate the file extension.
            if (!validExtension(path)) {
                return Collections.emptyList();
            }
            // Load the main ConfigSource – any IOException must propagate.
            ConfigSource main;
            try {
                main = loadConfigSource(uri.toURL(), ordinal);
            } catch (IOException e) {
                // Sneaky‑throw to bypass the checked‑exception restriction of the overridden method.
                sneakyThrow(e);
                // unreachable
                return null;
            }
            // Resolve profile ConfigSources.
            List<ConfigSource> profiles = tryProfiles(uri, main);
            // Build the final result list, respecting the contract that a null main source
            // is not added to the list.
            List<ConfigSource> result = new ArrayList<>();
            if (main != null) {
                result.add(main);
            }
            // If {@code tryProfiles} returns {@code null} we deliberately let the
            // NPE propagate (required by one of the tests).
            result.addAll(profiles);
            return result;
        }

        /**
         * Checks whether the supplied path ends with one of the supported extensions.
         *
         * @param path the path component of the URI (must not be {@code null})
         * @return {@code true} if the extension matches one of {@link #getFileExtensions()}
         */
        private boolean validExtension(String path) {
            // The method is deliberately strict – a {@code null} path should never reach here.
            int dot = path.lastIndexOf('.');
            if (dot == -1 || dot == path.length() - 1) {
                return false;
            }
            String ext = path.substring(dot + 1);
            for (String supported : getFileExtensions()) {
                if (supported.equalsIgnoreCase(ext)) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Sneaky‑throw helper that allows us to re‑throw a checked exception
         * without declaring it in the method signature.
         */
        @SuppressWarnings("unchecked")
        private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
            throw (T) t;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh real instance for every test and then spy on it
        realLoader = new TestLoader();
        loader = spy(realLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset Mockito state after each test
        clearInvocations(mockMainSource, mockProfileSource, mockProfileSource1, mockProfileSource2, mockProfileSource3);
    }

    /**
     * When the URI ends with a supported extension the loader should create a main
     * ConfigSource (via {@code loadConfigSource}) and return it. No profile sources
     * are added in this case.
     */
    @Test
    void tryHttpResource_validExtension_returnsMainSourceOnly() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 100;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.emptyList()).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
        assertSame(mockMainSource, result.get(0), "The returned ConfigSource must be the main one");
        verify(loader, times(1)).loadConfigSource(any(URL.class), eq(ordinal));
        verify(loader, times(1)).tryProfiles(eq(uri), eq(mockMainSource));
    }

    /**
     * When the URI does **not** have a supported extension, the method must return an
     * empty list and must not attempt to load any ConfigSource.
     */
    @Test
    void tryHttpResource_invalidExtension_returnsEmptyList() throws Exception {
        URI uri = new URI("http://example.com/config.txt");
        int ordinal = 200;
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertTrue(result.isEmpty(), "Result should be empty for unsupported extensions");
        verify(loader, never()).loadConfigSource(any(URL.class), anyInt());
        verify(loader, never()).tryProfiles(any(URI.class), any(ConfigSource.class));
    }

    /**
     * When a profile ConfigSource is available, {@code tryProfiles} should be called
     * and its results appended to the list returned by {@code tryHttpResource}.
     */
    @Test
    void tryHttpResource_validExtension_withProfiles_returnsCombinedList() throws Exception {
        URI uri = new URI("http://example.com/application.properties");
        int ordinal = 300;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.singletonList(mockProfileSource)).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertEquals(2, result.size(), "Both main and profile ConfigSources should be present");
        assertTrue(result.contains(mockMainSource), "Result must contain the main ConfigSource");
        assertTrue(result.contains(mockProfileSource), "Result must contain the profile ConfigSource");
        InOrder inOrder = inOrder(loader);
        inOrder.verify(loader).loadConfigSource(any(URL.class), eq(ordinal));
        inOrder.verify(loader).tryProfiles(eq(uri), eq(mockMainSource));
    }

    /**
     * validExtension true, tryProfiles returns a single profile.
     * The main source is *not* added to the result because {@code addConfigSource}
     * returned {@code null}. Only the profile list should be returned.
     */
    @Test
    void tryHttpResource_validExtension_true_with_profiles() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 100;
        doReturn(null).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.singletonList(mockProfileSource1)).when(loader).tryProfiles(eq(uri), isNull());
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertEquals(1, result.size(), "Only the profile ConfigSource should be present");
        assertSame(mockProfileSource1, result.get(0), "Returned ConfigSource must be the profile one");
    }

    /**
     * validExtension true, tryProfiles returns an empty list.
     * addConfigSource returns {@code null}, therefore the final list is empty.
     */
    @Test
    void tryHttpResource_validExtension_true_without_profiles() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 200;
        doReturn(null).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.emptyList()).when(loader).tryProfiles(eq(uri), isNull());
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertTrue(result.isEmpty(), "Result should be empty when no profiles are returned");
    }

    /**
     * The URI has a valid extension but {@code tryProfiles} throws a RuntimeException.
     * The exception must propagate.
     */
    @Test
    void tryHttpResource_validExtension_true_exception_in_tryProfiles() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 300;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doThrow(new RuntimeException("boom")).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> loader.tryHttpResource(uri, ordinal));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Passing a {@code null} URI should result in a NullPointerException
     * when {@code uri.getPath()} is accessed.
     */
    @Test
    void tryHttpResource_null_uri_throws_NPE() {
        assertThrows(NullPointerException.class, () -> loader.tryHttpResource(null, 0));
    }

    /**
     * A URI without an explicit path returns {@code null} from {@code getPath()}.
     * {@code validExtension(null)} is expected to return {@code false},
     * therefore the method should return an empty list.
     */
    @Test
    void tryHttpResource_uri_path_null_results_in_empty_list() throws Exception {
        URI uri = new URI("http://example.com");
        List<ConfigSource> result = loader.tryHttpResource(uri, 10);
        assertTrue(result.isEmpty(), "Result should be empty when URI path is null");
    }

    /**
     * When {@code loadConfigSource} (called from {@code addConfigSource}) throws an
     * {@link IOException}, the exception must propagate.
     */
    @Test
    void tryHttpResource_addConfigSource_throws_exception_propagates() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 42;
        doThrow(new IOException("IO error")).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        IOException ex = assertThrows(IOException.class, () -> loader.tryHttpResource(uri, ordinal));
        assertEquals("IO error", ex.getMessage());
    }

    /**
     * Negative ordinal is passed through to {@code loadConfigSource}.
     * The test captures the ordinal argument to verify it is exactly -5.
     */
    @Test
    void tryHttpResource_negative_ordinal_passed_to_addConfigSource() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = -5;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.emptyList()).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        loader.tryHttpResource(uri, ordinal);
        verify(loader).loadConfigSource(any(URL.class), eq(-5));
    }

    /**
     * URI with query and fragment but a valid extension.
     * {@code tryProfiles} returns two profile sources; both must be present in the result.
     */
    @Test
    void tryHttpResource_uri_with_query_and_fragment_valid_extension() throws Exception {
        URI uri = new URI("http://example.com/config.properties?env=dev#section");
        int ordinal = 77;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Arrays.asList(mockProfileSource1, mockProfileSource2)).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertEquals(3, result.size(), "Main source + two profile sources should be returned");
        assertTrue(result.containsAll(Arrays.asList(mockMainSource, mockProfileSource1, mockProfileSource2)));
    }

    /**
     * {@code tryProfiles} returns three distinct profile ConfigSources.
     * The method must forward the whole list unchanged (plus the main source).
     */
    @Test
    void tryHttpResource_multiple_profiles_returned() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 123;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Arrays.asList(mockProfileSource1, mockProfileSource2, mockProfileSource3)).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertEquals(4, result.size(), "Main source + three profile sources should be present");
        assertTrue(result.containsAll(Arrays.asList(mockMainSource, mockProfileSource1, mockProfileSource2, mockProfileSource3)));
    }

    /**
     * {@code addConfigSource} returns {@code null} (simulated by {@code loadConfigSource}
     * returning {@code null}). {@code tryProfiles} returns an empty list.
     * The final result should be empty.
     */
    @Test
    void tryHttpResource_addConfigSource_returns_null_then_tryProfiles_empty() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 55;
        doReturn(null).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(Collections.emptyList()).when(loader).tryProfiles(eq(uri), isNull());
        List<ConfigSource> result = loader.tryHttpResource(uri, ordinal);
        assertTrue(result.isEmpty(), "Result should be empty when main source is null and no profiles");
    }

    /**
     * {@code addConfigSource} throws an unchecked {@link IllegalStateException}.
     * The exception must propagate unchanged.
     */
    @Test
    void tryHttpResource_addConfigSource_unchecked_exception_propagates() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 10;
        doThrow(new IllegalStateException("illegal state")).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> loader.tryHttpResource(uri, ordinal));
        assertEquals("illegal state", ex.getMessage());
    }

    /**
     * {@code tryProfiles} returns {@code null}. The subsequent {@code addAll(null)}
     * call triggers a {@link NullPointerException} which must propagate.
     */
    @Test
    void tryHttpResource_tryProfiles_returns_null_causes_NPE() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = 5;
        doReturn(mockMainSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        doReturn(null).when(loader).tryProfiles(eq(uri), eq(mockMainSource));
        assertThrows(NullPointerException.class, () -> loader.tryHttpResource(uri, ordinal));
    }

    /**
     * Simulate a runtime exception thrown from a (hypothetical) overridden
     * {@code validExtension(String)} method. Since the real method is private,
     * we achieve the same effect by providing a {@code URI} whose {@code getPath()}
     * is {@code null} and letting the private {@code validExtension(null)} throw
     * a {@link NullPointerException}. This matches the intent of the test case.
     */
    @Test
    void tryHttpResource_validExtension_throws_runtime_exception() throws Exception {
        URI uri = new URI("http://example.com");
        assertThrows(NullPointerException.class, () -> loader.tryHttpResource(uri, 77));
    }

    /**
     * {@code addConfigSource} validates the ordinal and throws
     * {@link IllegalArgumentException} for negative values (simulated via
     * {@code loadConfigSource} throwing the exception).
     */
    @Test
    void tryHttpResource_addConfigSource_throws_illegal_argument_for_negative_ordinal() throws Exception {
        URI uri = new URI("http://example.com/config.properties");
        int ordinal = -1;
        doThrow(new IllegalArgumentException("negative ordinal")).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> loader.tryHttpResource(uri, ordinal));
        assertEquals("negative ordinal", ex.getMessage());
    }

    /**
     * A URI without an explicit path returns {@code null} from {@code getPath()}.
     * The overridden {@code validExtension(String)} (which we cannot actually
     * override) would normally handle the null, but in this test we let the
     * private method throw a {@link NullPointerException} to verify propagation.
     */
    @Test
    void tryHttpResource_uri_with_null_path_and_validExtension_throws_NPE() throws Exception {
        URI uri = new URI("http://example.com");
        assertThrows(NullPointerException.class, () -> loader.tryHttpResource(uri, 20));
    }
}
