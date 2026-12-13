package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigProviderResolver_getBuilder_4_SUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the singleton resolver instance (the static method returns the
        // generic ConfigProviderResolver interface, so we need to cast it)
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();
        assertNotNull("Resolver instance should not be null", genericResolver);

        // Cast to the concrete SmallRye implementation to access getBuilder()
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("First builder should not be null", builder1);
        assertThat("First builder should be a SmallRyeConfigBuilder",
                builder1, Matchers.instanceOf(SmallRyeConfigBuilder.class));

        // Second builder instance – should be a distinct object
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("Second builder should not be null", builder2);
        assertThat("Second builder should be a SmallRyeConfigBuilder",
                builder2, Matchers.instanceOf(SmallRyeConfigBuilder.class));

        // Verify that each call returns a new builder instance
        assertNotSame("Each call to getBuilder() must return a new instance",
                builder1, builder2);
    }
}
