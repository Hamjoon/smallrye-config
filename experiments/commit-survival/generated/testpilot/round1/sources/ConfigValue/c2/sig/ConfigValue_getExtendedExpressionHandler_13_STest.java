package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_getExtendedExpressionHandler_13_STest {

    @Test
    public void testGetExtendedExpressionHandler() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a ConfigValue instance using the first available constructor
        // -----------------------------------------------------------------
        Constructor<?>[] ctors = ConfigValue.class.getDeclaredConstructors();
        assertTrue("ConfigValue must have at least one constructor", ctors.length > 0);
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);

        // Fill constructor arguments with dummy values that match the parameter types
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> p = ctor.getParameterTypes()[i];
            if (p == String.class) {
                args[i] = "dummy" + i;
            } else if (p == int.class || p == Integer.TYPE) {
                args[i] = 0;
            } else if (p == long.class || p == Long.TYPE) {
                args[i] = 0L;
            } else if (p == boolean.class || p == Boolean.TYPE) {
                args[i] = false;
            } else {
                args[i] = null; // fallback for any other reference type
            }
        }

        ConfigValue cvWithHandler = (ConfigValue) ctor.newInstance(args);
        ConfigValue cvWithoutHandler = (ConfigValue) ctor.newInstance(args);

        // -----------------------------------------------------------------
        // 2) Force the private field that backs getExtendedExpressionHandler()
        // -----------------------------------------------------------------
        Field handlerField = ConfigValue.class.getDeclaredField("expressionHandler");
        handlerField.setAccessible(true);

        // Set a non‑null handler for the first instance
        handlerField.set(cvWithHandler, "myCustomHandler");
        // Leave the second instance untouched (should stay null)

        // -----------------------------------------------------------------
        // 3) Verify the behaviour of getExtendedExpressionHandler()
        // -----------------------------------------------------------------
        assertEquals("myCustomHandler", cvWithHandler.getExtendedExpressionHandler());
        assertNull(cvWithoutHandler.getExtendedExpressionHandler());
    }
}
