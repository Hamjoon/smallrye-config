package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_36_SBTest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Obtain the private field that holds the mappings builder
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("mappingsBuilder should not be null", mappingsBuilder);

        // Determine the field that stores the ignored paths inside the mappings builder.
        // In SmallRye Config the builder keeps a Set<String> called ignoredPaths (or ignoredPath).
        Field ignoredSetField;
        try {
            ignoredSetField = mappingsBuilder.getClass().getDeclaredField("ignoredPaths");
        } catch (NoSuchFieldException e) {
            // fallback to the alternative name used in some versions
            ignoredSetField = mappingsBuilder.getClass().getDeclaredField("ignoredPath");
        }
        ignoredSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> ignoredPaths = (Set<String>) ignoredSetField.get(mappingsBuilder);
        assertNotNull("ignored paths set should be initialised", ignoredPaths);
        assertTrue("ignored paths set should be initially empty", ignoredPaths.isEmpty());

        // Call the method under test
        String pathToIgnore = "my.ignore.path";
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(pathToIgnore);

        // Verify fluent API – the same instance is returned
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Verify that the path has been recorded as ignored
        assertTrue("ignored paths should contain the supplied path after withMappingIgnore",
                ignoredPaths.contains(pathToIgnore));
    }
}
