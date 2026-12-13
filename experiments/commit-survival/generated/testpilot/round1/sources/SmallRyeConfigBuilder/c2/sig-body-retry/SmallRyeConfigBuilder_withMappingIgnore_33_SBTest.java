package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_33_SBTest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignoredPath = "my.test.path";

        // Act
        builder.withMappingIgnore(ignoredPath);

        // -----------------------------------------------------------------
        // The implementation stores ignored paths inside a private field
        // called "mappingsBuilder". That builder, in turn, holds a Set<String>
        // (the exact name is not part of the public API).  We use reflection
        // to obtain the Set and verify that the supplied path was recorded.
        // -----------------------------------------------------------------
        // 1. Access the private "mappingsBuilder" field of SmallRyeConfigBuilder
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("mappingsBuilder should have been initialised", mappingsBuilder);

        // 2. Try to locate the Set<String> that stores the ignored paths.
        //    In the current SmallRye Config implementation the field is called
        //    either "ignored" or "ignoredPaths".  If those names change we fall
        //    back to a generic search for a Set that contains the path we added.
        Field ignoredSetField = null;

        // a) try the known field names
        String[] possibleNames = { "ignored", "ignoredPaths" };
        for (String name : possibleNames) {
            try {
                Field f = mappingsBuilder.getClass().getDeclaredField(name);
                if (Set.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Set<String> set = (Set<String>) f.get(mappingsBuilder);
                    if (set != null && set.contains(ignoredPath)) {
                        ignoredSetField = f;
                        break;
                    }
                }
            } catch (NoSuchFieldException ignored) {
                // continue with the next possible name
            }
        }

        // b) generic search – only if the known names did not work
        if (ignoredSetField == null) {
            for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
                if (Set.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(mappingsBuilder);
                    if (value instanceof Set) {
                        @SuppressWarnings("unchecked")
                        Set<String> set = (Set<String>) value;
                        if (set.contains(ignoredPath)) {
                            ignoredSetField = f;
                            break;
                        }
                    }
                }
            }
        }

        assertNotNull("Could not locate the Set<String> that stores ignored paths", ignoredSetField);

        // 3. Verify that the ignored path is present in the set
        @SuppressWarnings("unchecked")
        Set<String> ignoredPaths = (Set<String>) ignoredSetField.get(mappingsBuilder);
        assertTrue("Ignored paths should contain the path added via withMappingIgnore",
                ignoredPaths.contains(ignoredPath));
    }
}
