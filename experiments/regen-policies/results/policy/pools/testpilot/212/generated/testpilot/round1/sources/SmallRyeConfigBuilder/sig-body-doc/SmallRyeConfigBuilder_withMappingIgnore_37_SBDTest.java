package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_37_SBDTest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act – call the method under test and keep the returned instance
        SmallRyeConfigBuilder returned = builder.withMappingIgnore("foo.bar");

        // Assert – the method must be fluent
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal MappingsBuilder
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("Internal mappingsBuilder should not be null", mappingsBuilder);

        // Find a Set<String> field that holds the ignored paths
        Field ignoredSetField = null;
        for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<String> possibleSet = (Set<String>) f.get(mappingsBuilder);
                if (possibleSet != null && possibleSet.contains("foo.bar")) {
                    ignoredSetField = f;
                    break;
                }
            }
        }

        assertNotNull("An internal Set<String> containing the ignored path should exist", ignoredSetField);
        @SuppressWarnings("unchecked")
        Set<String> ignoredPaths = (Set<String>) ignoredSetField.get(mappingsBuilder);
        assertTrue("Ignored paths should contain the supplied path", ignoredPaths.contains("foo.bar"));
    }
}
