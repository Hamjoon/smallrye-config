package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getBuilder()}.
 */
public class SmallRyeConfigProviderResolver_getBuilder_4_SUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the resolver (singleton instance) via the SPI type
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();
        assertNotNull("Resolver instance must not be null", resolver);

        // The concrete implementation is SmallRyeConfigProviderResolver, so cast it
        SmallRyeConfigProviderResolver smallResolver = (SmallRyeConfigProviderResolver) resolver;

        // First builder instance
        SmallRyeConfigBuilder builder1 = smallResolver.getBuilder();
        assertNotNull("First builder must not be null", builder1);
        assertThat("First builder must be a SmallRyeConfigBuilder",
                builder1, Matchers.instanceOf(SmallRyeConfigBuilder.class));

        // Second builder instance – should be a distinct object
        SmallRyeConfigBuilder builder2 = smallResolver.getBuilder();
        assertNotNull("Second builder must not be null", builder2);
        assertThat("Second builder must be a SmallRyeConfigBuilder",
                builder2, Matchers.instanceOf(SmallRyeConfigBuilder.class));

        // Verify that two calls produce different builder instances
        assertNotSame("Two calls to getBuilder() should return distinct instances", builder1, builder2);
    }
}
