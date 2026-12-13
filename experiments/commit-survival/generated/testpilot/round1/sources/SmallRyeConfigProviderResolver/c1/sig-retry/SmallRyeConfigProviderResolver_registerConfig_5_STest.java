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
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader testClassLoader = new ClassLoader(this.getClass().getClassLoader()) {
            // anonymous subclass just to have a distinct loader instance
        };

        // Act – register the config
        resolver.registerConfig(mockConfig, testClassLoader);

        // Assert – the same config instance is returned for the same class loader
        Config retrieved = resolver.getConfig(testClassLoader);
        assertSame("The config returned by getConfig must be the one that was registered",
                mockConfig, retrieved);

        // Clean‑up – release the config so that static state does not affect other tests
        resolver.releaseConfig(mockConfig);

        // Additional assertion – registering a null config must throw NPE
        try {
            resolver.registerConfig(null, testClassLoader);
            fail("Expected NullPointerException when registering a null Config");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
