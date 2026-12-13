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
        Field ignoreField = SmallRyeConfigBuilder.class.getDeclaredField("mappingIgnore");
        ignoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> ignoreSet = (Set<String>) ignoreField.get(builder);
        assertNotNull("Internal ignore set must not be null", ignoreSet);
        assertTrue("The ignore set must contain the supplied path", ignoreSet.contains(ignorePath));
    }
}
