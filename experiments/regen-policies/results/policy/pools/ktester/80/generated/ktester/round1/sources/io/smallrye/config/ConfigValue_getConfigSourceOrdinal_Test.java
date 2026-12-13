package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourceOrdinal_Test {

    @Test
    void getConfigSourceOrdinal_returnsDefault_whenNotSet() {
        // Build a ConfigValue without explicitly setting the ordinal.
        // According to the implementation the default is 0 (the primitive default).
        ConfigValue configValue = ConfigValue.builder().withName("default.ordinal").build();
        assertEquals(0, configValue.getConfigSourceOrdinal(), "When the ordinal is not set the default value should be 0");
    }

    @Test
    void getConfigSourceOrdinal_returnsValueProvidedByBuilder() {
        int expectedOrdinal = 1234;
        ConfigValue configValue = ConfigValue.builder().withName("custom.ordinal").withConfigSourceOrdinal(expectedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getConfigSourceOrdinal(), "The ordinal returned must match the one supplied via the builder");
    }

    @Test
    void getConfigSourceOrdinal_isConsistentWithGetSourceOrdinal() {
        int expectedOrdinal = 777;
        ConfigValue configValue = ConfigValue.builder().withName("delegation.test").withConfigSourceOrdinal(expectedOrdinal).build();
        // getSourceOrdinal() is defined in the ConfigValue interface as a delegation to
        // getConfigSourceOrdinal(). Verifying both return the same value guarantees the
        // delegation contract.
        assertEquals(expectedOrdinal, configValue.getConfigSourceOrdinal(), "Direct accessor should return the expected ordinal");
        assertEquals(expectedOrdinal, configValue.getSourceOrdinal(), "Delegating accessor should return the same ordinal");
    }

    @Test
    void withConfigSourceOrdinal_createsNewInstanceLeavingOriginalUnchanged() {
        int originalOrdinal = 10;
        int newOrdinal = 20;
        ConfigValue original = ConfigValue.builder().withName("immutable.test").withConfigSourceOrdinal(originalOrdinal).build();
        ConfigValue mutated = original.withConfigSourceOrdinal(newOrdinal);
        // Original instance must stay unchanged
        assertEquals(originalOrdinal, original.getConfigSourceOrdinal(), "Original instance must retain its original ordinal");
        // New instance must reflect the new ordinal
        assertEquals(newOrdinal, mutated.getConfigSourceOrdinal(), "New instance must contain the ordinal supplied to withConfigSourceOrdinal");
    }

    @ParameterizedTest(name = "[{index}] ordinal={0} → expected={0}")
    @CsvSource({ "0", "100", "-1", // Integer.MAX_VALUE
    "2147483647", // Integer.MIN_VALUE
    "-2147483648" })
    void getConfigSourceOrdinal_returnsBuilderValue(int ordinal) {
        // Build a ConfigValue with the supplied ordinal.
        ConfigValue configValue = ConfigValue.builder().withName("test.ordinal").withConfigSourceOrdinal(ordinal).build();
        assertEquals(ordinal, configValue.getConfigSourceOrdinal(), "The ordinal returned must match the value supplied via the builder");
    }

    @Test
    void getConfigSourceOrdinal_reflectsOrdinalAfterWithConfigSourceOrdinal_defaultZero() {
        // Start with default ordinal (0) then override to 42.
        ConfigValue configValue = ConfigValue.builder().withName("override.default").build().withConfigSourceOrdinal(42);
        assertEquals(42, configValue.getConfigSourceOrdinal(), "Ordinal should reflect the value supplied to withConfigSourceOrdinal");
    }

    @Test
    void getConfigSourceOrdinal_reflectsOrdinalAfterWithConfigSourceOrdinal_initialSet() {
        // Start with ordinal 10 then override to 99.
        ConfigValue configValue = ConfigValue.builder().withName("override.initial").withConfigSourceOrdinal(10).build().withConfigSourceOrdinal(99);
        assertEquals(99, configValue.getConfigSourceOrdinal(), "Ordinal should reflect the overridden value supplied to withConfigSourceOrdinal");
    }

    @Test
    void getConfigSourceOrdinal_unchangedAfterWithConfigSourceName() {
        ConfigValue configValue = ConfigValue.builder().withName("name.change").withConfigSourceOrdinal(5).build().withConfigSourceName("custom-source");
        assertEquals(5, configValue.getConfigSourceOrdinal(), "Changing the source name must not modify the ordinal");
    }

    @Test
    void getConfigSourceOrdinal_unchangedAfterWithValue() {
        ConfigValue configValue = ConfigValue.builder().withName("value.change").withConfigSourceOrdinal(7).build().withValue("someValue");
        assertEquals(7, configValue.getConfigSourceOrdinal(), "Changing the config value must not modify the ordinal");
    }

    @Test
    void getConfigSourceOrdinal_unchangedAfterProfileAndNameChanges() {
        ConfigValue configValue = ConfigValue.builder().withName("profiled.name").withConfigSourceOrdinal(12345).build().withProfile("dev").withName("%dev.my.prop");
        assertEquals(12345, configValue.getConfigSourceOrdinal(), "Profiling and name changes must not affect the ordinal");
    }
}