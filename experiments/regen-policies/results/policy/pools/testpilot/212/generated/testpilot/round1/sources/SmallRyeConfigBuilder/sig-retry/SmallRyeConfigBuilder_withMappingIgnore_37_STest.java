package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_37_STest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignorePath = "my.ignore.path";

        // Act
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignorePath);

        // Assert – the method must be fluent
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Use reflection to locate the Set<String> field that stores the ignored mapping paths.
        // The exact field name may differ between versions, so we search for any Set<String> field.
        Field mappingIgnoreField = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                // Make the field accessible and inspect its generic type if possible.
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<String> candidate = (Set<String>) f.get(builder);
                if (candidate != null && candidate.contains(ignorePath)) {
                    mappingIgnoreField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the Set<String> field that holds mapping ignores", mappingIgnoreField);

        // Verify that the ignore path has indeed been recorded in that Set.
        @SuppressWarnings("unchecked")
        Set<String> mappingIgnores = (Set<String>) mappingIgnoreField.get(builder);
        assertNotNull("Mapping ignores set should have been initialised", mappingIgnores);
        assertTrue("Mapping ignores should contain the supplied path", mappingIgnores.contains(ignorePath));
    }
}
