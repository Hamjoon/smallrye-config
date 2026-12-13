package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConfigValue#getExtendedExpressionHandler()}.
 */
public class ConfigValue_getExtendedExpressionHandler_13_SBTest {

    @Test
    public void testGetExtendedExpressionHandler() throws Exception {
        // Create an instance of ConfigValue using reflection.
        // ConfigValue has a package‑private no‑arg constructor in SmallRye,
        // but we fall back to any accessible constructor.
        Constructor<ConfigValue> ctor = ConfigValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigValue configValue = ctor.newInstance();

        // Set the private field 'extendedExpressionHandler' to a known value.
        Field handlerField = ConfigValue.class.getDeclaredField("extendedExpressionHandler");
        handlerField.setAccessible(true);
        String expectedHandler = "my.custom.Handler";
        handlerField.set(configValue, expectedHandler);

        // Invoke the getter and verify the result.
        String actualHandler = configValue.getExtendedExpressionHandler();
        assertEquals("The extended expression handler should be returned unchanged",
                     expectedHandler, actualHandler);

        // Also verify that a null value is handled correctly.
        handlerField.set(configValue, null);
        assertNull("When the handler is null the getter should return null",
                   configValue.getExtendedExpressionHandler());
    }
}
