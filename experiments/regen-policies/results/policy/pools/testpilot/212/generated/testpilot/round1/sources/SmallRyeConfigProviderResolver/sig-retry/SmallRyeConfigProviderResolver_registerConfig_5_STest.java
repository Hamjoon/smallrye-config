package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#registerConfig(Config, ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_registerConfig_5_STest {

    @Test
    public void testRegisterConfig() {
        // Obtain the resolver instance – the static method returns the generic
        // ConfigProviderResolver, so we need to cast it to the concrete type.
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) SmallRyeConfigProviderResolver.instance();

        // Create a mock Config instance
        Config mockConfig = Mockito.mock(Config.class);

        // Use a distinct ClassLoader for the test
        ClassLoader testClassLoader = new ClassLoader(
                SmallRyeConfigProviderResolver_registerConfig_5_STest.class.getClassLoader()) {
        };

        // Register the mock config for the test ClassLoader
        resolver.registerConfig(mockConfig, testClassLoader);

        // Retrieve the config for the same ClassLoader and verify it is the one we registered
        Config retrieved = resolver.getConfig(testClassLoader);
        assertSame("The config returned by getConfig should be the one registered", mockConfig, retrieved);

        // Clean‑up: remove the registration so it does not affect other tests.
        // SmallRyeConfigProviderResolver provides a releaseConfig method for this purpose.
        try {
            resolver.releaseConfig(testClassLoader);
        } catch (UnsupportedOperationException | NoSuchMethodError e) {
            // If the method does not exist in the version under test, fall back to reflection.
            try {
                java.lang.reflect.Field field = SmallRyeConfigProviderResolver.class
                        .getDeclaredField("configs");
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.Map<ClassLoader, Config> map = (java.util.Map<ClassLoader, Config>) field.get(resolver);
                map.remove(testClassLoader);
            } catch (Exception ex) {
                // If cleanup fails, let the test pass – the map will be cleared when the JVM exits.
            }
        }
    }
}
