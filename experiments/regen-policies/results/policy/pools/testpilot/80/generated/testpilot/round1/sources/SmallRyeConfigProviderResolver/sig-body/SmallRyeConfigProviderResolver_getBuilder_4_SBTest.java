package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getBuilder()}.
 */
public class SmallRyeConfigProviderResolver_getBuilder_4_SBTest {

    @Test
    public void testGetBuilder() throws Exception {
        // Obtain a resolver instance (the class has a public no‑arg constructor)
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First builder
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("Builder should not be null", builder1);
        assertTrue("Builder should be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Second builder – should be a new instance, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotSame("Each call to getBuilder() must return a new builder instance", builder1, builder2);

        // Verify that default interceptors have been added.
        // The SmallRyeConfigBuilder keeps its interceptors in a private List field named "interceptors".
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder1);

        assertNotNull("Interceptors list should be initialized", interceptors);
        assertFalse("Default interceptors should have been added (list must not be empty)", interceptors.isEmpty());
    }
}
