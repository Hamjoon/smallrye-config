package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getBuilder()}.
 */
public class SmallRyeConfigProviderResolver_getBuilder_4_SBUTest {

    @Test
    public void testGetBuilder() throws Exception {
        // Obtain a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("The builder returned by getBuilder() must not be null", builder1);
        assertTrue("The builder must be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Second builder instance – should be a new object, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotSame("Each call to getBuilder() should return a distinct builder instance",
                builder1, builder2);

        // Verify that the builder has at least one default interceptor.
        // The builder keeps its interceptors in a private List; we access it via reflection
        // to keep the test independent of the builder's public API.
        java.lang.reflect.Method getInterceptors = SmallRyeConfigBuilder.class
                .getDeclaredMethod("getInterceptors");
        getInterceptors.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<Object> interceptors = (java.util.List<Object>) getInterceptors.invoke(builder1);
        assertThat("The builder should contain default interceptors", interceptors,
                Matchers.not(Matchers.empty()));
    }
}
