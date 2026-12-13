package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_15_SBTest {

    // ----------------------------------------------------------------------
    // Helper types used in the test
    // ----------------------------------------------------------------------
    interface ValidConfig {
        String getName();

        int getCount();
    }

    interface InvalidConfig {
        void bad(); // void return – should trigger IllegalArgumentException

        String good();
    }

    static class MixedConfig {
        // static method – should be ignored by getProperties
        public static String staticMethod() {
            return "ignored";
        }

        // valid instance method – will be picked up
        public String instanceMethod() {
            return "picked";
        }
    }

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------
        // 1. Happy path – only valid abstract interface methods
        // --------------------------------------------------------------
        Method[] validMethods = ValidConfig.class.getDeclaredMethods();
        // The order of methods returned by reflection is not guaranteed,
        // but the algorithm only cares about the count of valid methods.
        ConfigMappingInterface.Property[] validProps = ConfigMappingInterface.getProperties(validMethods, 0, 0);
        assertNotNull("Result must not be null", validProps);
        assertThat("Should have two properties (one per method)", validProps.length, is(2));
        for (ConfigMappingInterface.Property p : validProps) {
            assertNotNull("Each property must be non‑null", p);
        }

        // --------------------------------------------------------------
        // 2. IllegalArgumentException when a void‑return method is present
        // --------------------------------------------------------------
        Method[] invalidMethods = InvalidConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(invalidMethods, 0, 0);
            fail("Expected IllegalArgumentException because of void return type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Void config methods are not allowed"));
        }

        // --------------------------------------------------------------
        // 3. Non‑public / static methods are ignored, only the valid one remains
        // --------------------------------------------------------------
        Method[] mixedMethods = MixedConfig.class.getDeclaredMethods();
        // Ensure we have both a static and an instance method
        boolean hasStatic = false, hasInstance = false;
        for (Method m : mixedMethods) {
            if (Modifier.isStatic(m.getModifiers())) {
                hasStatic = true;
            } else {
                hasInstance = true;
            }
        }
        assertTrue("Test setup must contain a static method", hasStatic);
        assertTrue("Test setup must contain an instance method", hasInstance);

        ConfigMappingInterface.Property[] mixedProps = ConfigMappingInterface.getProperties(mixedMethods, 0, 0);
        assertNotNull(mixedProps);
        // Only the instance method should survive the filtering
        assertThat("Only one property should be returned (static method ignored)", mixedProps.length, is(1));
        assertNotNull("Returned property must be non‑null", mixedProps[0]);
    }
}
