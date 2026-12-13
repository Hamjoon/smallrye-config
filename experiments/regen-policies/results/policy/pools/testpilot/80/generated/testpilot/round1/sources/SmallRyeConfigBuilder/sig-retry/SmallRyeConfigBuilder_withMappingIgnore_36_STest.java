package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_36_STest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignorePath = "my.ignore.path";

        // Act
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignorePath);

        // Assert – the method must be fluent
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Assert – the ignore path must be stored inside the builder
        // The internal field name has changed across SmallRye Config versions.
        // Try the known possible names and fall back to the first Set<String> field we can find.
        Field ignoreField;
        try {
            ignoreField = SmallRyeConfigBuilder.class.getDeclaredField("mappingIgnore");
        } catch (NoSuchFieldException e1) {
            try {
                ignoreField = SmallRyeConfigBuilder.class.getDeclaredField("mappingIgnoreSet");
            } catch (NoSuchFieldException e2) {
                // As a last resort, locate any Set<String> field that is not synthetic.
                ignoreField = null;
                for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
                    if (Set.class.isAssignableFrom(f.getType()) && !f.isSynthetic()) {
                        ignoreField = f;
                        break;
                    }
                }
                if (ignoreField == null) {
                    fail("Could not locate the internal mapping ignore Set field in SmallRyeConfigBuilder");
                }
            }
        }

        ignoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> ignoreSet = (Set<String>) ignoreField.get(builder);
        assertNotNull("Internal ignore set must not be null", ignoreSet);
        assertTrue("The ignore set must contain the supplied path", ignoreSet.contains(ignorePath));
    }
}
