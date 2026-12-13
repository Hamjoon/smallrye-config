package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_withExtendedExpressionHandler_23_STest {

    @Test
    public void testWithExtendedExpressionHandler() throws Exception {
        // create an original ConfigValue with no extended expression handler
        ConfigValue original = new ConfigValue(
                "my.prop",                 // name
                "value",                   // value
                "raw",                     // rawValue
                100,                       // sourceOrdinal
                "my-source",               // sourceName
                "dev",                     // profile
                null);                     // extendedExpressionHandler

        // invoke the method under test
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
