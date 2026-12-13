package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    // -----------------------------------------------------------------------
    // Helper types used for the tests
    // -----------------------------------------------------------------------
    public interface TestInterface {
        String value();
    }

    public abstract static class AbstractConfig {
        public abstract String get();
    }

    public enum TestEnum {
        ONE, TWO
    }

    public static class SimpleConfig {
        public String hello() {
            return "world";
        }
    }

    // -----------------------------------------------------------------------
    // Tests for the public static factory method getConfigurationClass(...)
    // -----------------------------------------------------------------------
    @Test
    public void testGetConfigurationClassReturnsInstanceForConcreteClass() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertNotNull("Expected a ConfigMappingClass instance for a concrete class", cfg);
        assertSame("The returned instance should implement ConfigMappingMetadata", ConfigMappingMetadata.class, cfg.getClass().getInterfaces()[0]);

        // verify the metadata methods
        assertEquals(SimpleConfig.class, cfg.getInterfaceType());
        String expectedName = SimpleConfig.class.getPackage().getName() + "." +
                SimpleConfig.class.getSimpleName() +
                SimpleConfig.class.getName().hashCode() +
                "I";
        assertEquals(expectedName, cfg.getClassName());

        // verify that the ClassValue cache returns the same object on a second call
        ConfigMappingClass cached = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertSame("ClassValue should cache the ConfigMappingClass instance", cfg, cached);
    }

    @Test
    public void testGetConfigurationClassReturnsNullForInterface() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(TestInterface.class);
        assertNull("Interface types should result in null ConfigMappingClass", cfg);
    }

    @Test
    public void testGetConfigurationClassReturnsNullForAbstractClass() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(AbstractConfig.class);
        assertNull("Abstract classes should result in null ConfigMappingClass", cfg);
    }

    @Test
    public void testGetConfigurationClassReturnsNullForEnum() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(TestEnum.class);
        assertNull("Enum types should result in null ConfigMappingClass", cfg);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationClassRejectsNull() {
        ConfigMappingClass.getConfigurationClass(null);
    }

    // -----------------------------------------------------------------------
    // Tests for the constructor behaviour (which internally calls generateInterfaceName)
    // -----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorThrowsForInterface() {
        new ConfigMappingClass(TestInterface.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorThrowsForAbstractClass() {
        new ConfigMappingClass(AbstractConfig.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorThrowsForEnum() {
        new ConfigMappingClass(TestEnum.class);
    }

    // -----------------------------------------------------------------------
    // Direct reflective test of the private static generateInterfaceName method
    // -----------------------------------------------------------------------
    @Test
    public void testGenerateInterfaceNameThrowsForInvalidTypes() throws Exception {
        Method genMethod = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        genMethod.setAccessible(true);

        // Interface
        try {
            genMethod.invoke(null, TestInterface.class);
            fail("Expected IllegalArgumentException for interface");
        } catch (InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(IllegalArgumentException.class));
        }

        // Abstract class
        try {
            genMethod.invoke(null, AbstractConfig.class);
            fail("Expected IllegalArgumentException for abstract class");
        } catch (InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(IllegalArgumentException.class));
        }

        // Enum
        try {
            genMethod.invoke(null, TestEnum.class);
            fail("Expected IllegalArgumentException for enum");
        } catch (InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(IllegalArgumentException.class));
        }
    }

    @Test
    public void testGenerateInterfaceNameProducesExpectedStringForConcreteClass() throws Exception {
        Method genMethod = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        genMethod.setAccessible(true);

        String generated = (String) genMethod.invoke(null, SimpleConfig.class);
        String expected = SimpleConfig.class.getPackage().getName() + "." +
                SimpleConfig.class.getSimpleName() +
                SimpleConfig.class.getName().hashCode() +
                "I";

        assertEquals("Generated interface name does not match expected pattern", expected, generated);
    }

    // -----------------------------------------------------------------------
    // Test the getClassBytes method – we simply verify that it returns the same
    // byte array that ConfigMappingGenerator.generate would produce.
    // -----------------------------------------------------------------------
    @Test
    public void testGetClassBytesReturnsGeneratedBytes() {
        ConfigMappingClass cfg = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertNotNull("ConfigMappingClass instance must not be null", cfg);

        byte[] fromMethod = cfg.getClassBytes();
        assertNotNull("getClassBytes should not return null", fromMethod);
        assertTrue("Generated byte array should contain at least one byte", fromMethod.length > 0);

        // Direct call to the generator should give the same result (the generator is deterministic)
        byte[] direct = ConfigMappingGenerator.generate(SimpleConfig.class, cfg.getClassName());
        assertArrayEquals("Byte arrays from getClassBytes() and direct generator call must match", direct, fromMethod);
    }
}
