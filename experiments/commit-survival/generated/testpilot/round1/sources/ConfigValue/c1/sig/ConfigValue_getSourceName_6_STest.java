package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a ConfigValue with a known source name
        ConfigValue configValue = new ConfigValue("my.prop", "myValue", "mySource", 100);

        // Act: retrieve the source name
        String sourceName = configValue.getSourceName();

        // Assert: the source name matches the one supplied at construction
        assertEquals("mySource", sourceName);
    }
}
