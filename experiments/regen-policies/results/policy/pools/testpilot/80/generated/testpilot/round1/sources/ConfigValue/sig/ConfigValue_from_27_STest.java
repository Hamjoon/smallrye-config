package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_from_27_STest {

    @Test
    public void testFrom() {
        // Build an original ConfigValue with a set of known properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // Obtain a builder pre‑populated from the original instance
        ConfigValueBuilder builder = original.from();

        // Verify that the builder initially contains the same data as the original
        ConfigValue copyBeforeChange = builder.build();
        assertEquals("Name should be copied", original.getName(), copyBeforeChange.getName());
        assertEquals("Value should be copied", original.getValue(), copyBeforeChange.getValue());
        assertEquals("Config source name should be copied",
                original.getConfigSourceName(), copyBeforeChange.getConfigSourceName());
        assertEquals("Config source ordinal should be copied",
                original.getConfigSourceOrdinal(), copyBeforeChange.getConfigSourceOrdinal());

        // Modify a property via the builder and build a new ConfigValue
        builder.withValue("456");
        ConfigValue modified = builder.build();

        // The modified ConfigValue must reflect the change
        assertEquals("Modified value should be reflected", "456", modified.getValue());

        // All other properties must remain identical to the original
        assertEquals("Name must stay the same", original.getName(), modified.getName());
        assertEquals("Config source name must stay the same",
                original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals("Config source ordinal must stay the same",
                original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());

        // The original ConfigValue must stay unchanged
        assertEquals("Original value must remain unchanged", "123", original.getValue());
    }
}
