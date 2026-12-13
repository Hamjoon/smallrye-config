package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withExtendedExpressionHandler_23_SBTest {

    @Test
    public void testWithExtendedExpressionHandler() {
        // Build an original ConfigValue with a set of known properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .withProfile("prod")
                .build();

        // Verify the original does not have an extended expression handler set
        assertNull("Original should not have an extended expression handler", original.getExtendedExpressionHandler());

        // Apply the extended expression handler
        ConfigValue withHandler = original.withExtendedExpressionHandler("my.handler");

        // The returned instance must be a different object (immutable API)
        assertNotSame("withExtendedExpressionHandler must return a new ConfigValue instance", original, withHandler);

        // All original properties must be preserved
        assertEquals(original.getName(), withHandler.getName());
        assertEquals(original.getValue(), withHandler.getValue());
        assertEquals(original.getRawValue(), withHandler.getRawValue());
        assertEquals(original.getSourceName(), withHandler.getSourceName());
        assertEquals(original.getSourceOrdinal(), withHandler.getSourceOrdinal());
        assertEquals(original.getProfile(), withHandler.getProfile());

        // The extended expression handler must be set to the supplied value
        assertEquals("my.handler", withHandler.getExtendedExpressionHandler());

        // Ensure the original instance is still unchanged
        assertNull("Original instance must remain unchanged", original.getExtendedExpressionHandler());
    }
}
