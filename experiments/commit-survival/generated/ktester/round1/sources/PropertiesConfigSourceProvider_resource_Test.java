package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.stream.Stream;

class PropertiesConfigSourceProvider_resource_Test {

    /**
     * Temporary file that will hold a simple properties document used by the tests.
     */
    private static Path tempPropertiesFile;

    /**
     * The location string that will be passed to {@code PropertiesConfigSourceProvider.resource}.
     */
    private static String location;

    /**
     * System class‑loader used for the tests.
     */
    private static ClassLoader classLoader;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // create a temporary properties file with a single entry
        tempPropertiesFile = Files.createTempFile("test", ".properties");
        Files.writeString(tempPropertiesFile, "my.prop=hello\n" + "another.prop=world\n");
        // the location accepted by the provider can be a simple file path
        location = tempPropertiesFile.toAbsolutePath().toString();
        // use the system class‑loader (any class‑loader works for this test)
        classLoader = ClassLoader.getSystemClassLoader();
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete the temporary file created for the tests.
        if (tempPropertiesFile != null) {
            Files.deleteIfExists(tempPropertiesFile);
        }
    }

    private static Stream<Arguments> validProviderArguments() {
        ClassLoader ctxLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader sysLoader = ClassLoader.getSystemClassLoader();
        ClassLoader urlLoader = new URLClassLoader(new URL[0], null);
        String longLocation = "a".repeat(10_000) + ".properties";
        return Stream.of(Arguments.of("config/app.properties", ctxLoader, "Happy‑path test – normal location with context class‑loader"), Arguments.of("", ctxLoader, "Edge case – empty location string"), Arguments.of("   config/app.properties   ", ctxLoader, "Location contains leading/trailing whitespace"), Arguments.of("config/../app.properties", ctxLoader, "Location includes path‑traversal segments"), Arguments.of("config/app.properties?param=1", ctxLoader, "Location looks like a URL with a query part"), Arguments.of("config/app", ctxLoader, "Location without a .properties suffix"), Arguments.of("config/.properties", ctxLoader, "Location with an empty base name before the extension"), Arguments.of(longLocation, ctxLoader, "Very long location string (10 000 ‘a’ characters)"), Arguments.of("config/app.properties", sysLoader, "Using the system class loader"), Arguments.of("config/app.properties", urlLoader, "Custom URLClassLoader with null parent"));
    }

    private static Stream<Arguments> invalidProviderArguments() {
        ClassLoader ctxLoader = Thread.currentThread().getContextClassLoader();
        return Stream.of(Arguments.of(null, ctxLoader, "Null location – should cause an exception"), Arguments.of("config/app.properties", null, "Null ClassLoader – should cause an exception"));
    }

    /**
     * Walks the class hierarchy to find a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field getDeclaredFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    void resourceShouldCreateProviderThatLoadsPropertiesFromGivenLocation() {
        // given – the static factory method is called with the temporary file location
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(location, classLoader);
        assertNotNull(provider, "The provider returned by resource() must not be null");
        // when – we ask the provider for its ConfigSource list
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        // then – at least one ConfigSource must be present and it must contain the properties we wrote
        assertNotNull(sources, "The list of ConfigSources must not be null");
        assertFalse(sources.isEmpty(), "The provider should have loaded at least one ConfigSource");
        // Find a ConfigSource that contains the key we inserted.
        ConfigSource matchingSource = sources.stream().filter(cs -> cs.getValue("my.prop") != null).findFirst().orElse(null);
        assertNotNull(matchingSource, "A ConfigSource containing the key 'my.prop' should have been loaded");
        assertEquals("hello", matchingSource.getValue("my.prop"), "The value of 'my.prop' must match the content of the temporary properties file");
        assertEquals("world", matchingSource.getValue("another.prop"), "The second property must also be correctly loaded");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validProviderArguments")
    void resourceCreatesProviderWithCorrectInternalState(String loc, ClassLoader loader, String description) throws Exception {
        // when
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(loc, loader);
        // then – provider must be non‑null
        assertNotNull(provider, "Factory must return a non‑null provider");
        // Use reflection to read the three private fields defined in the superclass.
        Field locationField = getDeclaredFieldRecursively(provider.getClass(), "location");
        Field classLoaderField = getDeclaredFieldRecursively(provider.getClass(), "classLoader");
        Field optionalField = getDeclaredFieldRecursively(provider.getClass(), "optional");
        locationField.setAccessible(true);
        classLoaderField.setAccessible(true);
        optionalField.setAccessible(true);
        assertEquals(loc, locationField.get(provider), "Location field must match the argument");
        assertSame(loader, classLoaderField.get(provider), "ClassLoader field must be the same instance supplied");
        assertEquals(Boolean.TRUE, optionalField.get(provider), "Optional flag must be true for the static factory");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidProviderArguments")
    void resourceRejectsNullArguments(String loc, ClassLoader loader, String description) {
        // The implementation is expected to throw a NullPointerException (or IllegalArgumentException)
        // when either argument is null. We assert NullPointerException as the most common choice.
        assertThrows(NullPointerException.class, () -> PropertiesConfigSourceProvider.resource(loc, loader), "Factory must reject null arguments");
    }
}
