package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_STest {

    @Test
    public void testGetBuilder() {
        // The static `instance()` method is declared in the parent interface
        // (ConfigProviderResolver) and returns that type.  Cast it to the concrete
        // SmallRye implementation so we can call the SmallRye‑specific methods.
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();
        assertTrue("Resolver should be an instance of SmallRyeConfigProviderResolver",
                genericResolver instanceof SmallRyeConfigProviderResolver);
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("The first builder returned by getBuilder() must not be null", builder1);
        assertEquals("Builder class must be SmallRyeConfigBuilder",
                SmallRyeConfigBuilder.class, builder1.getClass());

        // Second builder instance – should be a new object, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("The second builder returned by getBuilder() must not be null", builder2);
        assertNotSame("Two successive calls to getBuilder() must return distinct builder instances",
                builder1, builder2);
    }
}
