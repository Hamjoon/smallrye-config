package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getFactoryFor_3_SBTest {

    @Test
    public void testGetFactoryFor() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // Ensure the test runs without a SecurityManager (the default in most test environments)
        assertNull("SecurityManager should be null for this test", System.getSecurityManager());

        // Act
        SmallRyeConfigFactory factory = resolver.getFactoryFor(classLoader, false);

        // Assert
        // When no service providers are present, the resolver must return the default implementation.
        assertSame("Factory should be the default instance when no providers are found",
                SmallRyeConfigFactory.Default.INSTANCE, factory);
    }
}
