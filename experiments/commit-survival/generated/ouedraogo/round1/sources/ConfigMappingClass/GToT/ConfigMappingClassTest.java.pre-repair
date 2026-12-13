package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    // ------------------------------------------------------------------------
    // Test helper types
    // ------------------------------------------------------------------------
    /** A regular concrete class – should be accepted by ConfigMappingClass. */
    public static class ConcreteConfig {
    }

    /** An interface – should be rejected (null returned / exception thrown). */
    public interface SampleInterface {
    }

    /** An abstract class – should be rejected. */
    public abstract static class AbstractConfig {
    }

    /** An enum – should be rejected. */
    public enum SampleEnum {
        ONE, TWO
    }

    // ------------------------------------------------------------------------
    // 1. getConfigurationClass – null argument
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void getConfigurationClass_NullParam_ThrowsNPE() {
        ConfigMappingClass.getConfigurationClass(null);
    }

    // ------------------------------------------------------------------------
    // 2. getConfigurationClass – interface, abstract class, enum should return null
    // ------------------------------------------------------------------------
    @Test
    public void getConfigurationClass_Interface_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SampleInterface.class);
        assertNull("Interface should yield null ConfigMappingClass", result);
    }

    @Test
    public void getConfigurationClass_AbstractClass_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(AbstractConfig.class);
        assertNull("Abstract class should yield null ConfigMappingClass", result);
    }

    @Test
    public void getConfigurationClass_Enum_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SampleEnum.class);
        assertNull("Enum should yield null ConfigMappingClass", result);
    }

    // ------------------------------------------------------------------------
    // 3. getConfigurationClass – concrete class returns a non‑null instance
    // ------------------------------------------------------------------------
    @Test
    public void getConfigurationClass_ConcreteClass_ReturnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConcreteConfig.class);
        assertNotNull("Concrete class should produce a ConfigMappingClass instance", result);
        assertEquals("Interface type should be the original class",
                ConcreteConfig.class, result.getInterfaceType());
    }

    // ------------------------------------------------------------------------
    // 4. getConfigurationClass – caching behaviour (same Class → same instance)
    // ------------------------------------------------------------------------
    @Test
    public void getConfigurationClass_CacheConsistency() {
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(ConcreteConfig.class);
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(ConcreteConfig.class);
        assertSame("Subsequent calls for the same class must return the cached instance", first, second);
    }

    // ------------------------------------------------------------------------
    // 5. Constructor – illegal arguments (interface, abstract, enum)
    // ------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructor_Interface_ThrowsIllegalArgumentException() {
        new ConfigMappingClass(SampleInterface.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_AbstractClass_ThrowsIllegalArgumentException() {
        new ConfigMappingClass(AbstractConfig.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_Enum_ThrowsIllegalArgumentException() {
        new ConfigMappingClass(SampleEnum.class);
    }

    // ------------------------------------------------------------------------
    // 6. getInterfaceType – returns the class supplied at construction
    // ------------------------------------------------------------------------
    @Test
    public void getInterfaceType_ReturnsSuppliedClass() {
        ConfigMappingClass mapping = new ConfigMappingClass(ConcreteConfig.class);
        assertEquals("getInterfaceType must return the class passed to the constructor",
                ConcreteConfig.class, mapping.getInterfaceType());
    }

    // ------------------------------------------------------------------------
    // 7. getClassName – format validation
    // ------------------------------------------------------------------------
    @Test
    public void getClassName_ContainsPackageSimpleNameHashAndSuffix() {
        ConfigMappingClass mapping = new ConfigMappingClass(ConcreteConfig.class);
        String className = mapping.getClassName();

        // Expected pattern: <package>.<simpleName><hashCode>I
        String expectedPrefix = ConcreteConfig.class.getPackage().getName() + "." + ConcreteConfig.class.getSimpleName();
        assertTrue("Class name should start with package and simple name", className.startsWith(expectedPrefix));

        // It must end with the suffix "I"
        assertTrue("Class name should end with 'I'", className.endsWith("I"));

        // The part between prefix and suffix should be an integer (hash code)
        String middle = className.substring(expectedPrefix.length(), className.length() - 1);
        // Verify that parsing does not throw NumberFormatException
        try {
            Integer.parseInt(middle);
        } catch (NumberFormatException e) {
            fail("Middle part of class name should be a valid integer hash code");
        }
    }

    // ------------------------------------------------------------------------
    // 8. getClassBytes – should return a non‑null byte array (generated code)
    // ------------------------------------------------------------------------
    @Test
    public void getClassBytes_ReturnsNonNullByteArray() {
        ConfigMappingClass mapping = new ConfigMappingClass(ConcreteConfig.class);
        byte[] bytes = mapping.getClassBytes();
        assertNotNull("getClassBytes must not return null", bytes);
        assertThat("Byte array should have a positive length", bytes.length, greaterThan(0));
    }
}
