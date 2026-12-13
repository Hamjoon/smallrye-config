package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link PropertiesConfigSourceProvider#classPathResource(String, ClassLoader)}.
 */
public class PropertiesConfigSourceProvider_classPathResource_6_SBTest {

    @Test
    public void testClassPathResource() throws Exception {
        // Arrange
        String expectedLocation = "my/config.properties";
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(expectedLocation, mockLoader);

        // Assert – basic sanity
        assertNotNull("Provider must not be null", provider);
        assertThat(provider, Matchers.instanceOf(PropertiesConfigSourceProvider.class));

        // Use reflection to verify the internal state (location, classLoader, optional)
        Field locationField = PropertiesConfigSourceProvider.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actualLocation = locationField.get(provider);
        assertEquals("Location field should match the supplied value", expectedLocation, actualLocation);

        Field loaderField = PropertiesConfigSourceProvider.class.getDeclaredField("classLoader");
        loaderField.setAccessible(true);
        Object actualLoader = loaderField.get(provider);
        assertSame("ClassLoader field should be the same instance that was passed", mockLoader, actualLoader);

        Field optionalField = PropertiesConfigSourceProvider.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        Object actualOptional = optionalField.get(provider);
        assertEquals("Optional flag must be false for classPathResource()", Boolean.FALSE, actualOptional);
    }
}
