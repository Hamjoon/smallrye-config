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
class ConfigValue_getConfigSourceName_Test {

    /**
     * Supplies a stream of arguments for {@link #getConfigSourceName_variousValidValues}.
     * Each argument consists of a human‑readable description and the expected string.
     */
    private static Stream<Arguments> configSourceNameProvider() {
        return Stream.of(Arguments.of("Empty string", ""), Arguments.of("Long non‑trivial name", "very-long-config-source-name-1234567890-abcdefghijklmnopqrstuvwxyz"), Arguments.of("Whitespace only", "   "), Arguments.of("Special punctuation characters", "!@#$%^&*()_+-=[]{}|;':\",./<>?"), Arguments.of("Unicode characters (Chinese + emoji)", "配置源-🔧"), Arguments.of("Percent sign at start (treated as normal string)", "%profileSource"));
    }

    /**
     * Verifies that the value supplied via the builder is returned unchanged by
     * {@link ConfigValue#getConfigSourceName()}.
     */
    @Test
    void getConfigSourceName_returnsValueProvidedByBuilder() {
        final String expectedSourceName = "MyConfigSource";
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(expectedSourceName).build();
        assertEquals(expectedSourceName, configValue.getConfigSourceName(), "The config source name returned by getConfigSourceName() should match the value set in the builder");
    }

    /**
     * When no config source name is supplied, the accessor should return {@code null}.
     * This reflects the default state of a freshly built {@link ConfigValue}.
     */
    @Test
    void getConfigSourceName_returnsNullWhenNotSet() {
        ConfigValue configValue = ConfigValue.builder().build();
        assertNull(configValue.getConfigSourceName(), "If the config source name is not set, getConfigSourceName() should return null");
    }

    /**
     * The {@code withConfigSourceName} method must produce a new {@link ConfigValue}
     * instance that carries the supplied name while leaving the original instance unchanged.
     */
    @Test
    void withConfigSourceName_createsNewInstanceWithProvidedName() {
        final String originalName = "OriginalSource";
        final String newName = "NewSource";
        ConfigValue original = ConfigValue.builder().withConfigSourceName(originalName).build();
        ConfigValue mutated = original.withConfigSourceName(newName);
        // Original must stay unchanged
        assertEquals(originalName, original.getConfigSourceName(), "The original ConfigValue should retain its original config source name");
        // Mutated instance must reflect the new name
        assertEquals(newName, mutated.getConfigSourceName(), "The mutated ConfigValue should contain the new config source name");
    }

    /**
     * {@link ConfigValue#getSourceName()} is defined in the {@code org.eclipse.microprofile.config.ConfigValue}
     * interface and is implemented by delegating to {@code getConfigSourceName()}.
     * This test ensures the delegation works as expected.
     */
    @Test
    void getSourceName_delegatesToGetConfigSourceName() {
        final String sourceName = "DelegatedSource";
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(sourceName).build();
        // getSourceName() is defined in the interface and simply forwards to getConfigSourceName()
        assertEquals(sourceName, configValue.getSourceName(), "getSourceName() should delegate to getConfigSourceName() and return the same value");
    }

    /**
     * Parameterised test covering a wide range of valid config source name values,
     * including empty strings, long strings, whitespace, special characters,
     * Unicode characters and a leading percent sign.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("configSourceNameProvider")
    void getConfigSourceName_variousValidValues(String description, String expected) {
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(expected).build();
        assertEquals(expected, configValue.getConfigSourceName(), () -> "Failed for case: " + description);
    }

    /**
     * When {@code withConfigSourceName(null)} is invoked the accessor must return {@code null}.
     */
    @Test
    void getConfigSourceName_returnsNullWhenExplicitlySetToNull() {
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(null).build();
        assertNull(configValue.getConfigSourceName(), "Explicitly setting config source name to null should result in getConfigSourceName() returning null");
    }

    /**
     * Verify that mutating other properties does not affect the stored config source name.
     */
    @Test
    void getConfigSourceName_unchangedByOtherMutations() {
        final String initialName = "initialName";
        ConfigValue base = ConfigValue.builder().withConfigSourceName(initialName).build();
        ConfigValue mutated = base.withValue("someValue").withProfile("dev").withLineNumber(42);
        assertEquals(initialName, mutated.getConfigSourceName(), "Changing other attributes must not alter the config source name");
    }

    /**
     * Overwrite behaviour: each call to {@code withConfigSourceName} returns a new instance.
     * The final instance should expose the last supplied name.
     */
    @Test
    void getConfigSourceName_overwriteBehavior() {
        ConfigValue first = ConfigValue.builder().withConfigSourceName("firstName").build();
        ConfigValue second = first.withConfigSourceName("secondName");
        assertEquals("secondName", second.getConfigSourceName(), "The last withConfigSourceName call should determine the value returned");
    }

    /**
     * Builder integration test – ensures that using the builder to set the source name works.
     */
    @Test
    void getConfigSourceName_builderIntegration() {
        final String expected = "builderSource";
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(expected).build();
        assertEquals(expected, configValue.getConfigSourceName(), "Builder should correctly propagate the config source name to the built instance");
    }
}