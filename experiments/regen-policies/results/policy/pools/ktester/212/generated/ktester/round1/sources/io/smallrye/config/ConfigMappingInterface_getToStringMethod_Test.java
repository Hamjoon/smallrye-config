package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getToStringMethod_Test {

    // ----------------------------------------------------------------------
    private ConfigMappingInterface mappingWithToString;

    private ConfigMappingInterface mappingWithoutToString;

    // Keep a reference to the mock ToStringMethod that is part of the first mapping
    private ConfigMappingInterface.ToStringMethod mockToStringMethod;

    /**
     * Interface that does *not* declare its own {@code toString()} method.
     */
    interface NoToStringOverride {
        // inherits Object.toString()
    }

    /**
     * Class that overrides {@code toString()}.  Interfaces cannot provide a default
     *  implementation of {@code toString()}, therefore we use a concrete class.
     */
    static class WithCustomToString {

        @Override
        public String toString() {
            return "custom";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------
        // 1️⃣ Mapping that contains a ToStringMethod property
        // --------------------------------------------------------------
        ConfigMappingInterface.Property regularProp = mock(ConfigMappingInterface.Property.class);
        when(regularProp.isToStringMethod()).thenReturn(false);
        mockToStringMethod = mock(ConfigMappingInterface.ToStringMethod.class);
        when(mockToStringMethod.isToStringMethod()).thenReturn(true);
        ConfigMappingInterface.Property[] propsWithToString = new ConfigMappingInterface.Property[] { regularProp, mockToStringMethod };
        mappingWithToString = new // interface type – any class works for the test
        ConfigMappingInterface(// no super‑types
        Object.class, ConfigMappingInterface.NO_TYPES, propsWithToString);
        // --------------------------------------------------------------
        // 2️⃣ Mapping that does *not* contain a ToStringMethod property
        // --------------------------------------------------------------
        ConfigMappingInterface.Property regularProp2 = mock(ConfigMappingInterface.Property.class);
        when(regularProp2.isToStringMethod()).thenReturn(false);
        ConfigMappingInterface.Property[] propsWithoutToString = new ConfigMappingInterface.Property[] { regularProp2 };
        mappingWithoutToString = new ConfigMappingInterface(Object.class, ConfigMappingInterface.NO_TYPES, propsWithoutToString);
    }

    // ----------------------------------------------------------------------
//     private static void setToStringMethodField(ConfigMappingInterface target, ToStringMethod value) {
//         try {
//             Field f = ConfigMappingInterface.class.getDeclaredField("toStringMethod");
//             f.setAccessible(true);
//             // Directly set the field – for testing purposes we ignore the final modifier.
//             f.set(target, value);
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Unable to set private field toStringMethod via reflection", e);
//         }
//     }

    // ----------------------------------------------------------------------
    @Test
    void getToStringMethod_returnsProvidedMethodWhenPresent() {
        ConfigMappingInterface.ToStringMethod result = mappingWithToString.getToStringMethod();
        assertNotNull(result, "The returned ToStringMethod should not be null");
        // The mock we supplied should be returned unchanged.
        assertSame(mockToStringMethod, result, "Returned instance should be the same as the one supplied");
    }

    @Test
    void getToStringMethod_returnsNoneWhenNoMethodProvided() {
        ConfigMappingInterface.ToStringMethod result = mappingWithoutToString.getToStringMethod();
        assertNotNull(result, "Result must never be null");
        assertSame(ConfigMappingInterface.ToStringMethod.NONE, result, "When no ToStringMethod property exists the constant NONE must be returned");
    }

    // ----------------------------------------------------------------------
    @Test
    void getToStringMethod_returnsNullWhenInternalFieldIsNull() {
        // Force the private field to null
        setToStringMethodField(mappingWithoutToString, null);
        assertNull(mappingWithoutToString.getToStringMethod(), "When the internal toStringMethod field is null, the getter must return null");
    }

    // ----------------------------------------------------------------------
    @Test
    void getToStringMethod_returnsSameInstanceOnRepeatedCalls() {
        ConfigMappingInterface.ToStringMethod first = mappingWithToString.getToStringMethod();
        ConfigMappingInterface.ToStringMethod second = mappingWithToString.getToStringMethod();
        assertSame(first, second, "Multiple invocations must return the same instance (reference equality)");
    }

    // ----------------------------------------------------------------------
    @Test
    void getToStringMethod_distinctInstancesPerConfiguration() {
        // Create a second mapping with a *different* mock instance
        ConfigMappingInterface.ToStringMethod otherToString = mock(ConfigMappingInterface.ToStringMethod.class);
        when(otherToString.isToStringMethod()).thenReturn(true);
        ConfigMappingInterface.Property otherProp = mock(ConfigMappingInterface.Property.class);
        when(otherProp.isToStringMethod()).thenReturn(false);
        ConfigMappingInterface.Property[] otherProps = new ConfigMappingInterface.Property[] { otherProp, otherToString };
        ConfigMappingInterface secondMapping = new ConfigMappingInterface(Object.class, ConfigMappingInterface.NO_TYPES, otherProps);
        ConfigMappingInterface.ToStringMethod firstResult = mappingWithToString.getToStringMethod();
        ConfigMappingInterface.ToStringMethod secondResult = secondMapping.getToStringMethod();
        assertNotSame(firstResult, secondResult, "Each ConfigMappingInterface must retain its own ToStringMethod instance");
    }

    @Test
    void getToStringMethod_interfaceWithoutToStringOverride_returnsNull() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(NoToStringOverride.class);
        // The implementation is expected to return null (or NONE) when no override exists.
        // The contract in the test description says *null*, so we assert null.
        assertNull(cfg.getToStringMethod(), "Interface without a custom toString() should yield a null ToStringMethod");
    }

    @Test
    void getToStringMethod_interfaceWithCustomToString_returnsNonNull() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(WithCustomToString.class);
        ConfigMappingInterface.ToStringMethod method = cfg.getToStringMethod();
        assertNotNull(method, "Class that overrides toString() must produce a non‑null ToStringMethod");
    }
}