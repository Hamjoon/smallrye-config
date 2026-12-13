package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getInterceptors()}.
 */
public class SmallRyeConfigBuilder_getInterceptors_47_STest {

    @Test
    public void testGetInterceptors() {
        // Create a builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock two interceptor factories
        ConfigSourceInterceptorFactory factoryDefault = Mockito.mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryHigh = Mockito.mock(ConfigSourceInterceptorFactory.class);

        // Add the factories – one with an explicit default priority, one with a higher priority
        // The SmallRyeConfigBuilder API does not provide a no‑arg overload in this version,
        // so we supply the default priority (100) explicitly.
        builder.addInterceptorFactory(factoryDefault, 100);   // default priority (usually 100)
        builder.addInterceptorFactory(factoryHigh, 300);      // explicit higher priority

        // Retrieve the list of interceptors
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();

        // Verify that both factories are present
        assertEquals("There should be exactly two interceptors registered", 2, interceptors.size());

        // The interceptor with the higher priority must appear first
        assertEquals("The interceptor with the higher priority should be first",
                factoryHigh, interceptors.get(0).getInterceptorFactory());
        assertEquals("The interceptor with the default priority should be second",
                factoryDefault, interceptors.get(1).getInterceptorFactory());

        // Verify the priorities themselves
        assertEquals("High‑priority interceptor should have priority 300",
                300, interceptors.get(0).getPriority());
        // The default priority is defined by SmallRyeConfigBuilder; we just check that it is lower than 300
        assertTrue("Default‑priority interceptor should have a lower priority than the high‑priority one",
                interceptors.get(1).getPriority() < 300);
    }
}
