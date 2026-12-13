package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_withExtendedExpressionHandler_23_STest {

    @Test
    public void testWithExtendedExpressionHandler() throws Exception {
        // -----------------------------------------------------------------
        // Create an original ConfigValue with no extended expression handler
        // -----------------------------------------------------------------
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("value")           // value
                .withRawValue("raw")          // rawValue
                .withSourceOrdinal(100)       // sourceOrdinal
                .withSourceName("my-source")  // sourceName
                .withProfile("dev")           // profile
                .build();                     // extendedExpressionHandler defaults to null

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        ConfigValue withHandler = original.withExtendedExpressionHandler("myHandler");

        // -----------------------------------------------------------------
        // Verify that the original instance is unchanged (immutability)
        // -----------------------------------------------------------------
        Field originalHandlerField = ConfigValue.class.getDeclaredField("extendedExpressionHandler");
        originalHandlerField.setAccessible(true);
        assertNull("original extendedExpressionHandler must stay null", originalHandlerField.get(original));

        // -----------------------------------------------------------------
        // Verify that the new instance contains the supplied handler
        // -----------------------------------------------------------------
        Field newHandlerField = ConfigValue.class.getDeclaredField("extendedExpressionHandler");
        newHandlerField.setAccessible(true);
        assertEquals("new extendedExpressionHandler must be the supplied value",
                "myHandler", newHandlerField.get(withHandler));

        // -----------------------------------------------------------------
        // Verify that all other properties are copied unchanged
        // -----------------------------------------------------------------
        assertEquals(original.getName(), withHandler.getName());
        assertEquals(original.getValue(), withHandler.getValue());
        assertEquals(original.getRawValue(), withHandler.getRawValue());
        assertEquals(original.getSourceOrdinal(), withHandler.getSourceOrdinal());
        assertEquals(original.getSourceName(), withHandler.getSourceName());
        assertEquals(original.getProfile(), withHandler.getProfile());
    }
}
