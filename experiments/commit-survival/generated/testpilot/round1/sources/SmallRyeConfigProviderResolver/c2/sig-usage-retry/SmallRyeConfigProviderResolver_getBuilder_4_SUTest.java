package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the singleton resolver instance (the API returns the generic type)
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();

        // Cast to the SmallRye implementation to access the SmallRye‑specific API
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // Retrieve a builder from the resolver
        SmallRyeConfigBuilder builder = resolver.getBuilder();

        // The builder must not be null
        assertNotNull("getBuilder() should return a non‑null builder", builder);

        // The returned object must be an instance of SmallRyeConfigBuilder
        assertTrue("Returned builder should be of type SmallRyeConfigBuilder",
                builder instanceof SmallRyeConfigBuilder);

        // Verify that the builder is a fresh instance on each call (optional sanity check)
        SmallRyeConfigBuilder secondBuilder = resolver.getBuilder();
        assertNotSame("Each call to getBuilder() should return a new builder instance",
                builder, secondBuilder);
    }
}
