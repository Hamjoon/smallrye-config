package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_18_SBTest {

    // MicroProfile Config priority constants (fallback values)
    private static final int PRIORITY_LIBRARY = 200;
    private static final int PRIORITY_APPLICATION = 100;
    private static final int PRIORITY_FRAMEWORK = 300;

    @Test
    public void testGetDefaultInterceptors() {
        // Build the configuration builder and obtain the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<?> interceptors = builder.getDefaultInterceptors();

        // The method should return exactly five interceptors
        assertEquals("Expected five default interceptors", 5, interceptors.size());

        // Expected priorities in the order they are added in the source code
        int[] expectedPriorities = new int[] {
                PRIORITY_LIBRARY + 200,          // Profile interceptor
                PRIORITY_LIBRARY + 200 - 1,      // Relocate interceptor
                PRIORITY_LIBRARY + 300,          // Expression interceptor
                PRIORITY_LIBRARY + 100,          // Secret‑keys config interceptor
                PRIORITY_LIBRARY + 250           // Logging interceptor
        };

        // Create a very permissive mock of ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        // All calls to proceed(String) return null (no config values)
        Mockito.when(mockContext.proceed(Mockito.anyString())).thenReturn(null);
        // iterateNames returns an empty iterator
        Mockito.when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // Verify each interceptor entry
        for (int i = 0; i < interceptors.size(); i++) {
            Object entry = interceptors.get(i);
            assertTrue("Interceptor entry should be an InterceptorWithPriority",
                    entry instanceof SmallRyeConfigBuilder.InterceptorWithPriority);
            SmallRyeConfigBuilder.InterceptorWithPriority iwp =
                    (SmallRyeConfigBuilder.InterceptorWithPriority) entry;

            // Check the priority matches the expected value
            OptionalInt priorityOpt = iwp.getPriority();
            assertTrue("Priority must be present", priorityOpt.isPresent());
            assertEquals("Unexpected priority at index " + i,
                    expectedPriorities[i], priorityOpt.getAsInt());

            // The factory must produce a non‑null interceptor when invoked
            ConfigSourceInterceptor interceptor = iwp.getInterceptor(mockContext);
            assertNotNull("Interceptor factory returned null at index " + i, interceptor);
        }
    }
}
