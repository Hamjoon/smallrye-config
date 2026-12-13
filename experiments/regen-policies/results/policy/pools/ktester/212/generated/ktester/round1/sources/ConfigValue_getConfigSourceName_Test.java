package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourceName_Test {

    @Test
    void getConfigSourceName_returnsConfiguredName() {
        // GIVEN a ConfigValue built with a specific config source name
        final String expectedSourceName = "MyConfigSource";
        final ConfigValue configValue = ConfigValue.builder().withConfigSourceName(expectedSourceName).build();
        // WHEN the getter is invoked
        final String actualSourceName = configValue.getConfigSourceName();
        // THEN the returned value matches the one supplied to the builder
        assertEquals(expectedSourceName, actualSourceName, "ConfigValue#getConfigSourceName() should return the name set via the builder");
    }

    @Test
    void getConfigSourceName_returnsNullWhenNotSet() {
        // GIVEN a ConfigValue built without specifying a config source name
        final ConfigValue configValue = ConfigValue.builder().withName(// other fields are irrelevant for this test
        "some.prop").build();
        // WHEN the getter is invoked
        final String actualSourceName = configValue.getConfigSourceName();
        // THEN the method returns null (the default value for the field)
        assertNull(actualSourceName, "ConfigValue#getConfigSourceName() should return null when the source name was not provided");
    }

    @Test
    void getConfigSourceName_isImmutableAfterBuild() {
        // GIVEN a ConfigValue with an initial source name
        final ConfigValue original = ConfigValue.builder().withConfigSourceName("OriginalSource").build();
        // WHEN we clone the instance and change the source name on the clone
        final ConfigValue modified = ((ConfigValue) original).from().withConfigSourceName("ModifiedSource").build();
        // THEN the original instance remains unchanged
        assertEquals("OriginalSource", original.getConfigSourceName(), "Original ConfigValue should retain its original config source name");
        // AND the cloned instance reflects the new name
        assertEquals("ModifiedSource", modified.getConfigSourceName(), "Cloned ConfigValue should reflect the updated config source name");
    }

    /**
     * Parameterized test covering the two non‑null scenarios described in the
     * JSON test cases:
     * <ul>
     *   <li>When a concrete config source name (e.g. {@code "application.properties"}) is supplied.</li>
     *   <li>When an empty string is supplied.</li>
     * </ul>
     * The expectation is that {@link ConfigValue#getConfigSourceName()} returns
     * exactly the value that was set via the builder – no trimming, defaulting,
     * or transformation should happen.
     */
    @ParameterizedTest(name = "getConfigSourceName returns \"{0}\" when set")
    @ValueSource(strings = { "application.properties", "" })
    void getConfigSourceName_returnsProvidedValue(String sourceName) {
        // GIVEN a ConfigValue built with the supplied config source name
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName(sourceName).build();
        // WHEN the getter is invoked
        String actual = configValue.getConfigSourceName();
        // THEN the returned value matches the input exactly
        assertEquals(sourceName, actual, "ConfigValue#getConfigSourceName() should return the exact string supplied to the builder");
    }
}