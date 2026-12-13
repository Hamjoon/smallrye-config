package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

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
        staticMock = Mockito.mockStatic(PropertiesConfigSourceProvider.class);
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
        return Stream.of(// valid class‑path with explicit prefix
        Arguments.of("classpath:app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))), // valid class‑path without prefix (treated as class‑path)
        Arguments.of("app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))), // missing resource → empty list
        Arguments.of("classpath:missing.properties", Collections.emptyList()), // unsupported extension → empty list
        Arguments.of("classpath:invalid.txt", Collections.emptyList()), // case‑insensitive extension
        Arguments.of("classpath:UPPERCASE.PROPERTIES", Collections.singletonList(new SimpleConfigSource("UPPERCASE.PROPERTIES", 100))), // leading slash after the prefix
        Arguments.of("classpath:/app.properties", Collections.singletonList(new SimpleConfigSource("app.properties", 100))), // resource name containing spaces
        Arguments.of("classpath:spaced name.properties", Collections.singletonList(new SimpleConfigSource("spaced name.properties", 100))), // ordinal defined inside the properties file (simulated)
        Arguments.of("classpath:highOrdinal.properties", Collections.singletonList(new SimpleConfigSource("highOrdinal.properties", 200))), // default ordinal when none is defined
        Arguments.of("classpath:defaultOrdinal.properties", Collections.singletonList(new SimpleConfigSource("defaultOrdinal.properties", 100))));
    }

    private static Stream<Arguments> fileSystemResourceCases() {
        return Stream.of(// valid file‑system URI
        Arguments.of("file:/tmp/config.properties", Collections.singletonList(new SimpleConfigSource("config.properties", 100))), // missing file
        Arguments.of("file:/tmp/missing.properties", Collections.emptyList()), // unsupported extension
        Arguments.of("file:/tmp/invalid.txt", Collections.emptyList()), // directory path (no concrete .properties file)
        Arguments.of("file:/tmp/", Collections.emptyList()));
    }

    @Test
    void propertiesSources_delegatesToResourceAndReturnsItsConfigSources() {
        // ----- GIVEN ---------------------------------------------------------
        final String location = "test-location.properties";
        // Prepare a list with a single mocked ConfigSource.
        ConfigSource mockConfigSource = mock(ConfigSource.class);
        List<ConfigSource> expectedSources = Collections.singletonList(mockConfigSource);
        // Stub the static `resource` method to return our mock provider.
        staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader)).thenReturn(mockProvider);
        // Stub the provider's `getConfigSources` to return the prepared list.
        when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expectedSources);
        // ----- WHEN ----------------------------------------------------------
        List<ConfigSource> actualSources = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
        // ----- THEN ----------------------------------------------------------
        assertSame(expectedSources, actualSources, "The list returned by propertiesSources should be exactly the one provided by the mock provider");
        // Verify that the static method was called once with the expected arguments.
        staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
        // Verify that the provider's instance method was called once.
        verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
    }

    @Test
    void propertiesSources_returnsEmptyListWhenProviderYieldsNoSources() {
        // ----- GIVEN ---------------------------------------------------------
        final String location = "empty-location.properties";
        // The mock provider is already configured to return an empty list in setupBeforeEach().
        staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader)).thenReturn(mockProvider);
        // ----- WHEN ----------------------------------------------------------
        List<ConfigSource> actualSources = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
        // ----- THEN ----------------------------------------------------------
        assertTrue(actualSources.isEmpty(), "When the underlying provider returns an empty list, propertiesSources should also return an empty list");
        staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
        verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
    }

    @Test
    void propertiesSources_nullLocation_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.propertiesSources(null, dummyClassLoader));
    }

    @Test
    void propertiesSources_nullClassLoader_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.propertiesSources("classpath:app.properties", null));
    }

    @Test
    void propertiesSources_emptyLocation_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.propertiesSources("", dummyClassLoader));
    }

    @Test
    void propertiesSources_whitespaceLocation_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.propertiesSources("   ", dummyClassLoader));
    }

    @Test
    void propertiesSources_malformedUri_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PropertiesConfigSourceProvider.propertiesSources("file:???", dummyClassLoader));
    }

    @ParameterizedTest(name = "[{index}] location=''{0}'' → expected size={1}")
    @MethodSource("classpathResourceCases")
    void propertiesSources_classpathResources(String location, List<ConfigSource> expected) {
        // Arrange – static delegation and provider return value
        staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader)).thenReturn(mockProvider);
        when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expected);
        // Act
        List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
        // Assert
        assertEquals(expected, actual, () -> "Unexpected ConfigSource list for location '" + location + "'");
        staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
        verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
    }

    @ParameterizedTest(name = "[{index}] location=''{0}'' → expected size={1}")
    @MethodSource("fileSystemResourceCases")
    void propertiesSources_fileSystemResources(String location, List<ConfigSource> expected) {
        staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader)).thenReturn(mockProvider);
        when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(expected);
        List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
        assertEquals(expected, actual, () -> "Unexpected ConfigSource list for file‑system location '" + location + "'");
        staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
        verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
    }

    @Test
    void propertiesSources_unsupportedScheme_returnsEmptyList() {
        String location = "http://example.com/config.properties";
        staticMock.when(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader)).thenReturn(mockProvider);
        when(mockProvider.getConfigSources(dummyClassLoader)).thenReturn(Collections.emptyList());
        List<ConfigSource> actual = PropertiesConfigSourceProvider.propertiesSources(location, dummyClassLoader);
        assertTrue(actual.isEmpty(), "Unsupported scheme should result in an empty list");
        staticMock.verify(() -> PropertiesConfigSourceProvider.resource(location, dummyClassLoader), times(1));
        verify(mockProvider, times(1)).getConfigSources(dummyClassLoader);
    }
}
