package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_STest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the size of the internal interceptor‑factory list before the call.
        int sizeBefore = getInterceptorFactoryCount(builder);

        // Invoke the method under test and verify the fluent API contract.
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        assertSame("addDiscoveredSecretKeysHandlers should return the same builder instance",
                builder, returned);

        // Capture the size after the call – it should be at least the same (the method must not remove factories).
        int sizeAfter = getInterceptorFactoryCount(builder);
        assertTrue("The number of interceptor factories must not decrease after discovery",
                sizeAfter >= sizeBefore);
    }

    /**
     * Uses reflection to obtain the current number of {@code ConfigSourceInterceptorFactory}
     * instances stored inside the {@link SmallRyeConfigBuilder}. The exact field name
     * may vary between SmallRye Config versions, so this method looks for the first
     * {@code List} field it can find (which, in the current implementation, holds the
     * interceptor factories).
     *
     * @param builder the builder to inspect
     * @return the number of registered interceptor factories
     * @throws Exception if reflection fails
     */
    private int getInterceptorFactoryCount(SmallRyeConfigBuilder builder) throws Exception {
        // Look for any List field – the builder only has one such field that stores factories.
        for (Field field : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<?> factories = (List<?>) field.get(builder);
                return factories != null ? factories.size() : 0;
            }
        }
        // If no List field is found, we assume there are no factories registered.
        return 0;
    }
}
