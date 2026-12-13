package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.net.URL;
import java.io.IOException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_3_Test {

    @Mock
    ClassLoader mockClassLoader;

    @InjectMocks
    TestLoader // the object under test (a spy will be created in @BeforeEach)
    loader;

    @Mock
    ClassLoader // another mock to verify non‑null custom loader handling
    customClassLoader;

    /**
     * A concrete test implementation of the abstract loader.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in these tests.
            throw new UnsupportedOperationException();
        }

        /**
         * This method is overridden only to allow the test to verify that the
         * three‑argument overload forwards correctly to the array‑based overload.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            // The real implementation is irrelevant for the delegation test.
            return super.loadConfigSources(locations, ordinal, classLoader);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a Mockito spy so we can stub the protected array‑based method.
        loader = Mockito.spy(new TestLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid cross‑test interference.
        Mockito.reset(loader);
    }

    /**
     * Supplies the arguments for {@link #testLoadConfigSources_delegation}.
     *
     * Each {@link Arguments} entry corresponds to one JSON test case.
     */
    private static Stream<Arguments> delegationArguments() {
        // Create fresh mocks for the non‑null ClassLoader arguments.
        ClassLoader mock1 = Mockito.mock(ClassLoader.class);
        ClassLoader mock2 = Mockito.mock(ClassLoader.class);
        ClassLoader mock3 = Mockito.mock(ClassLoader.class);
        ClassLoader mock4 = Mockito.mock(ClassLoader.class);
        ClassLoader mock5 = Mockito.mock(ClassLoader.class);
        ClassLoader mock6 = Mockito.mock(ClassLoader.class);
        ClassLoader mock7 = Mockito.mock(ClassLoader.class);
        ClassLoader mock8 = Mockito.mock(ClassLoader.class);
        ClassLoader mock9 = Mockito.mock(ClassLoader.class);
        ClassLoader mock10 = Mockito.mock(ClassLoader.class);
        return Stream.of(// null location, null classloader
        Arguments.of(null, 42, null), // non‑null location, mock loader
        Arguments.of("application.properties", 100, mock1), // empty string location
        Arguments.of("", 0, mock2), // negative ordinal, null classloader
        Arguments.of("config.yaml", -1, null), // max int ordinal, null classloader
        Arguments.of("config.yaml", Integer.MAX_VALUE, null), // custom non‑null loader
        Arguments.of("application.yaml", 10, mock3), // null loader
        Arguments.of("application.yaml", 10, null), // leading/trailing whitespace
        Arguments.of("  config.properties  ", 5, mock4), // special chars
        Arguments.of("config‑file@dev!.properties", 20, mock5), // additional entries for completeness
        Arguments.of("first.properties", 1, mock6), Arguments.of("second.properties", 2, mock7));
    }

    /**
     * Verifies that a non‑null location string is wrapped into a single‑element
     * array and delegated to {@code loadConfigSources(String[], int, ClassLoader)}.
     */
    @Test
    void testLoadConfigSources_delegatesToArrayVersion() throws Exception {
        // GIVEN
        String location = "my-config.properties";
        int ordinal = 123;
        List<ConfigSource> expected = Collections.emptyList();
        // Stub the protected array‑based method to return a known list.
        doReturn(expected).when(loader).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && location.equals(arr[0])), eq(ordinal), eq(mockClassLoader));
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, mockClassLoader);
        // THEN
        assertSame(expected, result, "The result should be exactly the list returned by the array overload");
        verify(loader, times(1)).loadConfigSources(any(String[].class), eq(ordinal), eq(mockClassLoader));
    }

    /**
     * Verifies that a {@code null} location results in a {@code null} array being
     * passed to the array‑based overload.
     */
    @Test
    void testLoadConfigSources_nullLocation() throws Exception {
        // GIVEN
        String location = null;
        int ordinal = 456;
        List<ConfigSource> expected = Collections.emptyList();
        // Stub the protected array‑based method for a null array argument.
        doReturn(expected).when(loader).loadConfigSources(isNull(String[].class), eq(ordinal), eq(mockClassLoader));
        // WHEN
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, mockClassLoader);
        // THEN
        assertSame(expected, result, "Result should be the stubbed list even when location is null");
        verify(loader, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal), eq(mockClassLoader));
    }

    /**
     * Parameterised test that verifies the three‑argument overload correctly
     * transforms its arguments and forwards them to the array‑based overload.
     *
     * The method under test does **not** interpret the values – it only passes
     * them through – therefore we simply stub the delegated method to return a
     * known list and assert that the same list is returned.
     */
    @ParameterizedTest(name = "{index}: location=''{0}'', ordinal={1}, classLoader={2}")
    @MethodSource("delegationArguments")
    void testLoadConfigSources_delegation(String location, int ordinal, ClassLoader classLoader) throws Exception {
        // GIVEN – a stubbed list that the protected overload will return
        ConfigSource mockSource = mock(ConfigSource.class);
        List<ConfigSource> expected = Collections.singletonList(mockSource);
        // Build the argument matcher for the String[] parameter
        ArgumentMatcher<String[]> arrayMatcher = arr -> {
            if (location == null) {
                return arr == null;
            }
            return arr != null && arr.length == 1 && Objects.equals(arr[0], location);
        };
        // Stub the protected overload
        doReturn(expected).when(loader).loadConfigSources(argThat(arrayMatcher), eq(ordinal), eq(classLoader));
        // WHEN – invoke the three‑argument overload
        List<ConfigSource> result = loader.loadConfigSources(location, ordinal, classLoader);
        // THEN – the result must be the stubbed list and the delegate must
        // have been called exactly once with the expected arguments.
        assertSame(expected, result, "The result should be exactly the list returned by the delegated overload");
        verify(loader, times(1)).loadConfigSources(argThat(arrayMatcher), eq(ordinal), eq(classLoader));
    }

    @Test
    void testLoadConfigSources_multipleSequentialCalls() throws Exception {
        // First call setup
        ConfigSource firstSource = mock(ConfigSource.class);
        List<ConfigSource> firstExpected = Collections.singletonList(firstSource);
        doReturn(firstExpected).when(loader).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && "first.properties".equals(arr[0])), eq(1), eq(mockClassLoader));
        // Second call setup
        ConfigSource secondSource = mock(ConfigSource.class);
        List<ConfigSource> secondExpected = Collections.singletonList(secondSource);
        doReturn(secondExpected).when(loader).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && "second.properties".equals(arr[0])), eq(2), eq(mockClassLoader));
        // ---- WHEN: first call ----
        List<ConfigSource> firstResult = loader.loadConfigSources("first.properties", 1, mockClassLoader);
        // ---- THEN: first call ----
        assertSame(firstExpected, firstResult, "First call should return its stubbed list");
        verify(loader, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && "first.properties".equals(arr[0])), eq(1), eq(mockClassLoader));
        // ---- WHEN: second call ----
        List<ConfigSource> secondResult = loader.loadConfigSources("second.properties", 2, mockClassLoader);
        // ---- THEN: second call ----
        assertSame(secondExpected, secondResult, "Second call should return its own stubbed list");
        verify(loader, times(1)).loadConfigSources(argThat((String[] arr) -> arr != null && arr.length == 1 && "second.properties".equals(arr[0])), eq(2), eq(mockClassLoader));
        // Ensure no extra interactions occurred.
        verifyNoMoreInteractions(loader);
    }
}
