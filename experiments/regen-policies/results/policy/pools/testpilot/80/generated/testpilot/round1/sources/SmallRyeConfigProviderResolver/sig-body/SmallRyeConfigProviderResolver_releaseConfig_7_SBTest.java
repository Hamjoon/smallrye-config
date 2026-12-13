package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Create a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader so we can identify the entry in the internal map
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());

        // Trigger creation of a Config for the custom ClassLoader – this populates the internal map
        resolver.getConfig(customClassLoader);
        
        // Access the private field that holds the map of ClassLoader -> Config
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, ?> configsMap = (Map<ClassLoader, ?>) mapField.get(resolver);

        // Verify that the map contains an entry for the (real) ClassLoader
        assertTrue("Config should be cached for the custom ClassLoader before release",
                configsMap.containsKey(customClassLoader));

        // Call the method under test
        resolver.releaseConfig(customClassLoader);

        // After release, the entry must be removed
        assertFalse("Config should be removed from the cache after release",
                configsMap.containsKey(customClassLoader));
    }
}
