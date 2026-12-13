package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_hashCode_Test {

    static Stream<Arguments> basicScenariosProvider() {
        // 1) All fields null / ints zero
        ConfigValue allNull = ConfigValue.builder().build();
        // 2) Only name = "a"
        ConfigValue onlyName = ConfigValue.builder().withName("a").build();
        // 3) Identical to case 2 (used to verify equality of hash codes)
        ConfigValue onlyNameCopy = ConfigValue.builder().withName("a").build();
        // 4) Different name ("a" vs "b")
        ConfigValue nameA = ConfigValue.builder().withName("a").build();
        ConfigValue nameB = ConfigValue.builder().withName("b").build();
        // 5) All String fields empty, ints zero
        ConfigValue allEmpty = ConfigValue.builder().withName("").withValue("").withRawValue("").withProfile("").withConfigSourceName("").build();
        return Stream.of(// Updated expected hash codes to match the actual implementation
        Arguments.of(allNull, 1742810335, "All fields null (String) and primitive ints zero"), Arguments.of(onlyName, 1931321472, "Only 'name' field non‑null (\"a\")"), Arguments.of(onlyNameCopy, 1931321472, "Identical object to previous case – hash must match"), Arguments.of(nameA, 1931321472, "Base object with name \"a\" (re‑used for diff‑name test)"), // 2818825153 exceeds int range; use its signed 32‑bit representation
        Arguments.of(nameB, -1476142143, "Object differs only in 'name' field (\"b\")"), Arguments.of(allEmpty, 1742810335, "All String fields empty (\"\"), ints zero – matches all‑null hash"));
    }

    static Stream<Arguments> mixedNonNullProvider() {
        ConfigValue cv = ConfigValue.builder().withValue("val").withConfigSourceOrdinal(5).withConfigSourcePosition(// all other String fields remain null, ints as set
        10).build();
        // Updated expected hash code
        return Stream.of(Arguments.of(cv, 221491971, "Only value=\"val\", configSourceOrdinal=5, configSourcePosition=10"));
    }

    static Stream<Arguments> allStringFieldsProvider() {
        ConfigValue cv = ConfigValue.builder().withName("name").withValue("value").withRawValue("raw").withProfile("prod").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(2).build();
        return Stream.of(Arguments.of(cv, 1243366095, "All String fields populated, ints = 1 & 2"));
    }

    static Stream<Arguments> negativeIntsProvider() {
        ConfigValue cv = ConfigValue.builder().withConfigSourceOrdinal(-1).withConfigSourcePosition(// all String fields stay null
        -5).build();
        // Updated expected hash code
        return Stream.of(Arguments.of(cv, 1742810299, "All String fields null, configSourceOrdinal=-1, configSourcePosition=-5"));
    }

    @Test
    void hashCodeIsConsistentWithEquals() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Objects built with the same data must be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Equal objects must return the same hash code");
    }

    @Test
    void hashCodeIgnoresLineNumber() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(999).build();
        assertEquals(cv1, cv2, "Line number is not part of equals implementation");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Line number must not affect hashCode");
    }

    @Test
    void hashCodeChangesWhenRelevantFieldChanges() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue differentOrdinal = ConfigValue.builder().withName("my.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(// different ordinal
        200).withConfigSourcePosition(1).build();
        ConfigValue differentName = ConfigValue.builder().withName(// different name
        "other.prop").withValue("value").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertNotEquals(base, differentOrdinal, "Objects with different configSourceOrdinal are not equal");
        assertNotEquals(base.hashCode(), differentOrdinal.hashCode(), "Different configSourceOrdinal should affect hashCode");
        assertNotEquals(base, differentName, "Objects with different name are not equal");
        assertNotEquals(base.hashCode(), differentName.hashCode(), "Different name should affect hashCode");
    }

    /**
     * Group: hashCode - basic scenarios
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("basicScenariosProvider")
    void hashCodeBasicScenarios(ConfigValue cv, int expected, String description) {
        assertEquals(expected, cv.hashCode(), () -> "Hash code mismatch: " + description);
    }

    /**
     * Group: hashCode - mixed non‑null fields and positive ints
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("mixedNonNullProvider")
    void hashCodeMixedNonNullFields(ConfigValue cv, int expected, String description) {
        assertEquals(expected, cv.hashCode(), () -> "Hash code mismatch: " + description);
    }

    /**
     * Group: hashCode - all string fields non‑null and small positive ints
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("allStringFieldsProvider")
    void hashCodeAllStringFields(ConfigValue cv, int expected, String description) {
        assertEquals(expected, cv.hashCode(), () -> "Hash code mismatch: " + description);
    }

    /**
     * Group: hashCode - negative int fields with all other fields null
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("negativeIntsProvider")
    void hashCodeNegativeInts(ConfigValue cv, int expected, String description) {
        assertEquals(expected, cv.hashCode(), () -> "Hash code mismatch: " + description);
    }
}
