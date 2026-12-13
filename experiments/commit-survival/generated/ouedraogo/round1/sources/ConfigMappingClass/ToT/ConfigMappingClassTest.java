package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    /* --------------------------------------------------------------
     *  Helper types used for the various test scenarios
     * -------------------------------------------------------------- */
    // A regular concrete class – the “happy path”
    public static class SimpleConfig {
        // no members needed
    }

    // An interface without type parameters – should be rejected
    public interface SimpleInterface { }

    // An interface with a type parameter – should be accepted (treated as concrete for the purpose of this class)
    public interface GenericInterface<T> { }

    // An abstract class – should be rejected
    public abstract static class AbstractConfig { }

    // An enum – should be rejected
    public enum SampleEnum { ONE, TWO }

    // A concrete class that extends another concrete class (still concrete)
    public static class SubConfig extends SimpleConfig { }

    /* --------------------------------------------------------------
     *  Tests for the static factory method getConfigurationClass(...)
     * -------------------------------------------------------------- */

    @Test
    public void getConfigurationClass_validConcreteClass_returnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertNotNull("Result must not be null for a concrete class", result);
        assertSame("Subsequent calls must return the cached instance",
                result,
                ConfigMappingClass.getConfigurationClass(SimpleConfig.class));
    }

    @Test
    public void getConfigurationClass_validSubclass_returnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SubConfig.class);
        assertNotNull(result);
        assertEquals(SubConfig.class, result.getInterfaceType());
    }

    @Test
    public void getConfigurationClass_interfaceWithoutTypeParameters_returnsNull() {
        // According to the implementation an interface without type parameters is filtered out.
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SimpleInterface.class);
        assertNull("Interface without type parameters should result in null", result);
    }

    @Test
    public void getConfigurationClass_interfaceWithGenerics_isAccepted() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(GenericInterface.class);
        assertNotNull("Interface with type parameters should be accepted", result);
        assertEquals(GenericInterface.class, result.getInterfaceType());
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

    @Test(expected = IllegalArgumentException.class)
    public void getConfigurationClass_nullArgument_throwsException() {
        ConfigMappingClass.getConfigurationClass(null);
    }

    /* --------------------------------------------------------------
     *  Tests for the instance methods defined by ConfigMappingMetadata
     * -------------------------------------------------------------- */

    @Test
    public void instance_getInterfaceType_returnsOriginalClass() {
        ConfigMappingClass cmc = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        assertEquals(SimpleConfig.class, cmc.getInterfaceType());
    }

    @Test
    public void instance_getClassName_followsNamingConvention() {
        ConfigMappingClass cmc = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        String className = cmc.getClassName();

        // Expected pattern: <package>.<simpleName><hashCode>I
        String expectedPrefix = SimpleConfig.class.getPackage().getName() + "." + SimpleConfig.class.getSimpleName();
        assertTrue("Class name must start with package and simple name", className.startsWith(expectedPrefix));
        assertTrue("Class name must end with 'I'", className.endsWith("I"));
        // The part between the prefix and the trailing 'I' must be an integer (hashCode)
        String hashPart = className.substring(expectedPrefix.length(), className.length() - 1);
        // Verify that the hash part can be parsed as an integer
        try {
            Integer.parseInt(hashPart);
        } catch (NumberFormatException e) {
            fail("Hash part of class name is not a valid integer: " + hashPart);
        }
    }

    @Test
    public void instance_getClassBytes_isNotNull() {
        ConfigMappingClass cmc = ConfigMappingClass.getConfigurationClass(SimpleConfig.class);
        byte[] bytes = cmc.getClassBytes();
        assertNotNull("Class bytes must not be null", bytes);
        // The exact content is generated by ConfigMappingGenerator – we only assert non‑emptiness.
        assertThat("Class bytes should contain at least one byte", bytes.length, greaterThan(0));
    }

    /* --------------------------------------------------------------
     *  Direct tests for the private static generateInterfaceName logic
     *  (indirectly exercised via the constructor)
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidInterface_throwsException() {
        // The constructor calls generateInterfaceName which should reject an interface without type parameters.
        new ConfigMappingClass(SimpleInterface.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidAbstractClass_throwsException() {
        new ConfigMappingClass(AbstractConfig.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidEnum_throwsException() {
        new ConfigMappingClass(SampleEnum.class);
    }

    @Test
    public void constructor_validClass_generatesConsistentName() {
        ConfigMappingClass cmc = new ConfigMappingClass(SimpleConfig.class);
        String generated = cmc.getClassName();

        // Re‑create the expected name using the same algorithm
        String expected = SimpleConfig.class.getPackage().getName() + "." +
                SimpleConfig.class.getSimpleName() +
                SimpleConfig.class.getName().hashCode() + "I";

        assertEquals("Generated interface name must match the algorithm", expected, generated);
    }
}
