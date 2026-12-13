package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptorFactories_26_SBTest {

    @Test
    public void testWithInterceptorFactories() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock two interceptor factories
        ConfigSourceInterceptorFactory factory1 = Mockito.mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factory2 = Mockito.mock(ConfigSourceInterceptorFactory.class);

        // Apply the factories to the builder
        builder.withInterceptorFactories(factory1, factory2);

        // Use reflection to obtain the private 'interceptors' list from the builder
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder);

        // Verify that both factories have been wrapped and added
        assertEquals("Two interceptor wrappers should be present", 2, interceptors.size());

        // Each element should be an instance of the private inner class InterceptorWithPriority
        for (Object wrapper : interceptors) {
            assertNotNull("Wrapper must not be null", wrapper);
            String className = wrapper.getClass().getSimpleName();
            assertTrue("Wrapper class name should contain 'InterceptorWithPriority'",
                    className.contains("InterceptorWithPriority"));
        }

        // Additionally, verify that the original factories are stored inside the wrappers
        // (the private field is named 'factory' in the inner class)
        for (int i = 0; i < interceptors.size(); i++) {
            Object wrapper = interceptors.get(i);
            Field factoryField = wrapper.getClass().getDeclaredField("factory");
            factoryField.setAccessible(true);
            Object storedFactory = factoryField.get(wrapper);
            if (i == 0) {
                assertSame("First wrapper should contain factory1", factory1, storedFactory);
            } else {
                assertSame("Second wrapper should contain factory2", factory2, storedFactory);
            }
        }
    }
}
