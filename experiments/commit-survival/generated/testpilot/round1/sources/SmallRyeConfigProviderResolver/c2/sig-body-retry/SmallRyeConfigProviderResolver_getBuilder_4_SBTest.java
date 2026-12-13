package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getBuilder_4_SBTest {

    @Test
    public void testGetBuilder() throws Exception {
        // Obtain a resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First builder instance
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        assertNotNull("Builder should not be null", builder1);
        assertTrue("Builder should be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Second builder instance – should be a new object, not the same as the first one
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        assertNotSame("Each call to getBuilder() must return a new builder instance", builder1, builder2);

        // Ensure the default interceptors are added to the builder.
        // SmallRyeConfigBuilder provides a public method for this purpose.
        builder1.addDefaultInterceptors();

        // Verify that default interceptors have been added.
        // SmallRyeConfigBuilder keeps its interceptors in a private List field named "interceptors".
        // We use reflection to inspect that list.
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder1);
        assertNotNull("Interceptors list should be initialised", interceptors);
        assertFalse("Default interceptors should have been added (list must not be empty)", interceptors.isEmpty());
    }
}
