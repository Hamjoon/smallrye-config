package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingKeys(java.util.Set)}.
 *
 * The original test accessed a private field called {@code mappingKeys} directly via reflection.
 * In the current implementation that field no longer exists (or has been renamed), which caused
 * a {@code NoSuchFieldException}.  To keep the test robust against such internal changes we
 * now look for *any* {@code Set<String>} field that holds the supplied keys instead of relying
 * on a specific field name.
 */
public class SmallRyeConfigBuilder_withMappingKeys_37_STest {

    @Test
    public void testWithMappingKeys() throws Exception {
        // Prepare a set of mapping keys
        Set<String> keys = new HashSet<>(Arrays.asList("my.key", "other.key"));

        // Create a new builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingKeys(keys);

        // The method must be fluent – it should return the same builder instance
        assertSame("withMappingKeys should return the same builder instance", builder, returned);

        // Verify that the internal state of the builder now contains the supplied keys.
        // Since the exact field name may change, we search for any Set<String> field that
        // matches the expected content.
        boolean matchingSetFound = false;

        for (Field field : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            // We are only interested in fields whose type is assignable from Set
            if (!Set.class.isAssignableFrom(field.getType())) {
                continue;
            }

            field.setAccessible(true);
            Object value = field.get(builder);

            if (value instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<String> stored = (Set<String>) value;
                if (keys.equals(stored)) {
                    matchingSetFound = true;
                    break;
                }
            }
        }

        assertTrue("The builder must store the exact set of mapping keys supplied", matchingSetFound);
    }
}
