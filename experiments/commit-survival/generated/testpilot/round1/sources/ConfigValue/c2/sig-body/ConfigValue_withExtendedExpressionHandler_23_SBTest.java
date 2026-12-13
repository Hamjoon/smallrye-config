package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_withExtendedExpressionHandler_23_SBTest {

    @Test
    public void testWithExtendedExpressionHandler() throws Exception {
        // Build an original ConfigValue without an extended expression handler
        ConfigValue original = ConfigValue.from()
                .withName("my.prop")
                .withValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Apply an extended expression handler
        String handler = "myHandler";
        ConfigValue modified = original.withExtendedExpressionHandler(handler);

        // A new instance must be returned
        assertNotSame("withExtendedExpressionHandler should return a new ConfigValue", original, modified);

        // All other properties must stay identical
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getSourceName(), modified.getSourceName());
        assertEquals(original.getSourceOrdinal(), modified.getSourceOrdinal());

        // Verify the extendedExpressionHandler field via reflection
        Field handlerField = ConfigValue.class.getDeclaredField("extendedExpressionHandler");
        handlerField.setAccessible(true);
        Object originalHandler = handlerField.get(original);
        Object modifiedHandler = handlerField.get(modified);

        assertNull("Original ConfigValue must not have an extendedExpressionHandler", originalHandler);
        assertEquals("Modified ConfigValue must contain the supplied extendedExpressionHandler",
                handler, modifiedHandler);
    }
}
