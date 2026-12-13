package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_toString_Test {

    private static Stream<Arguments> representationProvider() {
        return Stream.of(// Standard case with all fields set to typical non‑null values.
        Arguments.of(ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(5).withLineNumber(10).build(), "ConfigValue{name='my.prop', value='123', rawValue='123', profile='dev', configSourceName='mySource', configSourceOrdinal=100, configSourcePosition=5, lineNumber=10}", "Standard case with all fields set"), // Name starts with '%' (profiled property). The leading '%' is part of the name.
        Arguments.of(ConfigValue.builder().withName("%prod.my.prop").withValue("value").withRawValue("raw").withProfile("prod").withConfigSourceName("source").withConfigSourceOrdinal(200).withConfigSourcePosition(1).withLineNumber(0).build(), "ConfigValue{name='%prod.my.prop', value='value', rawValue='raw', profile='prod', configSourceName='source', configSourceOrdinal=200, configSourcePosition=1, lineNumber=0}", "Name starting with '%' should be rendered verbatim"), // All object fields are null (builder permits null).
        Arguments.of(ConfigValue.builder().withName(null).withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(0).build(), "ConfigValue{name='null', value='null', rawValue='null', profile='null', configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}", "All textual fields null"), // Empty strings for all textual fields.
        Arguments.of(ConfigValue.builder().withName("").withValue("").withRawValue("").withProfile("").withConfigSourceName("").withConfigSourceOrdinal(42).withConfigSourcePosition(7).withLineNumber(3).build(), "ConfigValue{name='', value='', rawValue='', profile='', configSourceName='', configSourceOrdinal=42, configSourcePosition=7, lineNumber=3}", "Empty string fields"), // Value contains a single quote – no escaping performed.
        Arguments.of(ConfigValue.builder().withName("quote.test").withValue("O'Reilly").withRawValue("raw").withProfile("test").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(2).withLineNumber(3).build(), "ConfigValue{name='quote.test', value='O'Reilly', rawValue='raw', profile='test', configSourceName='src', configSourceOrdinal=1, configSourcePosition=2, lineNumber=3}", "Single‑quote inside value"));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Profile field is null while all other fields are non‑null.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue("raw").withProfile(null).withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='val', rawValue='raw', profile='null', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Null profile"), // Config source name is null, others set.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName(null).withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='val', rawValue='raw', profile='dev', configSourceName='null', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Null config source name"), // Value field is null, rawValue non‑null.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue(null).withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='null', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Null value"), // Raw value field is null, value non‑null.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue(null).withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='val', rawValue='null', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Null rawValue"), // Name contains spaces.
        Arguments.of(ConfigValue.builder().withName("name with spaces").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='name with spaces', value='val', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Name containing spaces"), // Name contains multiple '%' characters but does not start with '%'.
        Arguments.of(ConfigValue.builder().withName("pre%mid%post").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='pre%mid%post', value='val', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Multiple '%' inside name"), // Negative lineNumber.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(-1).build(), "ConfigValue{name='edge.case', value='val', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=2, lineNumber=-1}", "Negative lineNumber"), // Maximum int value for configSourceOrdinal.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(Integer.MAX_VALUE).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='val', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=2147483647, configSourcePosition=2, lineNumber=5}", "Maximum int for configSourceOrdinal"), // Large configSourcePosition value.
        Arguments.of(ConfigValue.builder().withName("edge.case").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(999_999).withLineNumber(5).build(), "ConfigValue{name='edge.case', value='val', rawValue='raw', profile='dev', configSourceName='src', configSourceOrdinal=10, configSourcePosition=999999, lineNumber=5}", "Large configSourcePosition"), // Unicode characters in fields.
        Arguments.of(ConfigValue.builder().withName("unicode-✓").withValue("välüe").withRawValue("råw").withProfile("pröfile").withConfigSourceName("söurce").withConfigSourceOrdinal(10).withConfigSourcePosition(2).withLineNumber(5).build(), "ConfigValue{name='unicode-✓', value='välüe', rawValue='råw', profile='pröfile', configSourceName='söurce', configSourceOrdinal=10, configSourcePosition=2, lineNumber=5}", "Unicode characters"));
    }

    @Test
    void toStringAllFieldsPopulated() {
        // given
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("raw").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(5).withLineNumber(42).build();
        String expected = "ConfigValue{name='my.prop', value='value', rawValue='raw', profile='dev', " + "configSourceName='mySource', configSourceOrdinal=123, configSourcePosition=5, lineNumber=42}";
        // when
        String actual = cv.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toStringWithOnlyName() {
        // given – only the mandatory field (name) is set; everything else stays null / 0
        ConfigValue cv = ConfigValue.builder().withName("only.name").build();
        String expected = "ConfigValue{name='only.name', value='null', rawValue='null', profile='null', " + "configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";
        // when
        String actual = cv.toString();
        // then
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("representationProvider")
    void toStringRepresentation(ConfigValue cv, String expected, String description) {
        // when
        String actual = cv.toString();
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("edgeCasesProvider")
    void toStringEdgeCases(ConfigValue cv, String expected, String description) {
        // when
        String actual = cv.toString();
        // then
        assertEquals(expected, actual, description);
    }
}