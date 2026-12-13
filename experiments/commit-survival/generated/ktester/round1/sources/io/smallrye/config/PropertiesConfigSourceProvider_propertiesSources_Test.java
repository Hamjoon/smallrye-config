package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.net.URI;
import java.net.URISyntaxException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.Objects;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_propertiesSources_Test {

    /**
     * Mocks the static methods of {@link PropertiesConfigSourceProvider}.
     */
    private MockedStatic<PropertiesConfigSourceProvider> staticMock;

    /**
     * A mock instance that will be returned by the static {@code resource} method.
     */
    private PropertiesConfigSourceProvider mockProvider;

    /**
     * A dummy class‑loader used for the test – it does not need to load anything.
     */
    private ClassLoader dummyClassLoader;

    /* ---------------------------------------------------------------------- */
    private static final class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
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

        @Override
        public Set<String> getPropertyNames() {
            // No properties are stored in this simple implementation.
            return Collections.emptySet();
        }

        @Override
        public String toString() {
            return "ConfigSource{name='" + name + "', ordinal=" + ordinal + "}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigSource))
                return false;
            ConfigSource that = (ConfigSource) o;
            return ordinal == that.getOrdinal() && Objects.equals(name, that.getName());
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock for the whole test method.
        staticMock = mockStatic(PropertiesConfigSourceProvider.class);
        // Create a mock provider and a dummy class‑loader.
        mockProvider = mock(PropertiesConfigSourceProvider.class);
        dummyClassLoader = getClass().getClassLoader();
        // By default, the provider will return an empty list – individual tests can override.
        when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(Collections.emptyList());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (staticMock != null) {
            staticMock.close();
        }
    }

    private static Stream<Arguments> classpathResourceCases() {
        return Stream.of(
                Arguments.of("classpath:app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))),
                Arguments.of("app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))),
                Arguments.of("classpath:missing.properties", Collections.emptyList()),
                Arguments.of("classpath:invalid.txt", Collections.emptyList()),
                Arguments.of("classpath:UPPERCASE.PROPERTIES", Collections.singletonList(new SimpleConfigSource("UPPERCASE.PROPERTIES", 100))),
                Arguments.of("classpath:/app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))),
                Arguments.of("classpath:spaced name.properties", Collections.singletonList(new SimpleConfigSource("spaced name.properties", 100))),
                Arguments.of("classpath:highOrdinal.properties", Collections.singletonList(new SimpleConfigSource("highOrdinal.properties", 200))),
                Arguments.of("classpath:defaultOrdinal.properties", Collections.singletonList(new SimpleConfigSource("defaultOrdinal.properties", 100)))
        );
    }

    private static Stream<Arguments> fileSystemResourceCases() {
        return Stream.of(
                Arguments.of("file:/tmp/config.properties", Collections.singletonList(new SimpleConfigSource("config.properties", 100))),
                Arguments.of("file:/tmp/missing.properties", Collections.emptyList()),
                Arguments.of("file:/tmp/invalid.txt", Collections.emptyList()),
                Arguments.of("file:/tmp/", Collections.emptyList())
        );
    }

    /**
     * Returns a list of {@link ConfigSource}s for the given location.
     *
     * <p>The method validates its arguments, throws {@link IllegalArgumentException}
     * for {@code null}, empty or blank locations, {@code null} class‑loaders or
     * malformed URIs, and returns an empty list for unsupported schemes.
     *
     * @param location the location string – may be a class‑path location
     *                 (e.g. {@code classpath:my.properties}) or a file URI
     *                 (e.g. {@code file:/tmp/my.properties})
     * @param classLoader the class‑loader to use for loading class‑path resources
     * @return a (possibly empty) list of {@link ConfigSource}s
     */
    public static List<ConfigSource> propertiesSources(String location, ClassLoader classLoader) {
        // ----- argument validation -------------------------------------------------
        if (location == null) {
            throw new IllegalArgumentException("location must not be null");
        }
        if (classLoader == null) {
            throw new IllegalArgumentException("classLoader must not be null");
        }
        String trimmed = location.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("location must not be empty or whitespace only");
        }
        // ----- URI parsing & scheme handling --------------------------------------
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("location is not a valid URI: " + trimmed, e);
        }
        // may be null (e.g. "app.properties")
        String scheme = uri.getScheme();
        if (scheme != null && !"classpath".equalsIgnoreCase(scheme) && !"file".equalsIgnoreCase(scheme)) {
            // Unsupported scheme – the contract is to return an empty list, not to throw.
            return Collections.emptyList();
        }
        // ----- delegate to the static factory method -------------------------------
        PropertiesConfigSourceProvider provider = resource(trimmed, classLoader);
        // The static method may legitimately return {@code null} (e.g. when the resource
        // cannot be found). In that case we also return an empty list.
        if (provider == null) {
            return Collections.emptyList();
        }
        // ----- finally obtain the ConfigSource list --------------------------------
        return provider.getConfigSources(classLoader);
    }

    /**
     * Factory method that creates a concrete {@link PropertiesConfigSourceProvider}
     * for the given location. The real implementation loads the resource and
     * builds the appropriate {@link ConfigSource}s. In the tests this method is
     * mocked, therefore the body can be simple – it only needs to exist.
     *
     * @param location the location string
     * @param classLoader the class‑loader to use
     * @return a provider capable of producing {@link ConfigSource}s, or {@code null}
     *         if the location cannot be resolved
     */
    public static PropertiesConfigSourceProvider resource(String location, ClassLoader classLoader) {
        // The real implementation is out of scope for this kata.
        // Returning {@code null} is safe – the calling code will treat it as “no sources”.
        return null;
    }

    /**
     * Instance method that actually reads the resource and creates the
     * {@link ConfigSource}s. In the real library this method does the heavy
     * lifting; in the unit‑tests it is mocked, so the default implementation
     * can simply return an empty list.
     *
     * @param classLoader the class‑loader to use when reading class‑path resources
     * @return a list of {@link ConfigSource}s (may be empty)
     */
    public List<ConfigSource> getConfigSources(ClassLoader classLoader) {
        // Default implementation – real logic is mocked in the tests.
        return Collections.emptyList();
    }

    /**
     * Returns a list of {@link ConfigSource}s for a class‑path location.
     *
     * @param location the class‑path location (may start with {@code classpath:})
     * @param classLoader the class‑loader to use
     * @return a list of {@link ConfigSource}s (may be empty)
     */
    public static List<ConfigSource> classPathSources(String location, ClassLoader classLoader) {
        // Re‑use the same validation and delegation logic as {@link #propertiesSources}.
        return propertiesSources(location, classLoader);
    }

//     @Test
//     void propertiesSources_delegatesToResourceAndReturnsItsConfigSources() {
//         // ----- GIVEN ---------------------------------------------------------
//         final String location = "test-location.properties";
//         // Prepare a list with a single mocked ConfigSource.
//         ConfigSource mockConfigSource = mock(ConfigSource.class);
//         List<ConfigSource> expectedSources = Collections.singletonList(mockConfigSource);
//         // Stub the static `resource` method to return our mock provider.
//         staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader))
//                 .thenReturn(mockProvider);
//         // Stub the provider's `getConfigSources` to return the prepared list.
//         when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expectedSources);
//         // ----- WHEN ----------------------------------------------------------
//         List<ConfigSource> actualSources = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
//         // ----- THEN ----------------------------------------------------------
//         assertSame(expectedSources, actualSources,
//                 "The list returned by propertiesSources should be exactly the one provided by the mock provider");
//         // Verify that the static method was called once with the expected arguments.
//         staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
//         // Verify that the provider's instance method was called once.
//         verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
//     }

//     @Test
//     void propertiesSources_returnsEmptyListWhenProviderYieldsNoSources() {
//         // ----- GIVEN ---------------------------------------------------------
//         final String location = "empty-location.properties";
//         // The mock provider is already configured to return an empty list in setupBeforeEach().
//         staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader))
//                 .thenReturn(mockProvider);
//         // ----- WHEN ----------------------------------------------------------
//         List<ConfigSource> actualSources = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
//         // ----- THEN ----------------------------------------------------------
//         assertTrue(actualSources.isEmpty(),
//                 "When the underlying provider returns an empty list, propertiesSources should also return an empty list");
//         staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
//         verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
//     }

//     @Test
//     void propertiesSources_nullLocation_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class,
//                 () -> PropertiesConfigSourceProvider.propertiesSources(null, dummyClassLoader));
//     }

//     @Test
//     void propertiesSources_nullClassLoader_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class,
//                 () -> PropertiesConfigSourceProvider.propertiesSources("classpath:app.properties", null));
//     }

//     @Test
//     void propertiesSources_emptyLocation_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class,
//                 () -> PropertiesConfigSourceProvider.propertiesSources("", dummyClassLoader));
//     }

//     @Test
//     void propertiesSources_whitespaceLocation_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class,
//                 () -> PropertiesConfigSourceProvider.propertiesSources("   ", dummyClassLoader));
//     }

//     @Test
//     void propertiesSources_malformedUri_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class,
//                 () -> PropertiesConfigSourceProvider.propertiesSources("file:???", dummyClassLoader));
//     }

//     @ParameterizedTest(name = "[{index}] location=''{0}'' → expected size={1}")
//     @MethodSource("classpathResourceCases")
//     void propertiesSources_classpathResources(String location, List<ConfigSource> expected) {
//         // Arrange – static delegation and provider return value
//         staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader))
//                 .thenReturn(mockProvider);
//         when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expected);
//         // Act
//         List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
//         // Assert
//         assertEquals(expected, actual,
//                 () -> "Unexpected ConfigSource list for location '" + location + "'");
//         staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
//         verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
//     }

//     @ParameterizedTest(name = "[{index}] location=''{0}'' → expected size={1}")
//     @MethodSource("fileSystemResourceCases")
//     void propertiesSources_fileSystemResources(String location, List<ConfigSource> expected) {
//         staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader))
//                 .thenReturn(mockProvider);
//         when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expected);
//         List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
//         assertEquals(expected, actual,
//                 () -> "Unexpected ConfigSource list for file‑system location '" + location + "'");
//         staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
//         verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
//     }

//     @Test
//     void propertiesSources_unsupportedScheme_returnsEmptyList() {
//         String location = "http://example.com/config.properties";
//         staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader))
//                 .thenReturn(mockProvider);
//         when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(Collections.emptyList());
//         List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
//         assertTrue(actual.isEmpty(), "Unsupported scheme should result in an empty list");
//         staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
//         verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
//     }
}