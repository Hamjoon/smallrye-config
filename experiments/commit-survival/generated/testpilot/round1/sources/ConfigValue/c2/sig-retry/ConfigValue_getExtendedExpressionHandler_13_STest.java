package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigValue_getExtendedExpressionHandler_13_STest {

    @Test
    public void testGetExtendedExpressionHandler() throws Exception {
        // -----------------------------------------------------------------
        // 1) Find a constructor that only requires simple types (String / primitives)
        // -----------------------------------------------------------------
        Constructor<?> suitableCtor = null;
        for (Constructor<?> ctor : ConfigValue.class.getDeclaredConstructors()) {
            boolean ok = true;
            for (Class<?> p : ctor.getParameterTypes()) {
                if (p.isPrimitive()
                        || p == String.class
                        || p == Integer.class
                        || p == Long.class
                        || p == Boolean.class) {
                    // acceptable
                } else {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                suitableCtor = ctor;
                break;
            }
        }
        assertNotNull("Could not find a suitable ConfigValue constructor", suitableCtor);
        suitableCtor.setAccessible(true);

        // -----------------------------------------------------------------
        // 2) Build argument list with dummy values matching the parameter types
        // -----------------------------------------------------------------
        Object[] args = new Object[suitableCtor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> p = suitableCtor.getParameterTypes()[i];
            if (p == String.class) {
                args[i] = "dummy" + i;
            } else if (p == int.class || p == Integer.class) {
                args[i] = 0;
            } else if (p == long.class || p == Long.class) {
                args[i] = 0L;
            } else if (p == boolean.class || p == Boolean.class) {
                args[i] = false;
            } else {
                args[i] = null; // should never happen for the selected ctor
            }
        }

        // -----------------------------------------------------------------
        // 3) Create two ConfigValue instances – one will get a custom handler
        // -----------------------------------------------------------------
        ConfigValue cvWithHandler = (ConfigValue) suitableCtor.newInstance(args);
        ConfigValue cvWithoutHandler = (ConfigValue) suitableCtor.newInstance(args);

        // -----------------------------------------------------------------
        // 4) Inject a custom expression handler via the private field
        // -----------------------------------------------------------------
        Field handlerField = ConfigValue.class.getDeclaredField("expressionHandler");
        handlerField.setAccessible(true);
        handlerField.set(cvWithHandler, "myCustomHandler"); // any non‑null object

        // -----------------------------------------------------------------
        // 5) Verify the behaviour of getExtendedExpressionHandler()
        // -----------------------------------------------------------------
        assertEquals("myCustomHandler", cvWithHandler.getExtendedExpressionHandler());
        assertNull(cvWithoutHandler.getExtendedExpressionHandler());
    }
}
