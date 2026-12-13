package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withExtendedExpressionHandler_23_STest {

    @Test
    public void testWithExtendedExpressionHandler() {
        // Build an original ConfigValue with a set of known properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Verify the original does not have an extended expression handler set
        assertNull("Original ConfigValue should have no extended expression handler",
                original.getExtendedExpressionHandler());

        // Create a new ConfigValue with an extended expression handler
        String handler = "myHandler";
        ConfigValue withHandler = original.withExtendedExpressionHandler(handler);

        // The returned instance must be a different object
        assertNotSame("withExtendedExpressionHandler must return a new ConfigValue instance",
                original, withHandler);

        // The handler must be stored correctly
        assertEquals("Extended expression handler should be set on the new instance",
                handler, withHandler.getExtendedExpressionHandler());

        // All other properties must be unchanged
        assertEquals(original.getName(), withHandler.getName());
        assertEquals(original.getValue(), withHandler.getValue());
        assertEquals(original.getConfigSourceName(), withHandler.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), withHandler.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), withHandler.getProfile());
    }
}
