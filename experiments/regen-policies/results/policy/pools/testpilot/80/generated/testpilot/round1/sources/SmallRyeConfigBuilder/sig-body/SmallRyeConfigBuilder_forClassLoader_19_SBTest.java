package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_19_SBTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act
        SmallRyeConfigBuilder returned = builder.forClassLoader(mockClassLoader);

        // Assert that the same builder instance is returned
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Use reflection to verify that the internal classLoader field was set correctly
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualClassLoader = classLoaderField.get(builder);

        assertSame("The classLoader field should be set to the provided ClassLoader",
                mockClassLoader, actualClassLoader);
    }
}
