package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ConfigValue_getName_Test {

    /**
     * Supplies the three scenarios required by the specification.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// regular non‑empty name
        Arguments.of("my.property", "my.property"), // empty string name – should be returned unchanged, not NPE
        Arguments.of("", ""), // null name – builder permits null, method should return null
        Arguments.of(null, null));
    }

    @Test
    void getNameReturnsNameProvidedInBuilder() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.property").build();
        // when
        String name = configValue.getName();
        // then
        assertEquals("my.property", name);
    }

    @Test
    void getNameIsIndependentFromOtherFields() {
        // given a ConfigValue with many fields set
        ConfigValue configValue = ConfigValue.builder().withName("another.prop").withValue("someValue").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(5).withLineNumber(10).build();
        // when
        String name = configValue.getName();
        // then
        assertEquals("another.prop", name);
    }

    @Test
    void getNameReflectsChangesWhenClonedAndModified() {
        // given an original ConfigValue
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("orig").build();
        // when we clone and change the name via the builder returned by {@code from()}
        ConfigValue cloned = original.from().withName("cloned.name").build();
        // then the cloned instance reports the new name while the original stays unchanged
        assertEquals("cloned.name", cloned.getName());
        assertEquals("original.name", original.getName());
    }

    @Test
    void getNameReturnsNullWhenBuilderDidNotSetIt() {
        // given a ConfigValue built without a name (builder defaults to null)
        ConfigValue configValue = ConfigValue.builder().build();
        // when
        String name = configValue.getName();
        // then
        assertNull(name);
    }

    /**
     * Parameterised test that verifies {@link ConfigValue#getName()} returns exactly the value
     * supplied to the builder – including empty strings and {@code null}.
     *
     * The test data originates from the JSON test case description.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'', expected=''{1}''")
    @MethodSource("nameProvider")
    void getNameReturnsExpected(String inputName, String expected) {
        // given – build a ConfigValue with the supplied name (null is allowed)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        if (inputName != null) {
            builder.withName(inputName);
        } else {
            // explicitly set null to make the intention clear
            builder.withName(null);
        }
        ConfigValue configValue = builder.build();
        // when
        String actual = configValue.getName();
        // then
        assertEquals(expected, actual);
    }
}
