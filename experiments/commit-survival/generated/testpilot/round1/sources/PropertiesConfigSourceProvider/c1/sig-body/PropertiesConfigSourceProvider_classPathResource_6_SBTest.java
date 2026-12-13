package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code classPathResource(String, ClassLoader)} factory method of
 * {@link PropertiesConfigSourceProvider}. The test verifies that the returned
 * instance contains the supplied location and class loader and that the
 * internal {@code optional} flag is set to {@code false} (as required by the
 * implementation contract).
 */
public class PropertiesConfigSourceProvider_classPathResource_6_SBTest {

    @Test
    public void testClassPathResource() throws Exception {
        // Arrange
        final String location = "test.properties";
        final ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(location, mockClassLoader);

        // Assert – basic non‑null check
        assertNotNull("Provider must not be null", provider);

        // Use reflection to inspect the three constructor arguments that the
        // factory method forwards to the private constructor.
        Class<?> providerClass = provider.getClass();

        Field locationField = null;
        Field classLoaderField = null;
        Field optionalField = null;

        for (Field f : providerClass.getDeclaredFields()) {
            if (f.getType() == String.class && locationField == null) {
                locationField = f;
            } else if (f.getType() == ClassLoader.class && classLoaderField == null) {
                classLoaderField = f;
            } else if (f.getType() == boolean.class && optionalField == null) {
                optionalField = f;
            }
        }

        // Verify that the expected fields were found
        assertNotNull("String location field not found", locationField);
        assertNotNull("ClassLoader field not found", classLoaderField);
        assertNotNull("boolean optional field not found", optionalField);

        // Make them accessible and compare values
        locationField.setAccessible(true);
        classLoaderField.setAccessible(true);
        optionalField.setAccessible(true);

        assertEquals("Location field should match the supplied value",
                location, locationField.get(provider));
        assertEquals("ClassLoader field should match the supplied mock",
                mockClassLoader, classLoaderField.get(provider));
        assertEquals("Optional flag must be false as per factory contract",
                false, optionalField.get(provider));
    }
}
