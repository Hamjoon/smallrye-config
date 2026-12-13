package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_STest {

    @Test
    public void testGetBuilder() {
        // Obtain the resolver instance
        SmallRyeConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // Verify the resolver is not null and of the expected concrete type
        assertNotNull("Resolver instance should not be null", resolver);
        assertTrue("Resolver should be an instance of SmallRyeConfigProviderResolver",
                resolver instanceof SmallRyeConfigProviderResolver);

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("First builder should not be null", builder1);
        assertTrue("Builder should be a SmallRyeConfigBuilder", builder1 instanceof SmallRyeConfigBuilder);

        // Second builder instance – must be a distinct object
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("Second builder should not be null", builder2);
        assertNotSame("Each call to getBuilder() must return a new builder instance", builder1, builder2);
    }
}
