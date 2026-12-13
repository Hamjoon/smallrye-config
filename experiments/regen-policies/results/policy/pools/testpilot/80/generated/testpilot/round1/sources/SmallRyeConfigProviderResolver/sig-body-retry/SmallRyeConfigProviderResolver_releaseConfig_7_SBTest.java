package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(ClassLoader)}.
 *
 * The original test invoked {@code resolver.getConfig(customClassLoader)} which caused a
 * {@code ServiceConfigurationError} because the {@code ConfigSourceInterceptor} provider could not be
 * found on the test classpath.  To keep the test focused on the behaviour of {@code releaseConfig}
 * we manually populate the internal cache instead of triggering the full configuration creation.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Create a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader so we can identify the entry in the internal map
        ClassLoader customClassLoader = new java.net.URLClassLoader(new java.net.URL[0], getClass().getClassLoader());

        // Access the private field that holds the map of ClassLoader -> Config
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Object> configsMap = (Map<ClassLoader, Object>) mapField.get(resolver);

        // Manually put a dummy entry for the custom ClassLoader.
        // The actual Config instance is irrelevant for this test – we only need a key to exist.
        configsMap.put(customClassLoader, null);

        // Verify that the map contains an entry for the custom ClassLoader before release
        assertTrue("Config should be cached for the custom ClassLoader before release",
                configsMap.containsKey(customClassLoader));

        // Call the method under test
        resolver.releaseConfig(customClassLoader);

        // After release, the entry must be removed
        assertFalse("Config should be removed from the cache after release",
                configsMap.containsKey(customClassLoader));
    }
}
