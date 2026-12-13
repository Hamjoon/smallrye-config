package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourceName_Test {

    /**
     * Asserts that two {@link ConfigValue} objects have identical state for all
     *  fields except the config source name.
     */
    private static void assertAllOtherFieldsEqual(ConfigValue expected, ConfigValue actual) {
        assertEquals(expected.getName(), actual.getName(), "name");
        assertEquals(expected.getValue(), actual.getValue(), "value");
        assertEquals(expected.getRawValue(), actual.getRawValue(), "rawValue");
        assertEquals(expected.getProfile(), actual.getProfile(), "profile");
        assertEquals(expected.getConfigSourceOrdinal(), actual.getConfigSourceOrdinal(), "configSourceOrdinal");
        assertEquals(expected.getConfigSourcePosition(), actual.getConfigSourcePosition(), "configSourcePosition");
        assertEquals(expected.getLineNumber(), actual.getLineNumber(), "lineNumber");
        assertEquals(expected.getExtendedExpressionHandler(), actual.getExtendedExpressionHandler(), "extendedExpressionHandler");
        assertEquals(expected.getProblems(), actual.getProblems(), "problems list");
    }

    /**
     * Verify that {@code withConfigSourceName} creates a new {@link ConfigValue}
     * that contains the supplied source name while preserving the other
     * attributes of the original instance.
     */
    @Test
    void shouldSetConfigSourceNameWhenAbsent() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(10).build();
        // when
        ConfigValue cloned = original.withConfigSourceName("mySource");
        // then
        assertNotNull(cloned);
        assertEquals("mySource", cloned.getConfigSourceName(), "The config source name should be set to the supplied value");
        // other fields must stay identical
        assertEquals(original.getName(), cloned.getName());
        assertEquals(original.getValue(), cloned.getValue());
        assertEquals(original.getRawValue(), cloned.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), cloned.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), cloned.getLineNumber());
    }

    /**
     * Verify that calling {@code withConfigSourceName} on a {@link ConfigValue}
     * that already has a source name replaces the previous one.
     */
    @Test
    void shouldOverrideExistingConfigSourceName() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withConfigSourceName("oldSource").build();
        // when
        ConfigValue overridden = original.withConfigSourceName("newSource");
        // then
        assertEquals("newSource", overridden.getConfigSourceName(), "The config source name should be overridden with the new value");
        // other attributes remain the same
        assertEquals(original.getName(), overridden.getName());
        assertEquals(original.getValue(), overridden.getValue());
    }

    /**
     * Verify that the returned instance is a distinct object (i.e. not the same
     * reference) and that {@code equals} still holds when the source name is
     * the only differing attribute (the {@code equals} contract of
     * {@link ConfigValue} ignores the source name).
     */
    @Test
    void shouldReturnNewInstanceAndPreserveEqualitySemantics() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").build();
        // when
        ConfigValue withName = original.withConfigSourceName("someSource");
        // then
        assertNotSame(original, withName, "A new ConfigValue instance must be created");
        assertEquals(original.getName(), withName.getName());
        assertEquals(original.getValue(), withName.getValue());
        // The equals implementation of ConfigValue does not consider the
        // config source name, therefore the two objects should still be equal.
        assertEquals(original, withName, "ConfigValue equality should ignore the config source name");
    }

    @Test
    void shouldReplaceSourceNameWhenOriginalHasNoProblems() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceName("src1").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
    }

    @Test
    void shouldReplaceSourceNameWhenProblemsListIsExplicitlyEmpty() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("456").withConfigSourceName("srcA").noProblems().build();
        ConfigValue result = original.withConfigSourceName("srcB");
        assertEquals("srcB", result.getConfigSourceName());
        assertEquals("456", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepProblemsAndClearValueWhenOriginalHasProblems() {
        // adjusted constructor
        Problem p = new Problem("msg");
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("789").withConfigSourceName("srcX").withProblems(Collections.singletonList(p)).build();
        ConfigValue result = original.withConfigSourceName("srcY");
        assertEquals("srcY", result.getConfigSourceName());
        // value must be cleared because problems are present
        assertNull(result.getValue(), "value must be null when problems exist");
        // problems must be preserved
        assertEquals(1, result.getProblems().size());
        assertEquals(p, result.getProblems().get(0));
        // other fields unchanged
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldAllowNullSourceName() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("abc").withConfigSourceName("srcOld").build();
        ConfigValue result = original.withConfigSourceName(null);
        assertNull(result.getConfigSourceName(), "source name should become null");
        assertAllOtherFieldsEqual(original, result);
        assertEquals("abc", result.getValue());
    }

    @Test
    void shouldTreatExplicitEmptyProblemsListLikeNoProblems() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("val").withConfigSourceName("src").// explicit empty list
        withProblems(new ArrayList<>()).build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertEquals("val", result.getValue());
        assertTrue(result.getProblems().isEmpty(), "problems list should stay empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveValueWhenProblemsIsNull() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("val").withConfigSourceName("src").// null problems list
        withProblems(null).build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertEquals("val", result.getValue());
        assertNull(result.getProblems(), "problems list should remain null");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldCopyAllAdditionalAttributesUnchanged() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("${raw}").withProfile("dev").withConfigSourceName("src1").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(42).withExtendedExpressionHandler("handler").noProblems().build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("val", result.getValue());
    }

    @Test
    void shouldReplaceEmptyOriginalSourceName() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceName("").build();
        ConfigValue result = original.withConfigSourceName("newSrc");
        assertEquals("newSrc", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
    }

    @Test
    void shouldAllowSettingEmptySourceName() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceName("src").build();
        ConfigValue result = original.withConfigSourceName("");
        assertEquals("", result.getConfigSourceName(), "source name should become empty string");
        assertAllOtherFieldsEqual(original, result);
        assertEquals("123", result.getValue());
    }

    @Test
    void shouldPreserveMultipleProblemsAndClearValue() {
        // adjusted constructor
        Problem p1 = new Problem("msg1");
        // adjusted constructor
        Problem p2 = new Problem("msg2");
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("bad").withConfigSourceName("src").withProblems(Arrays.asList(p1, p2)).build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "value must be cleared when problems exist");
        assertEquals(2, result.getProblems().size());
        assertTrue(result.getProblems().containsAll(Arrays.asList(p1, p2)));
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveZeroOrdinalAndPosition() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("zero").withConfigSourceName("src").withConfigSourceOrdinal(0).withConfigSourcePosition(0).build();
        ConfigValue result = original.withConfigSourceName("src");
        assertEquals(0, result.getConfigSourceOrdinal());
        assertEquals(0, result.getConfigSourcePosition());
        assertEquals("src", result.getConfigSourceName());
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveMaxIntOrdinalAndPosition() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("max").withConfigSourceName("src").withConfigSourceOrdinal(Integer.MAX_VALUE).withConfigSourcePosition(Integer.MAX_VALUE).build();
        ConfigValue result = original.withConfigSourceName("src");
        assertEquals(Integer.MAX_VALUE, result.getConfigSourceOrdinal());
        assertEquals(Integer.MAX_VALUE, result.getConfigSourcePosition());
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepNullValueWhenNoProblems() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue(null).withConfigSourceName("src").noProblems().build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "null value must stay null");
        assertTrue(result.getProblems().isEmpty(), "problems list should be empty");
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldKeepNullValueWhenProblemsExist() {
        // adjusted constructor
        Problem p = new Problem("msg");
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue(null).withConfigSourceName("src").withProblems(Collections.singletonList(p)).build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("src2", result.getConfigSourceName());
        assertNull(result.getValue(), "value remains null");
        assertEquals(1, result.getProblems().size());
        assertEquals(p, result.getProblems().get(0));
        assertAllOtherFieldsEqual(original, result);
    }

    @Test
    void shouldPreserveProfiledNameAndProfileWhenChangingSourceName() {
        ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withValue("devVal").withConfigSourceName("src").withProfile("dev").build();
        ConfigValue result = original.withConfigSourceName("src2");
        assertEquals("%dev.my.prop", result.getName(), "full name must stay profiled");
        assertEquals("my.prop", result.getNameProfiled(), "profile‑stripped name");
        assertEquals("dev", result.getProfile(), "profile must stay unchanged");
        assertEquals("src2", result.getConfigSourceName());
        assertEquals("devVal", result.getValue());
        // other fields (ordinal, position, etc.) are default 0 / -1, verify they are unchanged
        assertAllOtherFieldsEqual(original, result);
    }
}
