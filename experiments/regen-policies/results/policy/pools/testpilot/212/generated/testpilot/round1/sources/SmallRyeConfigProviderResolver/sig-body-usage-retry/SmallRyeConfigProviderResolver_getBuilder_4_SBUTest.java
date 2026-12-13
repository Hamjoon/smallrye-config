package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import javax.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SBUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the resolver singleton via the public API (returns ConfigProviderResolver)
        ConfigProviderResolver genericResolver = SmallRyeConfigProviderResolver.instance();

        // Cast it to the SmallRye implementation so we can call getBuilder()
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) genericResolver;

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("First builder should not be null", builder1);
        assertTrue("Builder should be an instance of SmallRyeConfigBuilder", builder1 instanceof SmallRyeConfigBuilder);

        // Second builder instance – should be a fresh object, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("Second builder should not be null", builder2);
        assertNotSame("Each call to getBuilder() must return a new builder instance", builder1, builder2);
    }
}
