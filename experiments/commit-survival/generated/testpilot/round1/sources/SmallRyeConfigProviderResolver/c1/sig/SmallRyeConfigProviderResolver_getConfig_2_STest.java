package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_STest {

    @Test
    public void testGetConfig() {
        // Create a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader for the test
        ClassLoader firstLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        ClassLoader secondLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };

        // First call should create a Config instance
        Config firstConfig = resolver.getConfig(firstLoader);
        assertNotNull("Config should not be null for a valid ClassLoader", firstConfig);

        // Subsequent call with the same ClassLoader should return the same Config instance
        Config secondConfigSameLoader = resolver.getConfig(firstLoader);
        assertSame("Subsequent calls with the same ClassLoader must return the same Config",
                firstConfig, secondConfigSameLoader);

        // A different ClassLoader must yield a different Config instance
        Config configDifferentLoader = resolver.getConfig(secondLoader);
        assertNotSame("Different ClassLoaders must produce different Config instances",
                firstConfig, configDifferentLoader);
    }
}
