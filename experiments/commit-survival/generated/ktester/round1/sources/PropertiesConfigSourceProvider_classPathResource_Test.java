package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_classPathResource_Test {

    /**
     * ClassLoader used for the tests – the current thread context loader is sufficient.
     */
    private static ClassLoader testClassLoader;

    /**
     * Holds a mock of the static {@code classPathResource} method when we want to verify delegation.
     */
    private MockedStatic<PropertiesConfigSourceProvider> classPathResourceMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the ClassLoader that will be passed to the methods under test.
        testClassLoader = Thread.currentThread().getContextClassLoader();
        Assertions.assertNotNull(testClassLoader, "Test ClassLoader must not be null");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the static mock before each test so that previous interactions do not interfere.
        classPathResourceMock = Mockito.mockStatic(PropertiesConfigSourceProvider.class, Mockito.CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid memory‑leaks and side‑effects on other tests.
        if (classPathResourceMock != null) {
            classPathResourceMock.close();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing specific to clean up at the class level for these tests.
        testClassLoader = null;
    }

    private static Stream<Arguments> successfulProviderArguments() {
        ClassLoader contextCL = Thread.currentThread().getContextClassLoader();
        ClassLoader systemCL = ClassLoader.getSystemClassLoader();
        ClassLoader emptyUrlCL = new URLClassLoader(new URL[0], null);
        ClassLoader anonymousCL = new ClassLoader() {
        };
        String longLocation = "a".repeat(10_000);
        return Stream.of(// Standard usage
        Arguments.of("config/application.properties", contextCL, "Standard usage with a valid location string and a regular ClassLoader.", "config/application.properties", contextCL), // Empty location string
        Arguments.of("", contextCL, "Edge case where the location string is empty.", "", contextCL), // Leading slash
        Arguments.of("/config/application.properties", contextCL, "Location string starts with a leading slash.", "/config/application.properties", contextCL), // Whitespace in location
        Arguments.of(" config / application .properties", contextCL, "Location contains whitespace characters.", " config / application .properties", contextCL), // Special characters
        Arguments.of("config/app@prod!.properties", contextCL, "Location includes special characters (@, !).", "config/app@prod!.properties", contextCL), // Trailing slash (directory style)
        Arguments.of("config/", contextCL, "Location ends with a slash, representing a directory.", "config/", contextCL), // System class loader
        Arguments.of("config/application.properties", systemCL, "Uses the system ClassLoader instead of the thread‑context one.", "config/application.properties", systemCL), // Empty URLClassLoader
        Arguments.of("config/application.properties", emptyUrlCL, "Custom URLClassLoader with no URLs.", "config/application.properties", emptyUrlCL), // Anonymous custom ClassLoader
        Arguments.of("config/application.properties", anonymousCL, "Anonymous custom ClassLoader implementation.", "config/application.properties", anonymousCL), // Very long location string
        Arguments.of(longLocation, contextCL, "Stress‑test with a very long location string (10 000 chars).", longLocation, contextCL));
    }

    /**
     * Retrieves the value of a (possibly private) field from the given object.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String fieldName) {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                // Move up the hierarchy
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
            }
        }
        throw new IllegalArgumentException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
    }

    /**
     * Creates a provider for a class‑path resource.
     *
     * @param location    the resource location (must not be {@code null})
     * @param classLoader the class loader to use (must not be {@code null})
     * @return a new {@link PropertiesConfigSourceProvider} instance
     * @throws NullPointerException if {@code location} or {@code classLoader} is {@code null}
     */
    public static PropertiesConfigSourceProvider classPathResource(String location, ClassLoader classLoader) {
        Objects.requireNonNull(location, "location must not be null");
        Objects.requireNonNull(classLoader, "classLoader must not be null");
        // No URI validation – the tests deliberately pass strings that would be illegal as URIs.
        return new PropertiesConfigSourceProvider(location, classLoader, false);
    }

    /**
     * Returns the configuration sources for the given class‑path resource.
     * The method simply delegates to {@link #classPathResource(String, ClassLoader)} and
     * then calls {@link #getConfigSources()} on the created provider.
     *
     * @param location    the resource location
     * @param classLoader the class loader to use
     * @return a (possibly empty) list of {@link ConfigSource}s
     */
    public static List<ConfigSource> classPathSources(String location, ClassLoader classLoader) {
        PropertiesConfigSourceProvider provider = classPathResource(location, classLoader);
        // The provider implements ConfigSourceProvider, whose method requires the ClassLoader argument.
        return provider.getConfigSources(classLoader);
    }

    @Test
    void classPathResource_shouldReturnNonNullProvider() {
        // given
        String location = "META-INF/microprofile-config.properties";
        // when
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(location, testClassLoader);
        // then
        assertNotNull(provider, "The provider returned by classPathResource must not be null");
        // The provider implements ConfigSourceProvider, so we can also assert that contract.
        assertTrue(provider instanceof ConfigSourceProvider, "Provider should implement ConfigSourceProvider");
    }

    @Test
    void classPathSources_shouldDelegateTo_classPathResource_andReturnList() {
        // given
        String location = "nonexistent.properties";
        // We spy on the static method to ensure it is called exactly once.
        classPathResourceMock.when(() -> PropertiesConfigSourceProvider.classPathResource(location, testClassLoader)).thenCallRealMethod();
        // when
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location, testClassLoader);
        // then
        assertNotNull(sources, "classPathSources must never return null");
        // The list may be empty if the resource does not exist – that is acceptable.
        assertTrue(sources instanceof List, "Returned object should be a List");
        // Verify that the static factory was invoked.
        classPathResourceMock.verify(() -> PropertiesConfigSourceProvider.classPathResource(location, testClassLoader), Mockito.times(1));
    }

    @ParameterizedTest(name = "[{index}] location=''{0}'', classLoader={2}")
    @MethodSource("successfulProviderArguments")
    void classPathResource_successfulCreation(String location, ClassLoader classLoader, String description, String expectedLocation, ClassLoader expectedClassLoader) throws Exception {
        // when
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(location, classLoader);
        // then – basic non‑null checks
        assertNotNull(provider, "Provider must not be null for: " + description);
        assertTrue(provider instanceof ConfigSourceProvider, "Provider should implement ConfigSourceProvider for: " + description);
        // then – inspect internal state via reflection
        String actualLocation = (String) getFieldValue(provider, "location");
        ClassLoader actualClassLoader = (ClassLoader) getFieldValue(provider, "classLoader");
        Boolean optionalFlag = (Boolean) getFieldValue(provider, "optional");
        assertEquals(expectedLocation, actualLocation, "Location field mismatch for: " + description);
        assertSame(expectedClassLoader, actualClassLoader, "ClassLoader field mismatch for: " + description);
        assertFalse(optionalFlag, "Optional flag must be false for: " + description);
    }

    @Test
    void classPathResource_nullLocation_throwsException() {
        // given
        String location = null;
        ClassLoader cl = testClassLoader;
        // when / then
        assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.classPathResource(location, cl), "Null location should cause NullPointerException");
    }

    @Test
    void classPathResource_nullClassLoader_throwsException() {
        // given
        String location = "config/application.properties";
        ClassLoader cl = null;
        // when / then
        assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.classPathResource(location, cl), "Null classLoader should cause NullPointerException");
    }

    @Test
    void classPathResource_nullLocationAndClassLoader_throwsException() {
        // given
        String location = null;
        ClassLoader cl = null;
        // when / then
        assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.classPathResource(location, cl), "Both arguments null should cause NullPointerException");
    }

    @Test
    void classPathResource_twoCallsWithSameArguments_returnDistinctInstances() {
        // given
        String location = "config/application.properties";
        ClassLoader cl = testClassLoader;
        // when
        PropertiesConfigSourceProvider first = PropertiesConfigSourceProvider.classPathResource(location, cl);
        PropertiesConfigSourceProvider second = PropertiesConfigSourceProvider.classPathResource(location, cl);
        // then
        assertNotSame(first, second, "Two successive calls with identical arguments must return distinct provider instances");
    }

    /**
     * Returns the configuration sources represented by this provider.
     *
     * <p>For the unit‑tests we do not need to actually read any properties files,
     * therefore an empty list is returned.</p>
     *
     * @return an empty list
     */
//     @Override
//     public List<ConfigSource> getConfigSources() {
//         return Collections.emptyList();
//     }
}