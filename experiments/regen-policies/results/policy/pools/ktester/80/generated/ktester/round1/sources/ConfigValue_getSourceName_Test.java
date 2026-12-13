package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceName_Test {

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(arguments("When the ConfigValue instance is built with a non‑null config source name, " + "getSourceName() should return exactly the same string.", "my-config-source", "my-config-source"), arguments("When the ConfigValue instance is built with a null config source name, " + "getSourceName() should propagate the null value.", null, null), arguments("When the ConfigValue instance is built with an empty string as the config source name, " + "getSourceName() should return the empty string unchanged.", "", ""));
    }

    private static Stream<Arguments> mutationProvider() {
        return Stream.of(arguments("After calling withConfigSourceName(\"new-config-source\") the source name must be updated.", "initial-source", "new-config-source", "new-config-source"), arguments("Calling withConfigSourceName(null) should clear the source name (resulting in null).", "initial-source", null, null));
    }

    @Test
    void getSourceNameReturnsConfiguredName() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName("MyCustomSource").build();
        // when
        String sourceName = configValue.getSourceName();
        // then
        assertEquals("MyCustomSource", sourceName, "The source name should be the one supplied via the builder");
    }

    @Test
    void getSourceNameReturnsNullWhenNotConfigured() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").// no config source name is set
        build();
        // when
        String sourceName = configValue.getSourceName();
        // then
        assertNull(sourceName, "When no config source name is provided the method should return null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBehaviorProvider")
    void getSourceNameBasicBehavior(String description, String configuredName, String expected) {
        // given – build a ConfigValue with the supplied config source name (may be null)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withValue("someValue");
        if (configuredName != null) {
            builder = builder.withConfigSourceName(configuredName);
        } else {
            // explicitly set null to make the intent clear (builder may accept null)
            builder = builder.withConfigSourceName(null);
        }
        ConfigValue configValue = builder.build();
        // when
        String actual = configValue.getSourceName();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getSourceNameWhitespaceHandling() {
        // given
        String whitespaceName = "   leading and trailing   ";
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName(whitespaceName).build();
        // when
        String actual = configValue.getSourceName();
        // then
        assertEquals(whitespaceName, actual, "The source name should preserve leading and trailing whitespace.");
    }

    @Test
    void getSourceNameSpecialCharacters() {
        // given
        String special = "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName(special).build();
        // when
        String actual = configValue.getSourceName();
        // then
        assertEquals(special, actual, "The source name should be returned unchanged when it consists solely of punctuation and symbols.");
    }

    @Test
    void getSourceNameUnicodeCharacters() {
        // given
        String unicode = "配置源🚀🌍";
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName(unicode).build();
        // when
        String actual = configValue.getSourceName();
        // then
        assertEquals(unicode, actual, "Unicode characters and emojis must be preserved exactly.");
    }

    @Test
    void getSourceNameVeryLongName() {
        // given – generate a string of several thousand 'L' characters
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('L');
        }
        String veryLongName = sb.toString();
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName(veryLongName).build();
        // when
        String actual = configValue.getSourceName();
        // then
        assertEquals(veryLongName, actual, "The full very‑long source name should be returned without truncation.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mutationProvider")
    void getSourceNameAfterMutation(String description, String initialName, String mutation, String expected) {
        // given – start with an initial config source name (may be null)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withValue("someValue");
        if (initialName != null) {
            builder = builder.withConfigSourceName(initialName);
        }
        ConfigValue original = builder.build();
        // when – apply the mutation (the method returns a new ConfigValue)
        ConfigValue mutated = original.withConfigSourceName(mutation);
        // then – the mutated instance should reflect the new name
        assertEquals(expected, mutated.getSourceName(), description);
        // also verify that the original instance is unchanged (important for immutability)
        assertEquals(initialName, original.getSourceName(), "Original ConfigValue should retain its original source name.");
    }

    @Test
    void getSourceNameAfterBuilderCopy() {
        // given – original ConfigValue with a specific source name
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName("original-source").build();
        // when – obtain a builder from the original, change the source name and build a copy
        ConfigValue copy = original.from().withConfigSourceName("copied-source").build();
        // then – the copy reflects the new name
        assertEquals("copied-source", copy.getSourceName(), "The copied ConfigValue should return the updated source name.");
        // and the original remains unchanged
        assertEquals("original-source", original.getSourceName(), "The original ConfigValue must keep its original source name.");
    }
}