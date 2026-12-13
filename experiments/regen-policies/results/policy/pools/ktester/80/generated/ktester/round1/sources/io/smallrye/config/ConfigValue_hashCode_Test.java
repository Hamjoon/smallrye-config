package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConfigValue_hashCode_Test {

    /**
     * Helper to build a {@link ConfigValue} with all fields explicitly set.
     */
    private static ConfigValue buildValue(String name, String value, String rawValue, String profile, String configSourceName, int configSourceOrdinal, int configSourcePosition) {
        return ConfigValue.builder().withName(name).withValue(value).withRawValue(rawValue).withProfile(profile).withConfigSourceName(configSourceName).withConfigSourceOrdinal(configSourceOrdinal).withConfigSourcePosition(configSourcePosition).build();
    }

    static Stream<Arguments> singleValueHashCodeProvider() {
        return Stream.of(// all fields null / zero
        arguments("all fields null or zero", buildValue(null, null, null, null, null, 0, 0), 1742779335), // only name non‑null
        arguments("single non‑null name field", buildValue("key", null, null, null, null, 0, 0), 1562658814), // only value non‑null
        arguments("single non‑null value field", buildValue(null, "val", null, null, null, 0, 0), 221491806), // only rawValue non‑null
        arguments("single non‑null rawValue field", buildValue(null, null, "raw", null, null, 0, 0), -1569025785), // only profile non‑null
        arguments("single non‑null profile field", buildValue(null, null, null, "dev", null, 0, 0), 407549098), // only configSourceName non‑null
        arguments("single non‑null configSourceName field", buildValue(null, null, null, null, "src", 0, 0), 1852506563), // only numeric fields non‑zero
        arguments("only numeric fields non‑zero", buildValue(null, null, null, null, null, 5, 3), 1742810493), // name and value populated
        arguments("name and value populated", buildValue("key", "val", null, null, null, 0, 0), 41340285), // all reference fields empty strings
        arguments("all reference fields empty strings", buildValue("", "", "", "", "", 0, 0), 1742810335), // Unicode character in name
        arguments("unicode character in name", buildValue("é", null, null, null, null, 0, 0), -1922229496), // all fields populated
        arguments("all fields populated", buildValue("key", "val", "raw", "dev", "src", 100, 5), -201090443));
    }

    static Stream<Arguments> hashCodeEqualityProvider() {
        ConfigValue baseA = buildValue("a", "1", "r", "p", "src", 10, 2);
        ConfigValue baseB = buildValue("a", "1", "r", "p", "src", 10, 2);
        ConfigValue diffName = buildValue("b", "1", "r", "p", "src", 10, 2);
        ConfigValue diffOrdinal = buildValue("a", "1", "r", "p", "src", 11, 2);
        return Stream.of(// identical objects – hash codes must be equal
        arguments("identical objects (hash codes must match)", baseA, baseB, true), // different name – hash codes must differ
        arguments("different name (hash codes must differ)", baseA, diffName, false), // numeric difference – hash codes must differ
        arguments("different configSourceOrdinal (hash codes must differ)", baseA, diffOrdinal, false));
    }

    /**
     * Verify that repeated calls to {@code hashCode()} on the same instance return the same value.
     */
    @Test
    void hashCode_isConsistent() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        int first = cv.hashCode();
        int second = cv.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    /**
     * Two {@code ConfigValue} instances that are equal according to {@code equals()}
     * must return the same hash code.
     */
    @Test
    void equalObjects_haveSameHashCode() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Objects built with identical data must be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must have identical hash codes");
    }

    /**
     * Objects that differ in at least one significant field usually have different hash codes.
     * The test checks a few typical variations.
     */
    @Test
    void differentObjects_mostlyDifferentHashCodes() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue differentName = ConfigValue.builder().withName("other.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue differentOrdinal = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(// changed
        200).withConfigSourcePosition(1).build();
        assertNotEquals(base, differentName, "Objects with different names are not equal");
        assertNotEquals(base.hashCode(), differentName.hashCode(), "Objects with different names should usually have different hash codes");
        assertNotEquals(base, differentOrdinal, "Objects with different source ordinals are not equal");
        assertNotEquals(base.hashCode(), differentOrdinal.hashCode(), "Objects with different source ordinals should usually have different hash codes");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleValueHashCodeProvider")
    void hashCode_singleValueScenarios(String description, ConfigValue cv, int expected) {
        assertEquals(expected, cv.hashCode(), () -> "Hash code mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("hashCodeEqualityProvider")
    void hashCode_equalityScenarios(String description, ConfigValue a, ConfigValue b, boolean expectEqual) {
        if (expectEqual) {
            assertEquals(a.hashCode(), b.hashCode(), () -> "Expected equal hash codes for scenario: " + description);
        } else {
            assertNotEquals(a.hashCode(), b.hashCode(), () -> "Expected different hash codes for scenario: " + description);
        }
    }
}
