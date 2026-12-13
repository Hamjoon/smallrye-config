package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingClassTest {

    /* -------------------------------------------------
     *  Helper types used for the tests
     * ------------------------------------------------- */

    /** Simple concrete class – should be accepted */
    public static class SimpleConcrete {}

    /** Simple interface without type parameters – should be rejected (null) */
    public interface SimpleInterface {}

    /** Interface with type parameters – should be accepted */
    public interface GenericInterface<T> {}

    /** Abstract class – should be rejected (null) */
    public abstract static class AbstractBase {}

    /** Enum – should be rejected (null) */
    public enum SimpleEnum { A, B }

    /* -------------------------------------------------
     *  Tests for static factory method getConfigurationClass
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getConfigurationClass_NullParameter_ThrowsException() {
        ConfigMappingClass.getConfigurationClass(null);
    }

    @Test
    public void getConfigurationClass_InterfaceWithoutGenerics_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SimpleInterface.class);
        assertNull("Interface without generic parameters must yield null", result);
    }

    @Test
    public void getConfigurationClass_InterfaceWithGenerics_ReturnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(GenericInterface.class);
        assertNotNull("Interface with generic parameters should be accepted", result);
        assertEquals(GenericInterface.class, result.getInterfaceType());
    }

    @Test
    public void getConfigurationClass_AbstractClass_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(AbstractBase.class);
        assertNull("Abstract class must yield null", result);
    }

    @Test
    public void getConfigurationClass_Enum_ReturnsNull() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SimpleEnum.class);
        assertNull("Enum type must yield null", result);
    }

    @Test
    public void getConfigurationClass_ConcreteClass_ReturnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        assertNotNull("Concrete class must be wrapped in ConfigMappingClass", result);
        assertEquals(SimpleConcrete.class, result.getInterfaceType());
    }

    /* -------------------------------------------------
     *  Tests for the generated interface name
     * ------------------------------------------------- */

    @Test
    public void generatedInterfaceName_MatchesExpectedPattern() {
        ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        assertNotNull(mapping);

        String expected = SimpleConcrete.class.getPackage().getName() + "." +
                SimpleConcrete.class.getSimpleName() +
                SimpleConcrete.class.getName().hashCode() +
                "I";

        assertEquals("Generated interface name does not match expected format",
                expected, mapping.getClassName());
    }

    /* -------------------------------------------------
     *  Tests for the ConfigMappingMetadata contract
     * ------------------------------------------------- */

    @Test
    public void getInterfaceType_ReturnsOriginalClass() {
        ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        assertEquals(SimpleConcrete.class, mapping.getInterfaceType());
    }

    @Test
    public void getClassName_ReturnsGeneratedName() {
        ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        String expected = SimpleConcrete.class.getPackage().getName() + "." +
                SimpleConcrete.class.getSimpleName() +
                SimpleConcrete.class.getName().hashCode() +
                "I";
        assertEquals(expected, mapping.getClassName());
    }

    @Test
    public void getClassBytes_IsNotNullAndNonEmpty() {
        ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        assertNotNull("Class bytes must not be null", mapping.getClassBytes());
        assertThat("Class bytes should contain at least one byte", mapping.getClassBytes().length, greaterThan(0));
    }

    /* -------------------------------------------------
     *  Additional edge‑case: repeated calls return the same cached instance
     * ------------------------------------------------- */

    @Test
    public void getConfigurationClass_CacheReturnsSameInstance() {
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(SimpleConcrete.class);
        assertSame("ClassValue cache should return the same ConfigMappingClass instance", first, second);
    }
}
