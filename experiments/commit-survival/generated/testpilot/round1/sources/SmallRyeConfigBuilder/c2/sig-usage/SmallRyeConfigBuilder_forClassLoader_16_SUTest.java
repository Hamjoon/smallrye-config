package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_16_SUTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act: invoke the method under test
        builder.forClassLoader(mockClassLoader);

        // Assert: the builder must have stored the supplied ClassLoader.
        // The field is private, so we locate it via reflection.
        java.lang.reflect.Field classLoaderField = null;
        for (java.lang.reflect.Field f : builder.getClass().getDeclaredFields()) {
            if (ClassLoader.class.isAssignableFrom(f.getType())) {
                classLoaderField = f;
                break;
            }
        }
        assertNotNull("Unable to locate ClassLoader field inside SmallRyeConfigBuilder", classLoaderField);
        classLoaderField.setAccessible(true);
        Object storedClassLoader = classLoaderField.get(builder);
        assertSame("SmallRyeConfigBuilder should retain the ClassLoader passed to forClassLoader()", 
                   mockClassLoader, storedClassLoader);
    }
}
