package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Unit tests for {@link ConfigMappingClass}.
 *
 * The tests cover:
 * <ul>
 *   <li>Static factory {@code getConfigurationClass}</li>
 *   <li>Private static helpers {@code createConfigurationClass} and {@code generateInterfaceName}</li>
 *   <li>Instance methods {@code getInterfaceType}, {@code getClassName} and {@code getClassBytes}</li>
 *   <li>Caching behaviour of the internal {@link ClassValue}</li>
 * </ul>
 *
 * A minimal stub of {@link ConfigMappingGenerator} is provided at the end of this file so that
 * {@code getClassBytes()} can be exercised without pulling in the real implementation.
 */
public class ConfigMappingClassTest {

    /* -------------------------------------------------
     *  Helper classes used as test data
     * ------------------------------------------------- */

    // A concrete, non‑abstract, non‑interface, non‑enum class – valid for mapping.
    static final class ValidConfig {
        // empty body – only its Class object matters
    }

    // Interface – should be rejected.
    interface InvalidInterface {}

    // Abstract class – should be rejected.
    abstract static class InvalidAbstract {}

    // Enum – should be rejected.
    enum InvalidEnum { ONE, TWO }

    /* -------------------------------------------------
     *  Tests for the public static factory method
     * ------------------------------------------------- */

    @Test
    public void getConfigurationClass_returnsNonNullForValidClass() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("Factory should return a ConfigMappingClass for a valid concrete class", cfg);
        assertSame("Returned instance should be of the correct runtime type",
                ConfigMappingClass.class, cfg.getClass());
    }

    @Test
    public void getConfigurationClass_returnsNullForInterface() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(InvalidInterface.class);
        assertNull("Factory should return null for an interface", cfg);
    }

    @Test
    public void getConfigurationClass_returnsNullForAbstractClass() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(InvalidAbstract.class);
        assertNull("Factory should return null for an abstract class", cfg);
    }

    @Test
    public void getConfigurationClass_returnsNullForEnum() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(InvalidEnum.class);
        assertNull("Factory should return null for an enum", cfg);
    }

    @Test(expected = NullPointerException.class)
    public void getConfigurationClass_nullArgumentThrows() {
        ConfigMappingClass.getConfigurationClass(null);
    }

    @Test
    public void getConfigurationClass_cachesResult() {
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertSame("Subsequent calls for the same class must return the cached instance",
                first, second);
    }

    /* -------------------------------------------------
     *  Tests for the private static helper createConfigurationClass
     *  accessed via reflection.
     * ------------------------------------------------- */

    @Test
    public void createConfigurationClass_reflectsValidClass() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("createConfigurationClass", Class.class);
        m.setAccessible(true);
        Object result = m.invoke(null, ValidConfig.class);
        assertNotNull("createConfigurationClass should return a ConfigMappingClass for a valid class", result);
        assertTrue("Result must be an instance of ConfigMappingClass", result instanceof ConfigMappingClass);
    }

    @Test
    public void createConfigurationClass_reflectsInvalidTypesReturnNull() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("createConfigurationClass", Class.class);
        m.setAccessible(true);

        assertNull("Interface should yield null", m.invoke(null, InvalidInterface.class));
        assertNull("Abstract class should yield null", m.invoke(null, InvalidAbstract.class));
        assertNull("Enum should yield null", m.invoke(null, InvalidEnum.class));
    }

    /* -------------------------------------------------
     *  Tests for the private static helper generateInterfaceName
     * ------------------------------------------------- */

    @Test
    public void generateInterfaceName_producesExpectedFormat() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        m.setAccessible(true);

        String name = (String) m.invoke(null, ValidConfig.class);
        String expected = ValidConfig.class.getPackage().getName() + "." +
                ValidConfig.class.getSimpleName() +
                ValidConfig.class.getName().hashCode() + "I";

        assertEquals("Generated interface name must follow the documented pattern", expected, name);
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateInterfaceName_throwsForInterface() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        m.setAccessible(true);
        m.invoke(null, InvalidInterface.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateInterfaceName_throwsForAbstractClass() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        m.setAccessible(true);
        m.invoke(null, InvalidAbstract.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void generateInterfaceName_throwsForEnum() throws Exception {
        Method m = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        m.setAccessible(true);
        m.invoke(null, InvalidEnum.class);
    }

    /* -------------------------------------------------
     *  Instance method tests
     * ------------------------------------------------- */

    @Test
    public void instanceMethods_returnConsistentValues() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("Instance must not be null for a valid class", cfg);

        // getInterfaceType should return the original class object
        assertSame("getInterfaceType must return the original class", ValidConfig.class, cfg.getInterfaceType());

        // getClassName must match the name generated by the private helper
        String expectedName = ValidConfig.class.getPackage().getName() + "." +
                ValidConfig.class.getSimpleName() +
                ValidConfig.class.getName().hashCode() + "I";
        assertEquals("getClassName must match the generated interface name", expectedName, cfg.getClassName());

        // getClassBytes must delegate to ConfigMappingGenerator.generate;
        // our stub returns a constant byte array.
        byte[] bytes = cfg.getClassBytes();
        assertArrayEquals("getClassBytes must return the bytes from ConfigMappingGenerator",
                new byte[]{0x01, 0x02, 0x03}, bytes);
    }

    /* -------------------------------------------------
     *  Minimal stub for ConfigMappingGenerator used by getClassBytes()
     * ------------------------------------------------- */
    // The real library provides a sophisticated generator; for unit‑testing we only need a
    // deterministic placeholder that returns a known byte array.
    static final class ConfigMappingGenerator {
        static byte[] generate(Class<?> classType, String interfaceName) {
            // Simple deterministic payload – the content is irrelevant for the logic under test.
            return new byte[]{0x01, 0x02, 0x03};
        }
    }
}
