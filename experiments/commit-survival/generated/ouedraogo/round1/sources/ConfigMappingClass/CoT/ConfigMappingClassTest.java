package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    /* -------------------------------------------------
     *  Helper types used for the various edge‑case tests
     * ------------------------------------------------- */

    // a regular (concrete) class – the happy‑path target
    public static class ConcreteConfig {
        // no members required
    }

    // an interface – should be rejected by the factory / constructor
    public interface ConfigInterface {
    }

    // an abstract class – should be rejected
    public abstract static class AbstractConfig {
    }

    // an enum – should be rejected
    public enum ConfigEnum {
        ONE, TWO
    }

    /* -------------------------------------------------
     *  1.  Public API extraction (for documentation)
     * -------------------------------------------------
     *
     *   public ConfigMappingClass(Class<?> classType)
     *   public Class<?> getInterfaceType()
     *   public String getClassName()
     *   public byte[] getClassBytes()
     *
     *   // package‑private static factory
     *   static ConfigMappingClass getConfigurationClass(Class<?> classType)
     *
     */

    /* -------------------------------------------------
     *  2.  Basic happy‑path tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorAndBasicAccessors_happyPath() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);

        // the interface type stored inside must be the original class
        assertEquals(ConcreteConfig.class, cfg.getInterfaceType());

        // class name must contain package, simple name, hashcode and the trailing “I”
        String className = cfg.getClassName();
        assertNotNull(className);
        assertTrue(className.startsWith(ConcreteConfig.class.getPackage().getName() + "."));
        assertTrue(className.contains(ConcreteConfig.class.getSimpleName()));
        assertTrue(className.endsWith("I"));
        // the hashCode part should be the hash of the fully‑qualified name
        int expectedHash = ConcreteConfig.class.getName().hashCode();
        assertTrue(className.contains(String.valueOf(expectedHash)));
    }

    @Test
    public void testGetClassBytes_returnsByteArray() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);
        byte[] bytes = cfg.getClassBytes();

        // The generator is external – we only assert that a non‑null byte array is returned.
        assertNotNull("Class bytes should not be null", bytes);
        // At least one byte should be present (a class file is never empty)
        assertTrue("Class bytes should contain data", bytes.length > 0);
    }

    /* -------------------------------------------------
     *  3.  Factory method edge‑case tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationClass_nullArgument_throwsNPE() {
        // Assert.checkNotNullParam throws NPE when the argument is null
        ConfigMappingClass.getConfigurationClass(null);
    }

    @Test
    public void testGetConfigurationClass_interfaceReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConfigInterface.class);
        assertNull("Factory should return null for an interface", result);
    }

    @Test
    public void testGetConfigurationClass_abstractClassReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(AbstractConfig.class);
        assertNull("Factory should return null for an abstract class", result);
    }

    @Test
    public void testGetConfigurationClass_enumReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConfigEnum.class);
        assertNull("Factory should return null for an enum", result);
    }

    @Test
    public void testGetConfigurationClass_concreteClassReturnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(ConcreteConfig.class);
        assertNotNull("Factory should return a ConfigMappingClass for a concrete class", result);
        assertEquals(ConcreteConfig.class, result.getInterfaceType());
    }

    /* -------------------------------------------------
     *  4.  Constructor edge‑case tests (illegal arguments)
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_interface_throwsIllegalArgumentException() {
        new ConfigMappingClass(ConfigInterface.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_abstractClass_throwsIllegalArgumentException() {
        new ConfigMappingClass(AbstractConfig.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_enum_throwsIllegalArgumentException() {
        new ConfigMappingClass(ConfigEnum.class);
    }

    /* -------------------------------------------------
     *  5.  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void testInterfaceNameUniqueness_forDifferentClasses() {
        ConfigMappingClass cfg1 = new ConfigMappingClass(ConcreteConfig.class);
        // create a second dummy concrete class to ensure different hash part
        class AnotherConcrete { }
        ConfigMappingClass cfg2 = new ConfigMappingClass(AnotherConcrete.class);

        assertNotEquals("Class names for different types must differ", cfg1.getClassName(), cfg2.getClassName());
    }

    @Test
    public void testClassNameConsistentAcrossMultipleCalls() {
        ConfigMappingClass cfg = new ConfigMappingClass(ConcreteConfig.class);
        String first = cfg.getClassName();
        String second = cfg.getClassName();
        assertEquals("Class name should be stable across calls", first, second);
    }
}
