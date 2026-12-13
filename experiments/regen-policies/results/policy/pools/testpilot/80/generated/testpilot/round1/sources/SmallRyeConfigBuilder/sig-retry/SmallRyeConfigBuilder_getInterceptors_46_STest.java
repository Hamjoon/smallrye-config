package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#getInterceptors()}.
 *
 * The original test used API methods that are not present in the current version of
 * {@code SmallRyeConfigBuilder}.  This fixed version adapts to the available public API:
 *
 * <ul>
 *   <li>Uses {@link SmallRyeConfigBuilder#addInterceptorFactory(ConfigSourceInterceptorFactory)}
 *       (the overload without a priority argument).</li>
 *   <li>Accesses the {@code factory} and {@code priority} fields of the inner
 *       {@code InterceptorWithPriority} class via reflection, because the corresponding
 *       getter methods are not part of the public API.</li>
 * </ul>
 *
 * The test still verifies that:
 * <ol>
 *   <li>The interceptor list is never {@code null}.</li>
 *   <li>Adding a custom interceptor increases the list size by one.</li>
 *   <li>The added interceptor is the same instance that was supplied.</li>
 *   <li>The priority stored for the interceptor matches the default priority used by the
 *       builder (which is {@code 0} when the priority‑aware overload is unavailable).</li>
 * </ol>
 */
public class SmallRyeConfigBuilder_getInterceptors_46_STest {

    @Test
    public void testGetInterceptors() throws Exception {
        // 1. Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // 2. The list must never be null
        assertNotNull("Interceptor list should not be null", builder.getInterceptors());

        // 3. Capture the initial size (default interceptors that the builder registers)
        int initialSize = builder.getInterceptors().size();

        // 4. Create a mock interceptor factory and register it
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        builder.addInterceptorFactory(mockFactory); // overload without explicit priority

        // 5. Retrieve the list again and verify that the custom interceptor was added
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals("Interceptor list size should increase by one after adding a custom interceptor",
                initialSize + 1, interceptors.size());

        // 6. Locate the added interceptor in the list using reflection (no public getter available)
        SmallRyeConfigBuilder.InterceptorWithPriority added = null;
        for (SmallRyeConfigBuilder.InterceptorWithPriority i : interceptors) {
            Field factoryField = i.getClass().getDeclaredField("factory");
            factoryField.setAccessible(true);
            Object factoryValue = factoryField.get(i);
            if (factoryValue == mockFactory) {
                added = i;
                break;
            }
        }

        assertNotNull("Custom interceptor should be present in the list", added);

        // 7. Verify the stored priority (the builder uses a default priority of 0 when none is supplied)
        Field priorityField = added.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(added);
        assertEquals("Custom interceptor should retain the default priority (0) when added without an explicit priority",
                0, storedPriority);
    }
}
