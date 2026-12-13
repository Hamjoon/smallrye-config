package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_STest {

    private static final String INTERCEPTORS_PROP = "smallrye.config.source.interceptors";
    private String originalInterceptorsValue;

    @Before
    public void setUp() {
        // Preserve any existing value so we can restore it later
        originalInterceptorsValue = System.getProperty(INTERCEPTORS_PROP);
        // Disable loading of ConfigSourceInterceptor implementations that are not present on the classpath
        System.setProperty(INTERCEPTORS_PROP, "");
    }

    @After
    public void tearDown() {
        // Restore the original property value (or clear it if it was not set)
        if (originalInterceptorsValue != null) {
            System.setProperty(INTERCEPTORS_PROP, originalInterceptorsValue);
        } else {
            System.clearProperty(INTERCEPTORS_PROP);
        }
    }

    @Test
    public void testGetConfig() {
        // Create a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use distinct ClassLoaders for the test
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
