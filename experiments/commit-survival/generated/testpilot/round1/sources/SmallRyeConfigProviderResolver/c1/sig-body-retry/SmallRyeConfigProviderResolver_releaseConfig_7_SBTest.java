package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code releaseConfig(ClassLoader)} method of {@link SmallRyeConfigProviderResolver}.
 * The test verifies that a configuration associated with a given {@link ClassLoader}
 * is removed from the internal {@code configsForClassLoader} map after the method is invoked.
 *
 * <p>
 * The original test invoked {@code resolver.getConfig(cl)} which triggers the
 * {@code ServiceLoader} mechanism and caused a {@code ServiceConfigurationError}
 * because the {@code ServiceLoaderConfigSourceInterceptor} implementation is not
 * present on the test classpath. To avoid this problem we manually insert a dummy
 * entry into the private {@code configsForClassLoader} map using reflection.
 * This allows us to test the {@code releaseConfig} logic without depending on
 * any external service providers.
 * </p>
 */
public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Arrange: create a resolver and manually insert a dummy config for the current class loader
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Access the private map that stores the configs per class loader
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Object> configMap = (Map<ClassLoader, Object>) mapField.get(resolver);

        // Insert a dummy config entry using the real class loader as the key
        ClassLoader realCl = resolver.getRealClassLoader(cl);
        configMap.put(realCl, new Object());

        // Verify that the map now contains exactly one entry for the (real) class loader
        assertEquals("Map should contain exactly one entry after manual insertion", 1, configMap.size());
        assertTrue("Map should contain the current class loader as a key",
                configMap.containsKey(realCl));

        // Act: release the config for the same class loader
        resolver.releaseConfig(cl);

        // Assert: the map should be empty after releaseConfig
        assertEquals("Map should be empty after releaseConfig()", 0, configMap.size());
    }
}
