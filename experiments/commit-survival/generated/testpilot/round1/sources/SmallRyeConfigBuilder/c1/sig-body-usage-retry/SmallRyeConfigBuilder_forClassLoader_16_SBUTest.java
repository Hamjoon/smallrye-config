package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#forClassLoader(ClassLoader)}.
 */
public class SmallRyeConfigBuilder_forClassLoader_16_SBUTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange: create a fresh builder and a distinct class loader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader customLoader = new ClassLoader(this.getClass().getClassLoader()) {
            // no extra behaviour – just a distinct instance
        };

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.forClassLoader(customLoader);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Assert 2: the private field 'classLoader' inside the builder is set correctly
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object fieldValue = classLoaderField.get(builder);
        assertSame("Builder's classLoader field should be the one supplied", customLoader, fieldValue);

        // Assert 3: a config built from this builder carries the same class loader
        SmallRyeConfig config = builder.build();

        // The SmallRyeConfig class does not expose a public getClassLoader() method,
        // so we verify the internal state via reflection.
        Field configClassLoaderField = SmallRyeConfig.class.getDeclaredField("classLoader");
        configClassLoaderField.setAccessible(true);
        Object configClassLoader = configClassLoaderField.get(config);
        assertSame("Config should expose the same class loader that was set on the builder",
                customLoader, configClassLoader);
    }
}
