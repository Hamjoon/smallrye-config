package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getName_Test {

    private ConfigValue configWithName;

    private ConfigValue configWithoutName;

    @BeforeEach
    void setupBeforeEach() {
        // Create a ConfigValue that has a name and one that does not.
        configWithName = ConfigValue.builder().withName("my.prop").build();
        configWithoutName = ConfigValue.builder().// name remains null
        build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and guarantee a clean state for the next test.
        configWithName = null;
        configWithoutName = null;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(Arguments.of("Regular non‑empty name", ConfigValue.builder().withName("my.property").build(), "my.property"), Arguments.of("Empty string is a valid name", ConfigValue.builder().withName("").build(), ""), Arguments.of("Builder allows a null name – getName() returns null", ConfigValue.builder().withName(null).build(), null), Arguments.of("Profiled property name (starts with '%') is returned unchanged", ConfigValue.builder().withName("%dev.my.prop").build(), "%dev.my.prop"));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("Name with leading/trailing whitespace", ConfigValue.builder().withName(" my.prop ").build(), " my.prop "), Arguments.of("Unicode characters in name", ConfigValue.builder().withName("属性.键").build(), "属性.键"), Arguments.of("Name containing a newline character", ConfigValue.builder().withName("line1\nline2").build(), "line1\nline2"), Arguments.of("Percent sign inside the name (not first character)", ConfigValue.builder().withName("dev%prod.prop").build(), "dev%prod.prop"), Arguments.of("Multiple profile‑like segments", ConfigValue.builder().withName("%dev.%test.prop").build(), "%dev.%test.prop"));
    }

    private static Stream<Arguments> immutabilityProvider() {
        ConfigValue base = ConfigValue.builder().withName("immutable.prop").build();
        return Stream.of(Arguments.of("withConfigSourceName does not change the name", base, base.withConfigSourceName("mySource"), "immutable.prop"), Arguments.of("withValue does not change the name", base, base.withValue("someValue"), "immutable.prop"));
    }

    @Test
    void getName_returnsNameProvidedInBuilder() {
        // given
        // (configWithName is prepared in @BeforeEach)
        // when
        String name = configWithName.getName();
        // then
        assertEquals("my.prop", name, "The name returned by getName() should match the value set via the builder.");
    }

    @Test
    void getName_returnsNullWhenNameNotSet() {
        // given
        // (configWithoutName is prepared in @BeforeEach)
        // when
        String name = configWithoutName.getName();
        // then
        assertNull(name, "When a name is not supplied, getName() should return null.");
    }

    @Test
    void getName_isPreservedWhenClonedViaFrom() {
        // given
        ConfigValue original = ConfigValue.builder().withName("original.name").withValue("someValue").build();
        // when
        ConfigValue cloned = original.from().build();
        // then
        assertEquals(original.getName(), cloned.getName(), "Cloned ConfigValue must retain the same name as the original.");
        assertEquals(original.getValue(), cloned.getValue(), "Cloned ConfigValue must retain the same value as the original.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBehaviorProvider")
    void getName_basicBehavior(String description, ConfigValue configValue, String expected) {
        // when
        String actual = configValue.getName();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getName_withNameUpdatesCreatesNewInstance() {
        // given
        ConfigValue original = ConfigValue.builder().withName("original.name").build();
        // when
        ConfigValue updated = original.withName("new.name");
        // then
        assertEquals("new.name", updated.getName(), "The updated ConfigValue must reflect the new name.");
        assertEquals("original.name", original.getName(), "The original ConfigValue must remain unchanged (immutability).");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialCharactersProvider")
    void getName_specialCharacters(String description, ConfigValue configValue, String expected) {
        // when
        String actual = configValue.getName();
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("immutabilityProvider")
    void getName_immutabilityAfterOtherWithMethods(String description, ConfigValue original, ConfigValue updated, String expected) {
        // when
        String actual = updated.getName();
        // then
        assertEquals(expected, actual, description);
        // also verify original stayed unchanged
        assertEquals("immutable.prop", original.getName(), "Original instance must retain its original name.");
    }

    @Test
    void getName_builderWithoutNameReturnsNull() {
        // given
        ConfigValue cv = ConfigValue.builder().build();
        // when
        String name = cv.getName();
        // then
        assertNull(name, "If the builder is used without a name, getName() must return null.");
    }

    @Test
    void getName_largeNameIsReturnedUnchanged() {
        // given a 10 000‑character string consisting of 'a'
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        ConfigValue cv = ConfigValue.builder().withName(longName).build();
        // when
        String actual = cv.getName();
        // then
        assertEquals(10_000, actual.length(), "The length of the returned name should match the length of the input.");
        assertEquals(longName, actual, "The large name must be returned exactly as it was set, without truncation.");
    }

    @Test
    void getName_withNameNullOverridesExistingName() {
        // given
        ConfigValue original = ConfigValue.builder().withName("temp").build();
        // when
        ConfigValue updated = original.withName(null);
        // then
        assertNull(updated.getName(), "Calling withName(null) must replace the stored name with null.");
        // original must stay unchanged
        assertEquals("temp", original.getName(), "The original ConfigValue should retain its original name.");
    }
}
