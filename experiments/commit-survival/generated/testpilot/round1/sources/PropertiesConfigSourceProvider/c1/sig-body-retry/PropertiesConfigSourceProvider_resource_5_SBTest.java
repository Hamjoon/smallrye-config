package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_resource_5_SBTest {

    @Test
    public void testResource() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock ClassLoader that pretends to find a resource
        // ------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // create a temporary (empty) properties file so that the provider can read it
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("# empty properties file for test\n");
        }

        // URL that points to the temporary file
        URL tempUrl = tempFile.toURI().toURL();

        // make the mock return an enumeration containing the URL when getResources is called
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(tempUrl));
        Mockito.when(mockClassLoader.getResources("test.properties")).thenReturn(resources);

        // also make getResourceAsStream return an empty stream (the provider may call it)
        Mockito.when(mockClassLoader.getResourceAsStream("test.properties"))
               .thenReturn(new ByteArrayInputStream(new byte[0]));

        // ------------------------------------------------------------
        // Act – invoke the static factory method
        // ------------------------------------------------------------
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource("test.properties", mockClassLoader);

        // ------------------------------------------------------------
        // Assert – the provider must be non‑null
        // ------------------------------------------------------------
        assertNotNull("The provider must not be null", provider);

        // ------------------------------------------------------------
        // Use reflection to verify that the constructor arguments were stored correctly.
        // ------------------------------------------------------------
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
