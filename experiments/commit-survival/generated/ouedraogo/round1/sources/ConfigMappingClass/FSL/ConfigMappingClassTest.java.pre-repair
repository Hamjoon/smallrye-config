package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    /* --------------------------------------------------------------------- */
    /* Test fixtures – simple concrete, abstract, interface and enum types   */
    /* --------------------------------------------------------------------- */

    // Simple concrete class – should be accepted
    static class SimpleConfig {
    }

    // Abstract class – should be rejected (null returned)
    static abstract class AbstractConfig {
    }

    // Interface – should be rejected (null returned)
    interface ConfigInterface {
    }

    // Enum – should be rejected (null returned)
    enum ConfigEnum {
        ONE, TWO
    }

    /* --------------------------------------------------------------------- */
    /* Helper to compute the expected generated interface name                */
    /* --------------------------------------------------------------------- */
    private static String expectedInterfaceName(Class<?> clazz) {
        return clazz.getPackage().getName() + "." +
               clazz.getSimpleName() +
               clazz.getName().hashCode() +
               "I";
    }

    /* --------------------------------------------------------------------- */
    /* 1. getConfigurationClass – normal concrete class                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassConcrete() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertNotNull("ConfigMappingClass should be created for a concrete class", cfg);
        assertSame("Returned instance should be the same as cached instance", cfg,
                ConfigMappingClass.getConfigurationClass(SimpleConfig.class));

        // Verify that the metadata methods reflect the original class
        assertEquals(SimpleConfig.class, cfg.getInterfaceType());
        assertEquals(expectedInterfaceName(SimpleConfig.class), cfg.getClassName());

        // getClassBytes should return a non‑null byte array (actual content is delegated to ConfigMappingGenerator)
        byte[] bytes = cfg.getClassBytes();
        assertNotNull("Class bytes must not be null", bytes);
        assertTrue("Class bytes should contain at least one byte", bytes.length > 0);
    }

    /* --------------------------------------------------------------------- */
    /* 2. getConfigurationClass – interface should return null                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassInterface() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ConfigInterface.class);
        assertNull("Interface types must yield null ConfigMappingClass", cfg);
    }

    /* --------------------------------------------------------------------- */
    /* 3. getConfigurationClass – abstract class should return null           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassAbstract() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(AbstractConfig.class);
        assertNull("Abstract classes must yield null ConfigMappingClass", cfg);
    }

    /* --------------------------------------------------------------------- */
    /* 4. getConfigurationClass – enum should return null                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassEnum() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ConfigEnum.class);
        assertNull("Enum types must yield null ConfigMappingClass", cfg);
    }

    /* --------------------------------------------------------------------- */
    /* 5. generateInterfaceName – illegal arguments (interface, abstract, enum) */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGenerateInterfaceNameIllegalArguments() {
        // Interface
        try {
            // Reflection to invoke the private static method
            java.lang.reflect.Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
            m.setAccessible(true);
            m.invoke(null, ConfigInterface.class);
            fail("Expected IllegalArgumentException for interface type");
        } catch (Exception e) {
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
        }

        // Abstract class
        try {
            java.lang.reflect.Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
            m.setAccessible(true);
            m.invoke(null, AbstractConfig.class);
            fail("Expected IllegalArgumentException for abstract class");
        } catch (Exception e) {
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
        }

        // Enum
        try {
            java.lang.reflect.Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
            m.setAccessible(true);
            m.invoke(null, ConfigEnum.class);
            fail("Expected IllegalArgumentException for enum type");
        } catch (Exception e) {
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 6. Constructor – validates that generated name matches expected format */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorGeneratesCorrectInterfaceName() throws Exception {
        // Use reflection to call the private static generateInterfaceName method
        java.lang.reflect.Method genMethod = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        genMethod.setAccessible(true);
        String expected = (String) genMethod.invoke(null, SimpleConfig.class);

        ConfigMappingClass cfg = new ConfigMappingClass(SimpleConfig.class);
        assertEquals("Interface name generated by constructor must match the static generator", expected, cfg.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Null argument handling for getConfigurationClass                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassNullArgument() {
        try {
            ConfigMappingClass.getConfigurationClass(null);
            fail("Expected an exception when classType is null");
        } catch (Throwable t) {
            // The exact exception type depends on Assert.checkNotNullParam implementation.
            // Accept any RuntimeException that signals a contract violation.
            assertTrue("Exception should be a RuntimeException", t instanceof RuntimeException);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 8. Verify that ClassValue caching works across different classes        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassValueCachingMultipleClasses() {
        ConfigMappingClass cfg1 = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        ConfigMappingClass cfg2 = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        ConfigMappingClass cfg3 = ConfigMappingClass.getConfigurationClass(AbstractConfig.class); // should be null

        assertSame("First and second retrieval for the same concrete class must be identical", cfg1, cfg2);
        assertNull("Abstract class should still produce null", cfg3);
    }
}
