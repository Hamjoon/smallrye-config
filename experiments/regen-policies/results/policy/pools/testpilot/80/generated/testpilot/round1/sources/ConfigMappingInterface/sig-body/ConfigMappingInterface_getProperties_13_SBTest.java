package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_13_SBTest {

    // ----------------------------------------------------------------------
    // Test data – various interfaces used to exercise the method under test
    // ----------------------------------------------------------------------
    public interface Dummy {
        // two valid abstract config methods
        String name();

        int count();

        // default method – should be ignored (not abstract)
        default String ignoredDefault() {
            return "";
        }

        // static method – should be ignored (static)
        static String ignoredStatic() {
            return "";
        }
    }

    public interface DummyBadParam {
        // method with a parameter – should trigger IllegalArgumentException
        String bad(String param);
    }

    public interface DummyVoid {
        // void‑returning method – should trigger IllegalArgumentException
        void bad();
    }

    public interface Empty {
        // only a default method – no abstract config methods at all
        default void nothing() {
        }
    }

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------
        // 1. Normal case – two valid abstract methods are discovered
        // --------------------------------------------------------------
        Method[] dummyMethods = Dummy.class.getDeclaredMethods();
        ConfigMappingInterface.Property[] props = ConfigMappingInterface.getProperties(dummyMethods, 0, 0);
        assertNotNull("Properties array must not be null", props);
        assertEquals("Exactly two properties should be returned", 2, props.length);
        for (ConfigMappingInterface.Property p : props) {
            assertNotNull("Each property must be non‑null", p);
        }

        // --------------------------------------------------------------
        // 2. Method with a parameter – should throw IllegalArgumentException
        // --------------------------------------------------------------
        Method[] badParamMethods = DummyBadParam.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(badParamMethods, 0, 0);
            fail("Expected IllegalArgumentException for method with parameters");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Configuration methods cannot accept parameters"));
        }

        // --------------------------------------------------------------
        // 3. Void‑returning method – should throw IllegalArgumentException
        // --------------------------------------------------------------
        Method[] voidMethods = DummyVoid.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(voidMethods, 0, 0);
            fail("Expected IllegalArgumentException for void‑returning method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Void config methods are not allowed"));
        }

        // --------------------------------------------------------------
        // 4. No valid abstract methods – should return the constant NO_PROPERTIES
        // --------------------------------------------------------------
        Method[] emptyMethods = Empty.class.getDeclaredMethods();
        ConfigMappingInterface.Property[] noProps = ConfigMappingInterface.getProperties(emptyMethods, 0, 0);
        assertSame("When no properties exist the constant NO_PROPERTIES must be returned",
                ConfigMappingInterface.NO_PROPERTIES, noProps);
    }
}
