package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import io.smallrye.config.ConfigValue;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceName_Test {

    private ConfigValue.ConfigValueBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Obtain a fresh builder for each test to avoid cross‑test contamination.
        builder = ConfigValue.builder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the builder reference – not strictly necessary but keeps the
        // test class tidy and makes the intent explicit.
        builder = null;
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(// default – no source name set
        Arguments.of("null", "When a ConfigValue instance is created without specifying a config source name, getSourceName() should return null."), // explicit non‑empty name
        Arguments.of("my-config-source", "After setting a non‑empty config source name via withConfigSourceName(\"my-config-source\"), getSourceName() must return the exact same string."), // explicit empty string
        Arguments.of("", "If the config source name is explicitly set to an empty string, getSourceName() should return an empty string (not null)."), // explicit null (builder call with null)
        Arguments.of("null", "When the config source name is explicitly set to null via withConfigSourceName(null), getSourceName() should return null."));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        String whitespace = "   ";
        String special = "config-source-!@#$%^&*()_+";
        String unicode = "配置源";
        // ZERO WIDTH SPACE
        String zeroWidth = "\u200B";
        // 10 000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(Arguments.of(whitespace, "String containing only whitespace characters should be returned unchanged."), Arguments.of(special, "String containing special punctuation characters should be returned unchanged."), Arguments.of(unicode, "Unicode (non‑ASCII) characters must be preserved."), Arguments.of(zeroWidth, "Zero‑width character string is a non‑null string and should be returned unchanged."), Arguments.of(longString, "Very long config source name (10 000 characters) must be returned without truncation."));
    }

    @Test
    void getSourceName_returnsConfiguredName() {
        // given
        builder.withName("my.prop").withConfigSourceName("customSource");
        // when
        ConfigValue configValue = builder.build();
        // then
        assertEquals("customSource", configValue.getSourceName(), "The source name should be the one supplied via the builder");
    }

    @Test
    void getSourceName_returnsNullWhenNotSet() {
        // given – builder without a source name
        builder.withName("my.prop");
        // when
        ConfigValue configValue = builder.build();
        // then
        assertNull(configValue.getSourceName(), "When no source name is supplied the method should return null");
    }

    @Test
    void getSourceName_fromConfigLookup_matchesConfigSourceName() {
        // given – a minimal ConfigSource that returns a known name
        ConfigSource testSource = new ConfigSource() {

            private final Map<String, String> props = new HashMap<>();

            {
                props.put("test.key", "test.value");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }
        };
        Config config = new SmallRyeConfigBuilder().addDefaultSources().addDefaultInterceptors().withSources(testSource).build();
        // when
        // The Config API returns the MicroProfile ConfigValue interface.
        // We only need the getSourceName() method, which is defined there.
        org.eclipse.microprofile.config.ConfigValue configValue = config.getConfigValue("test.key");
        // then
        assertNotNull(configValue, "ConfigValue should be present for the known key");
        assertEquals("TestConfigSource", configValue.getSourceName(), "The source name reported by ConfigValue must match the ConfigSource name");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("basicBehaviourProvider")
    void getSourceName_basicBehaviour(String expected, String description) {
        // given – always set a dummy property name (required by the builder)
        builder.withName("dummy.prop");
        // when – set the source name only if expected is not the sentinel "null"
        if (!"null".equals(expected)) {
            // treat the literal string "null" as “do not set” – the JSON uses it for default cases
            builder.withConfigSourceName(expected);
        }
        ConfigValue configValue = builder.build();
        // then
        if ("null".equals(expected)) {
            assertNull(configValue.getSourceName(), "Expected null source name for case: " + description);
        } else {
            assertEquals(expected, configValue.getSourceName(), "Source name mismatch for case: " + description);
        }
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("edgeCaseProvider")
    void getSourceName_edgeCases(String sourceName, String description) {
        builder.withName("edge.prop").withConfigSourceName(sourceName);
        ConfigValue cv = builder.build();
        assertEquals(sourceName, cv.getSourceName(), "Edge case failed – " + description);
    }

    @Test
    void getSourceName_immutability_originalUnchanged() {
        // original instance without a source name
        ConfigValue original = builder.withName("immutable.prop").build();
        // first mutation – should produce a new instance
        ConfigValue first = original.withConfigSourceName("first");
        assertNull(original.getSourceName(), "Original instance must remain unchanged (null).");
        assertEquals("first", first.getSourceName(), "First mutated instance should reflect the supplied name.");
        // second mutation – again a new instance
        ConfigValue second = first.withConfigSourceName("second");
        assertEquals("first", first.getSourceName(), "First instance must stay unchanged after second mutation.");
        assertEquals("second", second.getSourceName(), "Second mutated instance should reflect the latest name.");
    }

    @Test
    void getSourceName_immutability_referenceEquality() {
        // Use a distinct String object to be able to test reference equality
        String name = new String("refTest");
        ConfigValue cv = builder.withName("ref.prop").withConfigSourceName(name).build();
        assertSame(name, cv.getSourceName(), "The returned string should be the exact same object passed to the builder (no defensive copy).");
    }

    @Test
    void getSourceName_builderIntegration_directBuilder() {
        ConfigValue cv = ConfigValue.builder().withName("builder.prop").withConfigSourceName("builder-source").build();
        assertEquals("builder-source", cv.getSourceName(), "Builder‑supplied source name must be reflected in the built ConfigValue.");
    }

    @Test
    void getSourceName_builderIntegration_noSourceName() {
        ConfigValue cv = ConfigValue.builder().withName("builder.prop").build();
        assertNull(cv.getSourceName(), "When the builder does not set a source name, the resulting ConfigValue should return null.");
    }

    @Test
    void getSourceName_builderIntegration_overrideAfterBuild() {
        ConfigValue base = ConfigValue.builder().withName("override.prop").withConfigSourceName("initial").build();
        ConfigValue overridden = base.withConfigSourceName("override");
        assertEquals("initial", base.getSourceName(), "Base instance must keep its original source name.");
        assertEquals("override", overridden.getSourceName(), "Overridden instance must reflect the new source name.");
    }
}
