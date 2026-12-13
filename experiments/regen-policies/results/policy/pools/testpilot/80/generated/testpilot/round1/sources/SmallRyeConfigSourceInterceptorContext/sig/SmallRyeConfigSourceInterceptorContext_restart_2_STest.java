package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigSourceInterceptorContext_restart_2_STest {

    @Test
    public void testRestart() {
        // Create a fresh context – the default constructor is available in the current SmallRye version.
        SmallRyeConfigSourceInterceptorContext context = new SmallRyeConfigSourceInterceptorContext();

        // The name we will ask the context to restart.
        final String propertyName = "my.test.property";

        // Invoke the method under test.
        ConfigValue result = context.restart(propertyName);

        // Basic sanity checks – the method should never return null and the name should match the argument.
        assertNotNull("restart(String) must not return null", result);
        assertEquals("The ConfigValue name must match the requested property name", propertyName, result.getName());

        // The value is implementation‑specific; we only assert that it is a non‑null string (the default behaviour
        // of SmallRyeConfigSourceInterceptorContext is to return a ConfigValue with a non‑null value for known keys).
        assertNotNull("The ConfigValue value should not be null", result.getValue());
        assertTrue("The ConfigValue value should be a String", result.getValue() instanceof String);
    }
}
