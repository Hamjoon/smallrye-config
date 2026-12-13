package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Unit tests for {@link ConfigMappingClass}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour of {@code getConfigurationClass} for valid and invalid class types.</li>
 *   <li>Correct handling of the internal {@code generateInterfaceName} method (including
 *       the expected {@link IllegalArgumentException} for unsupported types).</li>
 *   <li>That a {@link ConfigMappingClass} instance correctly reports its interface type,
 *       generated class name and that {@code getClassBytes()} returns a non‑null array.</li>
 *   <li>Caching semantics of the {@code ClassValue} used inside the class.</li>
 * </ul>
 *
 * Only reflection is used to access the private static helpers – no mocking or subclassing
 * of library types is performed, in accordance with the requirements.
 */
public class ConfigMappingClassTest {

    /* -------------------------------------------------------------
     * Helper types used in the tests
     * ------------------------------------------------------------- */

    // A normal concrete class – should be accepted.
    static class ValidConfig {}

    // An abstract class – should be rejected.
    static abstract class AbstractConfig {}

    // A plain interface – should be rejected.
    interface ConfigInterface {}

    // An enum – should be rejected.
    enum ConfigEnum { ONE, TWO }

    /* -------------------------------------------------------------
     * Tests for the public static factory {@code getConfigurationClass}
     * ------------------------------------------------------------- */

    @Test
    public void testGetConfigurationClassReturnsNullForInvalidTypes() {
        // Interface
        assertNull("Interface should return null", ConfigMappingClass.getConfigurationClass(ConfigInterface.class));

        // Abstract class
        assertNull("Abstract class should return null", ConfigMappingClass.getConfigurationClass(AbstractConfig.class));

        // Enum
        assertNull("Enum should return null", ConfigMappingClass.getConfigurationClass(ConfigEnum.class));
    }

    @Test
    public void testGetConfigurationClassReturnsInstanceForValidClass() {
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("Valid concrete class must produce a ConfigMappingClass", first);
        assertEquals(ValidConfig.class, first.getInterfaceType());

        // The ClassValue should cache the result – a second call must return the same instance.
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertSame("Subsequent call must return the cached instance", first, second);
    }

    /* -------------------------------------------------------------
     * Tests for the private static helper {@code generateInterfaceName}
     * ------------------------------------------------------------- */

    private static String invokeGenerateInterfaceName(Class<?> clazz) throws Exception {
        Method method = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        method.setAccessible(true);
        return (String) method.invoke(null, clazz);
    }

    @Test
    public void testGenerateInterfaceNameProducesCorrectPattern() throws Exception {
        String name = invokeGenerateInterfaceName(ValidConfig.class);

        // Expected pattern: <package>.<SimpleName><hashCode>I
        String expectedPrefix = ValidConfig.class.getPackage().getName() + "." + ValidConfig.class.getSimpleName();
        assertTrue("Generated name must start with package and simple name", name.startsWith(expectedPrefix));

        // Verify the hash code part.
        int hash = ValidConfig.class.getName().hashCode();
        String expectedSuffix = hash + "I";
        assertTrue("Generated name must end with hash code and 'I'", name.endsWith(expectedSuffix));

        // The whole string must contain exactly one trailing 'I'.
        assertEquals("The generated name must end with a single 'I'", 'I', name.charAt(name.length() - 1));
    }

    @Test
    public void testGenerateInterfaceNameRejectsInvalidTypes() throws Exception {
        // Interface
        assertThrows(IllegalArgumentException.class, () -> invokeGenerateInterfaceName(ConfigInterface.class));

        // Abstract class
        assertThrows(IllegalArgumentException.class, () -> invokeGenerateInterfaceName(AbstractConfig.class));

        // Enum
        assertThrows(IllegalArgumentException.class, () -> invokeGenerateInterfaceName(ConfigEnum.class));
    }

    /* -------------------------------------------------------------
     * Tests for the instance methods of ConfigMappingClass
     * ------------------------------------------------------------- */

    @Test
    public void testInstanceMethodsReturnExpectedValues() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("Instance must not be null", cfg);

        // getInterfaceType()
        assertEquals("Interface type must be the original class", ValidConfig.class, cfg.getInterfaceType());

        // getClassName()
        String generatedName = cfg.getClassName();
        assertNotNull("Generated class name must not be null", generatedName);
        // Re‑use the same logic as generateInterfaceName to verify consistency.
        String expected = ValidConfig.class.getPackage().getName() + "." + ValidConfig.class.getSimpleName()
                + ValidConfig.class.getName().hashCode() + "I";
        assertEquals("Class name must match the deterministic generation logic", expected, generatedName);
    }

    @Test
    public void testGetClassBytesReturnsNonNullArray() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertNotNull("Instance must not be null", cfg);

        byte[] bytes = cfg.getClassBytes();
        assertNotNull("getClassBytes() must return a non‑null byte array", bytes);
        // The actual content is implementation specific – we only assert that something was produced.
        assertTrue("Byte array should contain at least one element", bytes.length > 0);
    }

    /* -------------------------------------------------------------
     * Additional sanity checks for the private static {@code createConfigurationClass}
     * (accessed via reflection) – ensures the internal decision logic matches the
     * public API contract.
     * ------------------------------------------------------------- */

    private static ConfigMappingClass invokeCreateConfigurationClass(Class<?> clazz) throws Exception {
        Method method = ConfigMappingClass.class.getDeclaredMethod("createConfigurationClass", Class.class);
        method.setAccessible(true);
        return (ConfigMappingClass) method.invoke(null, clazz);
    }

    @Test
    public void testCreateConfigurationClassLogicMatchesFactory() throws Exception {
        // Valid class – should produce a non‑null instance.
        assertNotNull(invokeCreateConfigurationClass(ValidConfig.class));

        // Invalid types – must produce null.
        assertNull(invokeCreateConfigurationClass(ConfigInterface.class));
        assertNull(invokeCreateConfigurationClass(AbstractConfig.class));
        assertNull(invokeCreateConfigurationClass(ConfigEnum.class));
    }

    /* -------------------------------------------------------------
     * Verify that the internal ClassValue never returns a different
     * instance for the same concrete class even after a direct
     * reflective call to the private factory method.
     * ------------------------------------------------------------- */

    @Test
    public void testClassValueCachingIsIndependentOfDirectFactoryInvocation() throws Exception {
        ConfigMappingClass viaFactory = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        ConfigMappingClass viaReflection = invokeCreateConfigurationClass(ValidConfig.class);

        // Both objects represent the same logical configuration class but are *different* instances.
        // The ClassValue cache must still return the original cached instance.
        ConfigMappingClass cachedAgain = ConfigMappingClass.getConfigurationClass(ValidConfig.class);
        assertSame("Cached instance must be the one returned by the public factory", viaFactory, cachedAgain);
        assertNotSame("Direct reflective creation yields a distinct object", viaFactory, viaReflection);
    }
}
