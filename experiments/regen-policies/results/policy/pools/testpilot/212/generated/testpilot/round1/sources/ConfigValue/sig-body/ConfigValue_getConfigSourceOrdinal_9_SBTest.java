package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_SBTest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Arrange: create a ConfigValue with a known source ordinal
        int expectedOrdinal = 250;
        ConfigValue configValue = new ConfigValueImpl(
                "example.property",          // name
                "exampleValue",              // value
                "exampleSource",             // source name
                expectedOrdinal              // source ordinal
        );

        // Act: retrieve the ordinal from the ConfigValue
        int actualOrdinal = configValue.getConfigSourceOrdinal();

        // Assert: the returned ordinal matches the one supplied at construction
        assertEquals("Config source ordinal should be the value provided at construction",
                expectedOrdinal, actualOrdinal);
    }
}
