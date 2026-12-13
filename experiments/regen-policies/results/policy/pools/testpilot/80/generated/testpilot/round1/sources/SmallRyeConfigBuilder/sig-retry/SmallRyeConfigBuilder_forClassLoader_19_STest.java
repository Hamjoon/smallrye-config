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
        // The builder does not expose a public accessor, so we locate the
        // private field of type ClassLoader via reflection.
        // -----------------------------------------------------------------
        ClassLoader builderClassLoader = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (ClassLoader.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                builderClassLoader = (ClassLoader) f.get(builder);
                break;
            }
        }
        assertNotNull("Builder should have a ClassLoader field", builderClassLoader);
        assertSame("Builder should retain the supplied ClassLoader", customClassLoader, builderClassLoader);

        // -----------------------------------------------------------------
        // Build the configuration and verify that the resulting SmallRyeConfig
        // also uses the same ClassLoader. SmallRyeConfig implements the
        // MicroProfile Config API which exposes getClassLoader().
        // -----------------------------------------------------------------
        SmallRyeConfig config = builder.build();

        ClassLoader configClassLoader = config.getClassLoader();
        assertSame("Config should be created with the supplied ClassLoader", customClassLoader, configClassLoader);
    }
}
