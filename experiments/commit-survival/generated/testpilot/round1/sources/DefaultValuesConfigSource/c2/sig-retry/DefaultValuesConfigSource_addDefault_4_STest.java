package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

public class DefaultValuesConfigSource_addDefault_4_STest {

    @Test
    public void testAddDefault() {
        // Create a fresh DefaultValuesConfigSource instance with an empty defaults map
        Map<String, String> empty = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(empty);

        // No value should be present initially
        assertNull("Expected no value for unknown key", source.getValue("test.key"));

        // Add a default value and verify it can be retrieved
        source.addDefault("test.key", "first");
        assertEquals("first", source.getValue("test.key"));

        // Add a second distinct default value
        source.addDefault("another.key", "second");
        assertEquals("second", source.getValue("another.key"));

        // Adding a default with an existing name should replace the previous value
        source.addDefault("test.key", "override");
        assertEquals("override", source.getValue("test.key"));

        // Verify that the underlying properties map reflects the current defaults
        assertThat(source.getProperties().keySet(),
                Matchers.containsInAnyOrder("test.key", "another.key"));
        assertThat(source.getProperties().get("test.key"), Matchers.is("override"));
        assertThat(source.getProperties().get("another.key"), Matchers.is("second"));
    }
}
