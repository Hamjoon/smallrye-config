package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withName_16_SBTest {

    @Test
    public void testWithName() {
        // Create an original ConfigValue with a set of known properties
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("someValue")
                .withRawValue("rawValue")
                // The builder in the current SmallRye Config version does not expose a
                // withSourceName method, so we omit it. The source name defaults to null,
                // which is sufficient for this test.
                .withSourceOrdinal(200)
                .build();

        // Change only the name using the method under test
        ConfigValue renamed = original.withName("new.name");

        // Verify that the name has been changed
        assertEquals("new.name", renamed.getName());

        // Verify that all other properties remain identical to the original
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());

        // Ensure the original instance has not been mutated
        assertEquals("original.name", original.getName());
    }
}
