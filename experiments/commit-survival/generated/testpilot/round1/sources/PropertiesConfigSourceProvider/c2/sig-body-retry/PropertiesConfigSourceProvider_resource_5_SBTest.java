package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Enumeration;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_resource_5_SBTest {

    @Test
    public void testResource() throws Exception {
        // Arrange
        final String expectedLocation = "test.properties";
        final ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // The provider implementation calls ClassLoader#getResources(String) during construction.
        // Stub this call to return an empty enumeration so that the code under test does not
        // encounter a NullPointerException.
        Enumeration<?> emptyResources = Collections.emptyEnumeration();
        Mockito.when(mockClassLoader.getResources(expectedLocation)).thenReturn(emptyResources);

        // Act
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(expectedLocation, mockClassLoader);

        // Assert – basic sanity
        assertNotNull("The provider must not be null", provider);
        assertTrue("The returned object must be a PropertiesConfigSourceProvider",
                provider instanceof PropertiesConfigSourceProvider);

        // Assert – internal state via reflection
        // location
        Field locationField = PropertiesConfigSourceProvider.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actualLocation = locationField.get(provider);
        assertEquals("Location field must match the supplied value", expectedLocation, actualLocation);

        // classLoader
        Field classLoaderField = PropertiesConfigSourceProvider.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualClassLoader = classLoaderField.get(provider);
        assertSame("ClassLoader field must be the same instance that was supplied", mockClassLoader, actualClassLoader);

        // optional flag (the third constructor argument is true)
        Field optionalField = PropertiesConfigSourceProvider.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        Object actualOptional = optionalField.get(provider);
        assertEquals("Optional flag must be true as per the static factory contract", Boolean.TRUE, actualOptional);
    }
}
