package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getBuilder()}.
 */
public class SmallRyeConfigProviderResolver_getBuilder_4_STest {

    @Test
    public void testGetBuilder() {
        // Obtain the singleton resolver instance (the static method returns the
        // generic ConfigProviderResolver, so we need to cast it to the concrete type)
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) SmallRyeConfigProviderResolver.instance();
        assertNotNull("Resolver instance must not be null", resolver);

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("First builder must not be null", builder1);
        assertThat("First builder must be a SmallRyeConfigBuilder",
                builder1, Matchers.instanceOf(SmallRyeConfigBuilder.class));

        // Second builder instance – should be a new object, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("Second builder must not be null", builder2);
        assertThat("Second builder must be a SmallRyeConfigBuilder",
                builder2, Matchers.instanceOf(SmallRyeConfigBuilder.class));
        assertNotSame("Two successive calls to getBuilder() must return distinct instances",
                builder1, builder2);
    }
}
