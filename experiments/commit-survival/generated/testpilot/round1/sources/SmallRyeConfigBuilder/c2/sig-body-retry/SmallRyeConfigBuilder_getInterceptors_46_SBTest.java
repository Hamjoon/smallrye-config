package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getInterceptors()}.
 */
public class SmallRyeConfigBuilder_getInterceptors_46_SBTest {

    @Test
    public void testGetInterceptors() {
        // Create a fresh builder – it should start with no interceptors.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> initial = builder.getInterceptors();
        assertTrue("Builder should start with an empty interceptor list", initial.isEmpty());

        // Add a mock interceptor factory with the default priority (0).
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        // The builder API expects a priority argument when adding an interceptor.
        builder.addInterceptor(mockFactory, 0);

        // Retrieve the list again and verify its contents.
        List<SmallRyeConfigBuilder.InterceptorWithPriority> afterAdd = builder.getInterceptors();
        assertEquals("Exactly one interceptor should be present after adding", 1, afterAdd.size());

        SmallRyeConfigBuilder.InterceptorWithPriority entry = afterAdd.get(0);
        // The stored factory must be the same instance we added.
        assertSame("Stored interceptor factory must be the mock we added", mockFactory, entry.getInterceptorFactory());
        // The default priority for addInterceptor is defined as 0 in the builder implementation.
        assertEquals("Default priority should be 0", 0, entry.getPriority());
    }
}
