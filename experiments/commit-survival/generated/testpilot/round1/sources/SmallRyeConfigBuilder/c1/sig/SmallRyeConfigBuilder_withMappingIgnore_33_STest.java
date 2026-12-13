package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_33_STest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange: create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act: add a mapping‑ignore entry
        String ignoredPath = "my.ignore.path";
        builder.withMappingIgnore(ignoredPath);

        // Assert: the internal collection that stores ignored paths contains the entry.
        // The field name is "mappingIgnorePaths" in the current SmallRyeConfigBuilder implementation.
        Field ignoreField = SmallRyeConfigBuilder.class.getDeclaredField("mappingIgnorePaths");
        ignoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> ignoreSet = (Set<String>) ignoreField.get(builder);

        assertNotNull("The ignore set should have been initialised", ignoreSet);
        assertTrue("The ignore set should contain the path added via withMappingIgnore",
                ignoreSet.contains(ignoredPath));
    }
}
