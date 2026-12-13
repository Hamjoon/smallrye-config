package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_19_STest {

    @Test
    public void testForClassLoader() throws Exception {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new ClassLoader(SmallRyeConfigBuilder.class.getClassLoader()) {
            // No special behaviour – we only need a unique instance to compare against
        };

        // Obtain a builder that is configured to use the custom ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(customClassLoader);

        // -----------------------------------------------------------------
        // Verify that the builder really stores the supplied ClassLoader.
        // The builder does not expose a public accessor, so we use reflection
        // to read the private field that holds the ClassLoader.
        // -----------------------------------------------------------------
        Field builderClField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        builderClField.setAccessible(true);
        Object builderClassLoader = builderClField.get(builder);
        assertSame("Builder should retain the supplied ClassLoader", customClassLoader, builderClassLoader);

        // -----------------------------------------------------------------
        // Build the configuration and verify that the resulting SmallRyeConfig
        // also uses the same ClassLoader. Again we reach into the private field
        // because SmallRyeConfig does not expose it publicly.
        // -----------------------------------------------------------------
        SmallRyeConfig config = builder.build();

        Field configClField = SmallRyeConfig.class.getDeclaredField("classLoader");
        configClField.setAccessible(true);
        Object configClassLoader = configClField.get(config);
        assertSame("Config should be created with the supplied ClassLoader", customClassLoader, configClassLoader);
    }
}
