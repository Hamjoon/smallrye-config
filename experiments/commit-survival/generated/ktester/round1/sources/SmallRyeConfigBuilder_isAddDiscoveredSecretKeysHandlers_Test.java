package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSource // used for withSources(...)
    mockConfigSource;

    @Mock
    Converter<String> // used for withConverter(...)
    mockStringConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        builder = null;
    }

    private static Stream<Arguments> provideGetterBehaviourCases() {
        return Stream.of(// default – no setter invoked
        Arguments.of(Collections.emptyList(), false, "Default value without any setter should be false"), // single true
        Arguments.of(List.of(true), true, "After setAddDiscoveredSecretKeysHandlers(true) the getter must be true"), // true then false
        Arguments.of(List.of(true, false), false, "Setter true followed by false should leave the flag false"), // true twice
        Arguments.of(List.of(true, true), true, "Calling setAddDiscoveredSecretKeysHandlers(true) twice keeps the flag true"), // false twice
        Arguments.of(List.of(false, false), false, "Calling setAddDiscoveredSecretKeysHandlers(false) twice keeps the flag false"));
    }

    @Test
    void defaultIsAddDiscoveredSecretKeysHandlers_isFalse() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertFalse(result, "The default value of addDiscoveredSecretKeysHandlers should be false");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_toTrue_returnsTrue() {
        // given
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertTrue(result, "After setting to true, isAddDiscoveredSecretKeysHandlers should return true");
    }

    @Test
    void setAddDiscoveredSecretKeysHandlers_toFalse_returnsFalse() {
        // given
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertFalse(result, "After setting to false, isAddDiscoveredSecretKeysHandlers should return false");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideGetterBehaviourCases")
    void getterBehaviour_multipleSetCalls(List<Boolean> setSequence, boolean expected, String description) {
        // Apply each setter value in order
        setSequence.forEach(flag -> builder.setAddDiscoveredSecretKeysHandlers(flag));
        // Verify the getter reflects the last assignment (or default if empty)
        assertEquals(expected, builder.isAddDiscoveredSecretKeysHandlers(), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addDiscoveredSecretKeysHandlers_onFreshBuilder_setsFlagTrue() {
        // when
        builder.addDiscoveredSecretKeysHandlers();
        // then
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Calling addDiscoveredSecretKeysHandlers() on a fresh builder must set the flag to true");
    }

    @Test
    void setFalse_thenAddDiscoveredSecretKeysHandlers_overwritesToTrue() {
        // given
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // when
        builder.addDiscoveredSecretKeysHandlers();
        // then
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers() should override a previous false setting");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_thenSetFalse_overwritesBackToFalse() {
        // given
        builder.addDiscoveredSecretKeysHandlers();
        // when
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // then
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "A subsequent call to setAddDiscoveredSecretKeysHandlers(false) must reset the flag to false");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unrelatedMethods_doNotChangeFlag_whenInitiallyTrue() {
        // given – flag set to true
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // when – invoke unrelated fluent methods
        builder.withDefaultValue("some.key", "value").withProfiles(List.of("dev", "test")).withConverter(String.class, 0, mockStringConverter).withSources(mockConfigSource);
        // then – flag must stay true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Unrelated builder calls must not modify a true flag");
    }

    @Test
    void unrelatedMethods_doNotChangeFlag_whenInitiallyFalse() {
        // given – flag set to false
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // when – invoke unrelated fluent methods
        builder.withSecretKeys("my.secret").withSecretKeysHandlers(new SecretKeysHandler() {

            @Override
            public String decode(String key) {
                // simple deterministic handling for the test
                return "handled-" + key;
            }

            @Override
            public String getName() {
                // a simple identifier for the test handler
                return "testHandler";
            }
        }).withDefaultValue("other.key", "other").withProfiles(List.of("prod"));
        // then – flag must stay false
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Unrelated builder calls must not modify a false flag");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fluentChaining_setTrue_thenOtherCalls_flagRemainsTrue() {
        // when – chain the setter with other fluent calls
        builder.setAddDiscoveredSecretKeysHandlers(true).withConverter(String.class, 0, mockStringConverter).withSources(mockConfigSource).withDefaultValue("a", "b");
        // then
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "After a fluent chain starting with setAddDiscoveredSecretKeysHandlers(true) the flag must stay true");
    }

    @Test
    void fluentChaining_setFalse_thenOtherCalls_flagRemainsFalse() {
        // when – chain the setter with other fluent calls
        builder.setAddDiscoveredSecretKeysHandlers(false).withConverter(String.class, 0, mockStringConverter).withSources(mockConfigSource).withSecretKeys("key1", "key2");
        // then
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "After a fluent chain starting with setAddDiscoveredSecretKeysHandlers(false) the flag must stay false");
    }
}
