package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code getConfig()} method of {@link SmallRyeConfigProviderResolver}.
 * The method should delegate to {@code getConfig(ClassLoader)} using the current
 * thread context class loader.
 */
public class SmallRyeConfigProviderResolver_getConfig_1_SBTest {

    @Test
    public void testGetConfig() {
        // Arrange: create a spy of the resolver and a mock Config to be returned
        SmallRyeConfigProviderResolver resolver = Mockito.spy(new SmallRyeConfigProviderResolver());
        Config mockConfig = Mockito.mock(Config.class);

        // Stub the protected/public getConfig(ClassLoader) method to return the mock Config
        Mockito.doReturn(mockConfig).when(resolver).getConfig(Mockito.any(ClassLoader.class));

        // Capture the current thread context class loader for verification
        ClassLoader expectedClassLoader = Thread.currentThread().getContextClassLoader();

        // Act: invoke the no‑arg getConfig()
        Config result = resolver.getConfig();

        // Assert: the result should be the mock Config we stubbed
        assertSame("The returned Config should be the one provided by the stubbed method", mockConfig, result);

        // Verify that getConfig(ClassLoader) was called exactly once with the expected class loader
        Mockito.verify(resolver, Mockito.times(1)).getConfig(expectedClassLoader);
    }
}
