package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_19_STest {

    @Test
    public void testForClassLoader() throws Exception {
        // Create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {
            // no special behaviour needed
        };

        // Build a new SmallRyeConfigBuilder and set the custom ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.forClassLoader(customLoader);

        // The method should be fluent – it must return the same builder instance
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Use reflection to verify that the internal classLoader field was updated
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualLoader = classLoaderField.get(builder);

        assertSame("The builder's classLoader field should be the custom loader", customLoader, actualLoader);
    }
}
