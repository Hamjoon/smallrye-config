package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SBUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the resolver instance via the static accessor.
        // The static method returns the generic ConfigProviderResolver,
        // so we need to cast it to the SmallRye specific implementation.
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // First builder
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("The first builder must not be null", builder1);
        assertTrue("The first builder must be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Second builder – should be a new instance, not the same object
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("The second builder must not be null", builder2);
        assertTrue("The second builder must be an instance of SmallRyeConfigBuilder",
                builder2 instanceof SmallRyeConfigBuilder);
        assertNotSame("Two successive calls to getBuilder() must return distinct objects",
                builder1, builder2);
    }
}
