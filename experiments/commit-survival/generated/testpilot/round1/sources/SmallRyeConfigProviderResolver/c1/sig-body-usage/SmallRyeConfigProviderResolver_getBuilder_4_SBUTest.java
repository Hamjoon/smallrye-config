package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SBUTest {

    @Test
    public void testGetBuilder() {
        // Obtain the singleton resolver instance
        SmallRyeConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // Retrieve a builder from the resolver
        SmallRyeConfigBuilder builder = resolver.getBuilder();

        // Basic sanity checks
        assertNotNull("Builder should not be null", builder);
        assertTrue("Builder should be an instance of SmallRyeConfigBuilder",
                builder instanceof SmallRyeConfigBuilder);

        // The default implementation adds default interceptors – calling the method again must be safe
        // (i.e., it should not throw an exception)
        builder.addDefaultInterceptors();

        // Build a configuration to ensure the builder is functional
        SmallRyeConfig config = builder.build();

        assertNotNull("Config built from the builder should not be null", config);
    }
}
