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
        // Obtain a resolver instance – the class has a public no‑arg constructor.
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("The first builder must not be null", builder1);
        // The concrete builder class name should contain 'Builder' – a simple sanity check.
        assertThat("Builder class name should contain 'Builder'",
                builder1.getClass().getSimpleName(), Matchers.containsString("Builder"));

        // Second builder instance – should be a distinct object.
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotNull("The second builder must not be null", builder2);
        assertNotSame("Two successive calls to getBuilder() must return different instances",
                builder1, builder2);
    }
}
