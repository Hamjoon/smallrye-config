package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.List;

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

        // Register the default interceptors – the builder does not add them automatically.
        builder1.addDefaultInterceptors();

        // Verify that the builder now has at least one interceptor.
        Method getInterceptors = SmallRyeConfigBuilder.class
                .getDeclaredMethod("getInterceptors");
        getInterceptors.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) getInterceptors.invoke(builder1);
        assertThat("The builder should contain default interceptors after addDefaultInterceptors()",
                interceptors, Matchers.not(Matchers.empty()));
    }
}
