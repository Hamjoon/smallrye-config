package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigMappingInterface_getProperties_15_SBUTest {

    // Simple interface with two valid abstract methods
    static interface SimpleConfig {
        String foo();
        int bar();
    }

    // Interface that also declares a default method (should be ignored)
    static interface WithDefaultConfig {
        String foo();
        default String ignored() { return "ignore"; }
    }

    // Interface with a method that has a parameter (should cause IllegalArgumentException)
    static interface WithParamConfig {
        String foo(String param);
    }

    // Interface with a void‑returning method (should cause IllegalArgumentException)
    static interface WithVoidConfig {
        void foo();
    }

    @Test
    public void testGetProperties() {
        // ----- 1. Normal abstract methods -------------------------------------------------
        Method[] methods1 = SimpleConfig.class.getDeclaredMethods();
        Property[] props1 = ConfigMappingInterface.getProperties(methods1, 0, 0);
        assertEquals("Two properties expected for SimpleConfig", 2, props1.length);
        assertNotNull("First property must not be null", props1[0]);
        assertNotNull("Second property must not be null", props1[1]);

        // ----- 2. Default method should be ignored ---------------------------------------
        Method[] methods2 = WithDefaultConfig.class.getDeclaredMethods();
        Property[] props2 = ConfigMappingInterface.getProperties(methods2, 0, 0);
        assertEquals("Only the abstract method should be returned", 1, props2.length);
        assertNotNull("Returned property must not be null", props2[0]);

        // ----- 3. Method with a parameter must throw IllegalArgumentException ------------
        Method[] methods3 = WithParamConfig.class.getDeclaredMethods();
        IllegalArgumentException exParam = assertThrows(
                IllegalArgumentException.class,
                () -> ConfigMappingInterface.getProperties(methods3, 0, 0));
        assertThat("Exception message should mention parameters",
                exParam.getMessage(), Matchers.containsString("cannot accept parameters"));

        // ----- 4. Void‑returning method must throw IllegalArgumentException ---------------
        Method[] methods4 = WithVoidConfig.class.getDeclaredMethods();
        IllegalArgumentException exVoid = assertThrows(
                IllegalArgumentException.class,
                () -> ConfigMappingInterface.getProperties(methods4, 0, 0));
        assertThat("Exception message should mention void return type",
                exVoid.getMessage(), Matchers.containsString("Void config methods are not allowed"));

        // ----- 5. Empty method array should return the shared NO_PROPERTIES constant -----
        Method[] empty = new Method[0];
        Property[] emptyProps = ConfigMappingInterface.getProperties(empty, 0, 0);
        assertSame("Empty input must return NO_PROPERTIES constant",
                ConfigMappingInterface.NO_PROPERTIES, emptyProps);
    }
}
