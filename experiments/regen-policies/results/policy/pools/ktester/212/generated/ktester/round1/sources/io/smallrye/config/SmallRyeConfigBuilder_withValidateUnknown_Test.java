package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class SmallRyeConfigBuilder_withValidateUnknown_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary
        builder = null;
    }

    private static Stream<Arguments> provideValidateValues() {
        return Stream.of(Arguments.of(true, "true"), Arguments.of(false, "false"));
    }

    @Test
    void withValidateUnknown_true_setsDefaultValue() {
        // when
        builder.withValidateUnknown(true);
        // then
        String expectedKey = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        String expectedValue = Boolean.toString(true);
        assertTrue(builder.getDefaultValues().containsKey(expectedKey), "Default values should contain the validation key");
        assertEquals(expectedValue, builder.getDefaultValues().get(expectedKey), "Default value for validation key should match the supplied boolean");
    }

    @Test
    void withValidateUnknown_false_setsDefaultValue() {
        // when
        builder.withValidateUnknown(false);
        // then
        String expectedKey = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        String expectedValue = Boolean.toString(false);
        assertTrue(builder.getDefaultValues().containsKey(expectedKey), "Default values should contain the validation key");
        assertEquals(expectedValue, builder.getDefaultValues().get(expectedKey), "Default value for validation key should match the supplied boolean");
    }

    @Test
    void withValidateUnknown_true_setsDefaultValue_and_returnsSameInstance() {
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(true);
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertTrue(builder.getDefaultValues().containsKey(key), "Default values should contain the validation key");
        assertEquals("true", builder.getDefaultValues().get(key), "Stored value must be the string \"true\"");
    }

    @Test
    void withValidateUnknown_false_setsDefaultValue_and_returnsSameInstance() {
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(false);
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertTrue(builder.getDefaultValues().containsKey(key), "Default values should contain the validation key");
        assertEquals("false", builder.getDefaultValues().get(key), "Stored value must be the string \"false\"");
    }

    /**
     * Group: withValidateUnknown - override previous value **
     */
    @Test
    void withValidateUnknown_overwritesPreviousValue() {
        // first call true
        SmallRyeConfigBuilder firstReturned = builder.withValidateUnknown(true);
        assertSame(builder, firstReturned);
        // second call false – should overwrite
        SmallRyeConfigBuilder secondReturned = builder.withValidateUnknown(false);
        assertSame(builder, secondReturned);
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertEquals("false", builder.getDefaultValues().get(key), "Second call must overwrite the value with \"false\"");
    }

    /**
     * Group: withValidateUnknown - default state (no call) **
     */
    @Test
    void withValidateUnknown_defaultState_containsNoKey() {
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertFalse(builder.getDefaultValues().containsKey(key), "Before any call, the map must not contain the validation key");
    }

    /**
     * Group: withValidateUnknown - repeat same value **
     */
    @Test
    void withValidateUnknown_repeatTrue_isIdempotent() {
        SmallRyeConfigBuilder first = builder.withValidateUnknown(true);
        SmallRyeConfigBuilder second = builder.withValidateUnknown(true);
        assertSame(builder, first);
        assertSame(builder, second);
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertEquals("true", builder.getDefaultValues().get(key));
    }

    @Test
    void withValidateUnknown_repeatFalse_isIdempotent() {
        SmallRyeConfigBuilder first = builder.withValidateUnknown(false);
        SmallRyeConfigBuilder second = builder.withValidateUnknown(false);
        assertSame(builder, first);
        assertSame(builder, second);
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertEquals("false", builder.getDefaultValues().get(key));
    }

    /**
     * Group: withValidateUnknown - preserve other default values **
     */
    @Test
    void withValidateUnknown_preservesExistingDefaultValues() {
        // add a custom default value before calling withValidateUnknown
        builder.withDefaultValue("my.custom.key", "customValue");
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(true);
        assertSame(builder, returned);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("customValue", defaults.get("my.custom.key"), "Existing custom default must stay untouched");
        assertEquals("true", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Validation flag must be stored as \"true\"");
    }

    /**
     * Group: withValidateUnknown - override manually set validation default **
     */
    @Test
    void withValidateUnknown_overwritesManuallySetValidationKey() {
        // user manually set a wrong value
        builder.withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, "foo");
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(false);
        assertSame(builder, returned);
        String stored = builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN);
        assertEquals("false", stored, "Manual value must be overwritten by the canonical \"false\"");
    }

    /**
     * Group: withValidateUnknown - fluent chaining with other builder methods **
     */
    @Test
    void withValidateUnknown_fluentChainingWithOtherMethods() {
        SmallRyeConfigBuilder afterValidate = builder.withValidateUnknown(true);
        assertSame(builder, afterValidate);
        // chain another builder call
        SmallRyeConfigBuilder afterDefault = builder.withDefaultValue("another.key", "anotherValue");
        assertSame(builder, afterDefault);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("true", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Validation flag must be present");
        assertEquals("anotherValue", defaults.get("another.key"), "Chained default value must be present");
    }

    @ParameterizedTest(name = "withValidateUnknown({0}) stores \"{1}\"")
    @MethodSource("provideValidateValues")
    void withValidateUnknown_parameterized(boolean input, String expectedString) {
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(input);
        assertSame(builder, returned);
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertEquals(expectedString, builder.getDefaultValues().get(key), "Stored value must match the boolean converted to string");
    }
}