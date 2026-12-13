package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_13_SBTest {

    // ----------------------------------------------------------------------
    // Helper configuration interfaces used by the test
    // ----------------------------------------------------------------------
    interface ValidConfig {
        String name();

        int age();
    }

    interface ParamConfig {
        String withParam(String p);
    }

    interface VoidConfig {
        void voidMethod();
    }

    @Test
    public void testGetProperties() {
        // --------------------------------------------------------------
        // 1) Normal case – only public abstract methods without parameters
        // --------------------------------------------------------------
        Method[] validMethods = ValidConfig.class.getDeclaredMethods();
        Property[] validProps = ConfigMappingInterface.getProperties(validMethods, 0, 0);
        // we expect two properties, one for each method
        assertEquals("Expected two properties for ValidConfig", 2, validProps.length);
        // each entry must be a non‑null Property instance
        for (Property p : validProps) {
            assertNotNull("Property must not be null", p);
        }

        // --------------------------------------------------------------
        // 2) Method with a parameter – should raise IllegalArgumentException
        // --------------------------------------------------------------
        Method[] paramMethods = ParamConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(paramMethods, 0, 0);
            fail("Expected IllegalArgumentException for method with parameters");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention parameters",
                    e.getMessage().contains("Configuration methods cannot accept parameters"));
        }

        // --------------------------------------------------------------
        // 3) Void return type – should raise IllegalArgumentException
        // --------------------------------------------------------------
        Method[] voidMethods = VoidConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(voidMethods, 0, 0);
            fail("Expected IllegalArgumentException for void return type");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention void return type",
                    e.getMessage().contains("Void config methods are not allowed"));
        }

        // --------------------------------------------------------------
        // 4) Ensure non‑public / static / default methods are ignored
        // --------------------------------------------------------------
        interface MixedConfig {
            // valid abstract method
            String ok();

            // default method – not abstract, should be ignored
            default String ignoredDefault() { return "x"; }

            // static method – should be ignored
            static String ignoredStatic() { return "y"; }

            // private method – should be ignored (Java 9+)
            private String ignoredPrivate() { return "z"; }
        }

        Method[] mixedMethods = MixedConfig.class.getDeclaredMethods();
        // filter only the public abstract ones manually to compare order
        Property[] mixedProps = ConfigMappingInterface.getProperties(mixedMethods, 0, 0);
        assertEquals("Only one public abstract method should be returned", 1, mixedProps.length);
        // the returned property must correspond to the 'ok' method
        assertEquals("ok", mixedProps[0].getMethod().getName());
        // sanity check: the method is indeed public and abstract
        Method okMethod = mixedProps[0].getMethod();
        assertTrue(Modifier.isPublic(okMethod.getModifiers()));
        assertTrue(Modifier.isAbstract(okMethod.getModifiers()));
    }
}
