package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_19_SBTest {

    @Test
    public void testForClassLoader() {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act
        SmallRyeConfigBuilder returnedBuilder = builder.forClassLoader(mockClassLoader);

        // Assert: the method returns the same builder instance
        assertSame("forClassLoader should return the same builder instance", builder, returnedBuilder);

        // Assert: the internal classLoader field is set to the supplied ClassLoader
        try {
            Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object actualClassLoader = classLoaderField.get(builder);
            assertSame("classLoader field should be set to the provided ClassLoader", mockClassLoader, actualClassLoader);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on SmallRyeConfigBuilder failed: " + e);
        }
    }
}
