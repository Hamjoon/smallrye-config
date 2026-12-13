package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_resource_5_SBTest {

    @Test
    public void testResource() throws Exception {
        // Arrange – a mock ClassLoader (its behaviour is irrelevant for this test)
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act – invoke the static factory method
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource("test.properties", mockClassLoader);

        // Assert – the provider must be non‑null
        assertNotNull("The provider must not be null", provider);

        // Use reflection to verify that the constructor arguments were stored correctly.
        Class<?> clazz = provider.getClass();

        Field locationField = null;
        Field classLoaderField = null;
        Field optionalField = null;

        for (Field f : clazz.getDeclaredFields()) {
            if (f.getType() == String.class) {
                locationField = f;
            } else if (f.getType() == ClassLoader.class) {
                classLoaderField = f;
            } else if (f.getType() == boolean.class) {
                optionalField = f;
            }
        }

        assertNotNull("Location field not found", locationField);
        assertNotNull("ClassLoader field not found", classLoaderField);
        assertNotNull("Optional flag field not found", optionalField);

        locationField.setAccessible(true);
        classLoaderField.setAccessible(true);
        optionalField.setAccessible(true);

        assertEquals("test.properties", locationField.get(provider));
        assertEquals(mockClassLoader, classLoaderField.get(provider));
        assertTrue("The optional flag must be true", (Boolean) optionalField.get(provider));
    }
}
