package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link PropertyName#name(String)}.
 */
public class PropertyName_name_6_SUTest {

    @Test
    public void testName() {
        // Arrange
        String rawName = "server.host.port";

        // Act
        PropertyName propertyName = PropertyName.name(rawName);

        // Assert – the original name is preserved
        assertEquals("The original name should be returned unchanged", rawName, propertyName.getName());

        // Assert – the name is correctly split into segments on the dot character
        // PropertyName does not expose a getSegments() method, so we derive the segments from the name.
        String[] segments = propertyName.getName().split("\\.");
        assertThat("Segments should be split on '.'", Arrays.asList(segments),
                Matchers.contains("server", "host", "port"));

        // Assert – toString() should return the canonical name representation
        assertEquals("toString() should return the canonical name", rawName, propertyName.toString());
    }
}
