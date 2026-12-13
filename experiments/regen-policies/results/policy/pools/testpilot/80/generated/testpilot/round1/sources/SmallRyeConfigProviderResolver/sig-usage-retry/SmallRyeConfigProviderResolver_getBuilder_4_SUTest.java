package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the resolver (it is a singleton in SmallRye)
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();

        // Cast to the SmallRye specific implementation to access getBuilder()
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // First call – should return a non‑null builder of the expected type
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("The first builder returned by getBuilder() must not be null", builder1);
        assertTrue("The builder should be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Second call – must return a *new* builder instance, not the same object
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("The second builder returned by getBuilder() must not be null", builder2);
        assertNotSame("Two successive calls to getBuilder() must produce distinct builder instances",
                builder1, builder2);
    }
}
