package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code getConfig()} method of {@link SmallRyeConfigProviderResolver}.
 * The method should delegate to {@code getConfig(ClassLoader)} using the current
 * thread context class loader and return the resulting {@link Config} instance.
 */
public class SmallRyeConfigProviderResolver_getConfig_1_SBTest {

    @Test
    public void testGetConfig() {
        // Arrange: create a mock Config and a spy of the resolver.
        Config mockConfig = Mockito.mock(Config.class);
        SmallRyeConfigProviderResolver resolver = Mockito.spy(new SmallRyeConfigProviderResolver());

        // Stub the overloaded getConfig(ClassLoader) to return the mock Config.
        Mockito.doReturn(mockConfig).when(resolver).getConfig(Mockito.any(ClassLoader.class));

        // Act: invoke the no‑arg getConfig().
        Config result = resolver.getConfig();

        // Assert: the result is the mock Config.
        assertSame("The Config returned by getConfig() should be the one provided by getConfig(ClassLoader)",
                mockConfig, result);

        // Verify that getConfig(ClassLoader) was called with the current thread's context class loader.
        ClassLoader expectedCl = Thread.currentThread().getContextClassLoader();
        Mockito.verify(resolver, Mockito.times(1)).getConfig(expectedCl);
    }
}
