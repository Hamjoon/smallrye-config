package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassName_Test {

    /**
     * Simple marker interface used only for constructing a {@link ConfigMappingInterface}
     * instance in the tests.
     */
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    /**
     * Another marker interface to ensure distinct class names are produced.
     */
    @ConfigMapping(prefix = "other")
    interface OtherConfig {
    }

    @Test
    void getClassName_returnsExpectedValue_forDummyConfig() {
        // given: a ConfigMappingInterface instance for DummyConfig
        ConfigMappingInterface configMapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // expected format: <full‑qualified‑name><hashcode><"Impl">
        String expected = DummyConfig.class.getName() + DummyConfig.class.getName().hashCode() + "Impl";
        // when
        String actual = configMapping.getClassName();
        // then
        assertNotNull(actual, "className should never be null");
        assertEquals(expected, actual, "className does not match the expected format for DummyConfig");
    }

    @Test
    void getClassName_returnsDifferentValues_forDifferentInterfaces() {
        // given: two distinct ConfigMappingInterface instances
        ConfigMappingInterface dummyMapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface otherMapping = new ConfigMappingInterface(OtherConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // expected values for each interface
        String dummyExpected = DummyConfig.class.getName() + DummyConfig.class.getName().hashCode() + "Impl";
        String otherExpected = OtherConfig.class.getName() + OtherConfig.class.getName().hashCode() + "Impl";
        // when
        String dummyActual = dummyMapping.getClassName();
        String otherActual = otherMapping.getClassName();
        // then
        assertEquals(dummyExpected, dummyActual, "DummyConfig class name does not follow the expected format");
        assertEquals(otherExpected, otherActual, "OtherConfig class name does not follow the expected format");
        assertNotEquals(dummyActual, otherActual, "Class names for different interfaces should not be equal");
    }

    @Test
    void getClassName_isConsistentAcrossMultipleCalls() {
        // given
        ConfigMappingInterface configMapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        String firstCall = configMapping.getClassName();
        // when
        String secondCall = configMapping.getClassName();
        String thirdCall = configMapping.getClassName();
        // then
        assertEquals(firstCall, secondCall, "Subsequent calls should return the same value");
        assertEquals(firstCall, thirdCall, "Subsequent calls should return the same value");
    }
}
