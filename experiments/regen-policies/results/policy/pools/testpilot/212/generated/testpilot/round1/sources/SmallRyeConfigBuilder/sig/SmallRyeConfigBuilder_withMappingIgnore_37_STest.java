package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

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

        // Use reflection to inspect the private field that stores the ignored mapping paths
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("mappingIgnores");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> mappingIgnores = (Set<String>) field.get(builder);

        // Verify that the ignore path has been recorded
        assertNotNull("Mapping ignores set should have been initialised", mappingIgnores);
        assertTrue("Mapping ignores should contain the supplied path", mappingIgnores.contains(ignorePath));
    }
}
