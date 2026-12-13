package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code getConfig()} method of {@link SmallRyeConfigProviderResolver}.
 * The method should delegate to {@code getConfig(ClassLoader)} using the
 * thread‑context class loader.
 */
public class SmallRyeConfigProviderResolver_getConfig_1_SBTest {

    /**
     * Verifies that {@code SmallRyeConfigProviderResolver#getConfig()}
     * forwards the call to {@code getConfig(ClassLoader)} with the current
     * thread context class loader and returns the Config instance supplied
     * by that method.
     */
    @Test
    public void testGetConfig() {
        // Arrange: a mock Config that will be returned by the overridden method
        Config mockConfig = Mockito.mock(Config.class);

        // A concrete subclass that records the ClassLoader it receives
        class TestResolver extends SmallRyeConfigProviderResolver {
            ClassLoader receivedClassLoader;
            Config configToReturn;

            @Override
            public Config getConfig(ClassLoader classLoader) {
                this.receivedClassLoader = classLoader;
                return configToReturn;
            }
        }

        TestResolver resolver = new TestResolver();
        resolver.configToReturn = mockConfig;

        // Act: invoke the no‑arg getConfig()
        Config result = resolver.getConfig();

        // Assert: the returned Config is the mock we supplied
        assertSame("The Config returned by getConfig() should be the one supplied by getConfig(ClassLoader)",
                mockConfig, result);

        // Assert: the ClassLoader passed to getConfig(ClassLoader) is the thread‑context one
        ClassLoader expectedCl = Thread.currentThread().getContextClassLoader();
        assertSame("The ClassLoader passed to getConfig(ClassLoader) should be the thread context ClassLoader",
                expectedCl, resolver.receivedClassLoader);
    }
}
