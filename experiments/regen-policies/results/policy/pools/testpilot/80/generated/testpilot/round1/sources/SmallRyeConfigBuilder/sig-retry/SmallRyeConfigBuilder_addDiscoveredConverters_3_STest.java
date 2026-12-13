package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@code SmallRyeConfigBuilder#addDiscoveredConverters()} method.
 *
 * The test verifies two things:
 * <ul>
 *   <li>The method returns the same {@code SmallRyeConfigBuilder} instance (fluent API).</li>
 *   <li>After invoking the method the internal {@code converters} collection is non‑null
 *       and contains at least one element (the builder discovers the default converters).</li>
 * </ul>
 *
 * The test uses reflection to inspect the private {@code converters} field because the
 * builder does not expose it via a public API.
 */
public class SmallRyeConfigBuilder_addDiscoveredConverters_3_STest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a fresh builder – it should start with an empty converters collection.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private 'converters' field via reflection.
        Field convertersField = SmallRyeConfigBuilder.class.getDeclaredField("converters");
        convertersField.setAccessible(true);

        Object beforeObj = convertersField.get(builder);
        assertNotNull("Converters collection should be instantiated even before discovery", beforeObj);
        int sizeBefore = getSize(beforeObj);

        // Invoke the method under test.
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // Verify fluent return.
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // Re‑read the converters collection after discovery.
        Object afterObj = convertersField.get(builder);
        assertNotNull("Converters collection must not be null after discovery", afterObj);
        int sizeAfter = getSize(afterObj);

        // The size must have increased (or at least be non‑zero if defaults were already present).
        assertTrue("Converters collection should contain at least one element after discovery",
                sizeAfter > sizeBefore || sizeAfter > 0);
    }

    /**
     * Returns the size of the supplied object, which is expected to be either a {@link Collection}
     * or a {@link Map}. If it is neither, the test fails.
     */
    private static int getSize(Object obj) {
        if (obj instanceof Collection) {
            return ((Collection<?>) obj).size();
        }
        if (obj instanceof Map) {
            return ((Map<?, ?>) obj).size();
        }
        fail("Unexpected type for converters field: " + obj.getClass());
        return -1; // unreachable
    }
}
