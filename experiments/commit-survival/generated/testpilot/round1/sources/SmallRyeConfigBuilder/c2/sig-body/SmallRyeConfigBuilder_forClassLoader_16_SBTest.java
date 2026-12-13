package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_16_SBTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act: invoke forClassLoader
        SmallRyeConfigBuilder returnedBuilder = builder.forClassLoader(mockClassLoader);

        // Assert: the method returns the same builder instance
        assertSame("forClassLoader should return the same builder instance", builder, returnedBuilder);

        // Use reflection to verify that the private field 'classLoader' was set correctly
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object fieldValue = classLoaderField.get(builder);

        assertSame("The internal classLoader field should be set to the provided ClassLoader",
                mockClassLoader, fieldValue);
    }
}
