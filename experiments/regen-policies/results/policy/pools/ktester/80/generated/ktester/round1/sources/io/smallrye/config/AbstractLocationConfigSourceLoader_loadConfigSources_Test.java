package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.AdditionalMatchers.aryEq;
import java.net.URL;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_Test {

    /**
     * the spy we will use to verify delegation
     */
    @InjectMocks
    TestLoader loader;

    /**
     * a fresh spy created before each test
     */
    TestLoader spyLoader;

    /**
     * a minimal concrete implementation of the abstract class
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // not used in the overload test – return a dummy mock if ever called
            return mock(ConfigSource.class);
        }
        // The other protected helpers are left with the default implementation from the abstract class.
        // They will not be exercised because the overload delegates directly to
        // loadConfigSources(String[], int) which we stub in the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a Mockito spy of the concrete loader so we can stub the protected method
        spyLoader = spy(new TestLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up for these unit tests
        spyLoader = null;
    }

    static Stream<Arguments> nullLocationOrdinalProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(-123), Arguments.of(5));
    }

    static Stream<Arguments> emptyAndWhitespaceLocationProvider() {
        return Stream.of(Arguments.of("", 0), Arguments.of("   ", 1));
    }

    static Stream<Arguments> ordinalEdgeValuesProvider() {
        return Stream.of(Arguments.of("config.yml", -1), Arguments.of("config.yml", Integer.MAX_VALUE), Arguments.of("config.yml", Integer.MIN_VALUE));
    }

    static Stream<Arguments> locationArrayContentProvider() {
        return Stream.of(Arguments.of("file1.properties", 5), Arguments.of("path/to/config.json", 10));
    }

    @Test
    void loadConfigSources_singleLocation_delegatesCorrectly() {
        // GIVEN
        String location = "my-config.properties";
        int ordinal = 123;
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        // stub the protected overload that receives a String[] array
        doReturn(expected).when(spyLoader).loadConfigSources(eq(new String[] { location }), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual, "The returned list should be the one provided by the stubbed method");
        // Verify that the protected method was called exactly once with the right arguments
        verify(spyLoader, times(1)).loadConfigSources(eq(new String[] { location }), eq(ordinal));
    }

    @Test
    void loadConfigSources_nullLocation_delegatesWithNullArray() {
        // GIVEN
        String location = null;
        int ordinal = 456;
        List<ConfigSource> expected = Collections.emptyList();
        // stub the protected overload that receives a null array
        doReturn(expected).when(spyLoader).loadConfigSources(isNull(String[].class), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual, "When location is null the delegate should receive a null array");
        verify(spyLoader, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
    }

    /**
     * 1️⃣ Null location with a variety of ordinal values
     */
    @ParameterizedTest(name = "[{index}] null location, ordinal={1}")
    @MethodSource("nullLocationOrdinalProvider")
    void loadConfigSources_nullLocation_variousOrdinals(Integer ordinal) {
        // GIVEN
        String location = null;
        List<ConfigSource> expected = Collections.emptyList();
        doReturn(expected).when(spyLoader).loadConfigSources(isNull(String[].class), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual);
        verify(spyLoader, times(1)).loadConfigSources(isNull(String[].class), eq(ordinal));
    }

    /**
     * 2️⃣ Empty string and whitespace‑only location values
     */
    @ParameterizedTest(name = "[{index}] location=\"{0}\", ordinal={1}")
    @MethodSource("emptyAndWhitespaceLocationProvider")
    void loadConfigSources_emptyOrWhitespaceLocation(String location, int ordinal) {
        // GIVEN
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        String[] expectedArray = new String[] { location };
        doReturn(expected).when(spyLoader).loadConfigSources(aryEq(expectedArray), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual);
        verify(spyLoader, times(1)).loadConfigSources(aryEq(expectedArray), eq(ordinal));
    }

    /**
     * 3️⃣ Ordinal edge values (negative, MAX_VALUE, MIN_VALUE) with a valid location
     */
    @ParameterizedTest(name = "[{index}] location=\"{0}\", ordinal={1}")
    @MethodSource("ordinalEdgeValuesProvider")
    void loadConfigSources_ordinalEdgeValues(String location, int ordinal) {
        // GIVEN
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        String[] expectedArray = new String[] { location };
        doReturn(expected).when(spyLoader).loadConfigSources(aryEq(expectedArray), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual);
        verify(spyLoader, times(1)).loadConfigSources(aryEq(expectedArray), eq(ordinal));
    }

    /**
     * 4️⃣ Verification that the exact location string is placed into the array
     */
    @ParameterizedTest(name = "[{index}] location=\"{0}\", ordinal={1}")
    @MethodSource("locationArrayContentProvider")
    void loadConfigSources_locationArrayContentVerification(String location, int ordinal) {
        // GIVEN
        List<ConfigSource> expected = Collections.singletonList(mock(ConfigSource.class));
        String[] expectedArray = new String[] { location };
        // Stub the protected method and capture the array argument via aryEq matcher
        doReturn(expected).when(spyLoader).loadConfigSources(aryEq(expectedArray), eq(ordinal));
        // WHEN
        List<ConfigSource> actual = spyLoader.loadConfigSources(location, ordinal);
        // THEN
        assertSame(expected, actual);
        verify(spyLoader, times(1)).loadConfigSources(aryEq(expectedArray), eq(ordinal));
    }
}
