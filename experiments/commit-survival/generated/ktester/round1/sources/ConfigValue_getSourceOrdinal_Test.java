package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceOrdinal_Test {

    /**
     * Supplies the data for {@link #getSourceOrdinal_singleOrdinal(int, int)}.
     */
    private static Stream<Arguments> singleOrdinalProvider() {
        return Stream.of(// default when not set (builder default is 0)
        Arguments.of(0, 0), // typical positive value
        Arguments.of(42, 42), // negative values are allowed
        Arguments.of(-1, -1), // edge: max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // edge: min int
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void getSourceOrdinal_returnsDefaultWhenNotSet() {
        // Build a ConfigValue without explicitly setting the config source ordinal.
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("value").build();
        // The builder does not assign a default ordinal, therefore the underlying field
        // should be the Java default for int, i.e. 0.
        assertEquals(0, configValue.getSourceOrdinal(), "When the ordinal is not set the source ordinal should be 0");
    }

    @Test
    void getSourceOrdinal_returnsConfiguredOrdinal() {
        int expectedOrdinal = 777;
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("value").withConfigSourceOrdinal(expectedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getSourceOrdinal(), "The source ordinal returned by getSourceOrdinal() must match the value supplied via the builder");
    }

    @Test
    void getSourceOrdinal_isConsistentWithConfigSourceOrdinalMethod() {
        int expectedOrdinal = 2500;
        ConfigValue configValue = ConfigValue.builder().withName("another.prop").withValue("anotherValue").withConfigSourceOrdinal(expectedOrdinal).build();
        // Directly call the public getter that the implementation delegates to.
        int viaDelegate = configValue.getSourceOrdinal();
        int viaExplicit = configValue.getConfigSourceOrdinal();
        assertEquals(viaDelegate, viaExplicit, "getSourceOrdinal() should delegate to getConfigSourceOrdinal() and therefore return the same value");
        assertEquals(expectedOrdinal, viaDelegate, "Both getters must return the ordinal that was set in the builder");
    }

    /**
     * Parameterised test covering the basic “single‑value” scenarios.
     * The builder is used only once; the expected ordinal must be returned
     * unchanged by {@code getSourceOrdinal()}.
     */
    @ParameterizedTest(name = "{index}: ordinal={0} → expected={1}")
    @MethodSource("singleOrdinalProvider")
    void getSourceOrdinal_singleOrdinal(int suppliedOrdinal, int expectedOrdinal) {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withValue("value").withConfigSourceOrdinal(suppliedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getSourceOrdinal(), "The source ordinal returned must match the ordinal supplied to the builder");
    }

    @Test
    void getSourceOrdinal_overriddenAfterBuild() {
        // initial ordinal 10, then overridden to 99
        ConfigValue original = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(10).build();
        ConfigValue overridden = original.withConfigSourceOrdinal(99);
        assertEquals(99, overridden.getSourceOrdinal(), "After overriding the ordinal, getSourceOrdinal() must reflect the new value");
    }

    @Test
    void getSourceOrdinal_multipleOverrides() {
        // 10 → 20 → 30, the last one wins
        ConfigValue cv = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(10).build().withConfigSourceOrdinal(20).withConfigSourceOrdinal(30);
        assertEquals(30, cv.getSourceOrdinal(), "When withConfigSourceOrdinal() is called repeatedly, the last supplied value must be returned");
    }

    @Test
    void getSourceOrdinal_overrideWithZero() {
        // start with 123, then set to 0
        ConfigValue cv = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(123).build().withConfigSourceOrdinal(0);
        assertEquals(0, cv.getSourceOrdinal(), "Overriding a non‑zero ordinal with zero must result in zero being returned");
    }

    @Test
    void getSourceOrdinal_changePositionDoesNotAffectOrdinal() {
        ConfigValue cv = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(55).withConfigSourcePosition(// unrelated field
        99).build();
        assertEquals(55, cv.getSourceOrdinal(), "Changing the config source position must not modify the stored ordinal");
    }

    @Test
    void getSourceOrdinal_changeNameDoesNotAffectOrdinal() {
        ConfigValue cv = ConfigValue.builder().withName("original.prop").withValue("v").withConfigSourceOrdinal(77).build().withName(// rename after creation
        "my.property");
        assertEquals(77, cv.getSourceOrdinal(), "Altering the property name after the ordinal is set must leave the ordinal unchanged");
    }

    @Test
    void getSourceOrdinal_copyAndOverrideViaFrom() {
        // Create an original instance with ordinal 5
        ConfigValue original = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(5).build();
        // Use the builder returned by from() to create a copy with a different ordinal
        ConfigValue copy = original.from().withConfigSourceOrdinal(15).build();
        assertEquals(15, copy.getSourceOrdinal(), "The copied ConfigValue must reflect the overridden ordinal");
        assertEquals(5, original.getSourceOrdinal(), "The original ConfigValue must remain unchanged after from().withConfigSourceOrdinal(...).build()");
    }

    @Test
    void getSourceOrdinal_builderOrdinal() {
        ConfigValue cv = ConfigValue.builder().withName("prop").withValue("v").withConfigSourceOrdinal(33).build();
        assertEquals(33, cv.getSourceOrdinal(), "When the ConfigValue is built via the builder with an ordinal, getSourceOrdinal() must return it");
    }
}
