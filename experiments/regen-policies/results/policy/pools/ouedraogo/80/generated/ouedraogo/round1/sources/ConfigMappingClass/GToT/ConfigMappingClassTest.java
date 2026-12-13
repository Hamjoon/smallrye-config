package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingClass}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API methods</li>
 *   <li>Static factory {@code getConfigurationClass}</li>
 *   <li>Edge‑case handling for illegal class types (interface, abstract class, enum)</li>
 *   <li>Behaviour of the private {@code generateInterfaceName} method (via reflection)</li>
 *   <li>Basic sanity checks for the generated interface name format</li>
 *   <li>Generation of class bytes (relies on {@code ConfigMappingGenerator} present in the runtime)</li>
 * </ul>
 */
public class ConfigMappingClassTest {

    /* -------------------------------------------------
     *  Helper classes used as test fixtures
     * ------------------------------------------------- */

    // A simple concrete class – valid input for the mapper
    static final class ConcreteConfig { }

    // Interface – should be rejected
    interface SampleInterface { }

    // Abstract class – should be rejected
    abstract static class AbstractConfig { }

    // Enum – should be rejected
    enum SampleEnum { ONE, TWO }

    /* -------------------------------------------------
     *  Tests for the static factory method
     * ------------------------------------------------- */

    @Test
    public void getConfigurationClass_nullParameter_throwsException() {
        try {
            ConfigMappingClass.getConfigurationClass(null);
            fail("Expected IllegalArgumentException (null check)"); // Assert.checkNotNullParam throws IllegalArgumentException
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void getConfigurationClass_concreteClass_returnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConcreteConfig.class);
        assertNotNull("Concrete class should produce a ConfigMappingClass instance", result);
        assertEquals(ConcreteConfig.class, result.getInterfaceType());
    }

    @Test
    public void getConfigurationClass_interface_returnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SampleInterface.class);
        assertNull("Interface should result in null", result);
    }

    @Test
    public void getConfigurationClass_abstractClass_returnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(AbstractConfig.class);
        assertNull("Abstract class should result in null", result);
    }

    @Test
    public void getConfigurationClass_enum_returnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SampleEnum.class);
        assertNull("Enum should result in null", result);
    }

    /* -------------------------------------------------
     *  Tests for public instance methods
     * ------------------------------------------------- */

    @Test
    public void instance_getInterfaceType_returnsOriginalClass() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);
        assertEquals(ConcreteConfig.class, cfg.getInterfaceType());
    }

    @Test
    public void instance_getClassName_followsNamingConvention() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);
        String className = cfg.getClassName();

        // Expected pattern: <package>.<simpleName><hashCode>I
        String expectedPrefix = ConcreteConfig.class.getPackage().getName() + "." + ConcreteConfig.class.getSimpleName();
        assertThat(className, startsWith(expectedPrefix));
        assertThat(className, endsWith("I"));
        // The part between prefix and trailing 'I' must be an integer (hashCode)
        String middle = className.substring(expectedPrefix.length(), className.length() - 1);
        try {
            Integer.parseInt(middle);
        } catch (NumberFormatException e) {
            fail("The hash part of the generated name is not a valid integer: " + middle);
        }
    }

    @Test
    public void instance_getClassBytes_isNonNullAndNonEmpty() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);
        byte[] bytes = cfg.getClassBytes();
        assertNotNull("Class bytes should not be null", bytes);
        assertTrue("Class bytes should contain data", bytes.length > 0);
    }

    /* -------------------------------------------------
     *  Tests for the private static generateInterfaceName method
     * ------------------------------------------------- */

    private static String invokeGenerateInterfaceName(Class<?> clazz) throws Exception {
        Method method = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        method.setAccessible(true);
        return (String) method.invoke(null, clazz);
    }

    @Test
    public void generateInterfaceName_validConcrete_returnsCorrectFormat() throws Exception {
        String name = invokeGenerateInterfaceName(ConcreteConfig.class);
        assertNotNull(name);
        String expectedPrefix = ConcreteConfig.class.getPackage().getName() + "." + ConcreteConfig.class.getSimpleName();
        assertThat(name, startsWith(expectedPrefix));
        assertThat(name, endsWith("I"));
    }

    @Test
    public void generateInterfaceName_interface_throwsIllegalArgumentException() throws Exception {
        try {
            invokeGenerateInterfaceName(SampleInterface.class);
            fail("Expected IllegalArgumentException for interface");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void generateInterfaceName_abstractClass_throwsIllegalArgumentException() throws Exception {
        try {
            invokeGenerateInterfaceName(AbstractConfig.class);
            fail("Expected IllegalArgumentException for abstract class");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void generateInterfaceName_enum_throwsIllegalArgumentException() throws Exception {
        try {
            invokeGenerateInterfaceName(SampleEnum.class);
            fail("Expected IllegalArgumentException for enum");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }
    }

    /* -------------------------------------------------
     *  Additional edge‑case: class with type parameters
     * ------------------------------------------------- */

    // Generic class – should be treated as a concrete class (type parameters do not affect the checks)
    static final class GenericConfig<T> { }

    @Test
    public void getConfigurationClass_genericClass_returnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(GenericConfig.class);
        assertNotNull("Generic class should produce a ConfigMappingClass instance", result);
        assertEquals(GenericConfig.class, result.getInterfaceType());
    }

    @Test
    public void generateInterfaceName_genericClass_returnsValidName() throws Exception {
        String name = invokeGenerateInterfaceName(GenericConfig.class);
        assertNotNull(name);
        String expectedPrefix = GenericConfig.class.getPackage().getName() + "." + GenericConfig.class.getSimpleName();
        assertThat(name, startsWith(expectedPrefix));
        assertThat(name, endsWith("I"));
    }
}
