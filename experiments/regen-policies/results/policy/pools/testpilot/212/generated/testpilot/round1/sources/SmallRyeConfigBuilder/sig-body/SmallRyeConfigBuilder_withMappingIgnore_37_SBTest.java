package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_37_SBTest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignoredPath = "my.ignore";

        // Act
        builder.withMappingIgnore(ignoredPath);

        // Use reflection to obtain the private `mappingsBuilder` field
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("mappingsBuilder should not be null after withMappingIgnore()", mappingsBuilder);

        // Find a Set field inside the mappingsBuilder that holds ignored paths
        Set<?> ignoredPaths = null;
        for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<Object> candidate = (Set<Object>) f.get(mappingsBuilder);
                if (candidate != null && candidate.contains(ignoredPath)) {
                    ignoredPaths = candidate;
                    break;
                }
            }
        }

        // Assert that the ignored path was recorded
        assertNotNull("Ignored paths set should contain the path added via withMappingIgnore()", ignoredPaths);
        assertTrue("Ignored paths set must contain the specified path",
                ignoredPaths.contains(ignoredPath));
    }
}
