package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_33_STest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignorePath = "my.ignore.path";

        // Act
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignorePath);

        // Assert – the method must be fluent
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Assert – the ignore path must be stored inside the builder.
        // The internal field name is not part of the public API, therefore we locate it via reflection.
        boolean found = false;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<String> set = (Set<String>) f.get(builder);
                if (set != null && set.contains(ignorePath)) {
                    found = true;
                    break;
                }
            }
        }
        assertTrue("The ignore path should be stored in a Set<String> field of the builder", found);
    }
}
