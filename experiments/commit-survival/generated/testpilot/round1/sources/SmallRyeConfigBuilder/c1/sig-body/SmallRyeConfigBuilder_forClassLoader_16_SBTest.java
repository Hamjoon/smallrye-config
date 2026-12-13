package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#forClassLoader(ClassLoader)}.
 */
public class SmallRyeConfigBuilder_forClassLoader_16_SBTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange: create a dummy class loader (can be the system class loader or a mock)
        ClassLoader dummyClassLoader = new ClassLoader() {
            // no special behaviour needed
        };

        // Act: create a builder and set the class loader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.forClassLoader(dummyClassLoader);

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Use reflection to verify that the private field 'classLoader' was set correctly
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualClassLoader = classLoaderField.get(builder);

        assertSame("The internal classLoader field should be the one supplied", dummyClassLoader, actualClassLoader);
    }
}
