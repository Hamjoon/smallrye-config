package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_STest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("oldValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withExpression(false)
                .withSecret(false)
                .build();

        // Change the value using withValue
        String newValue = "newValue";
        ConfigValue updated = original.withValue(newValue);

        // The returned instance must be a different object
        assertNotSame("withValue should return a new ConfigValue instance", original, updated);

        // The value must be the one supplied to withValue
        assertEquals("The value should be replaced by the new one", newValue, updated.getValue());

        // All other properties must stay unchanged
        assertEquals("Name must stay the same", original.getName(), updated.getName());
        assertEquals("Source name must stay the same", original.getSourceName(), updated.getSourceName());
        assertEquals("Source ordinal must stay the same", original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals("Expression flag must stay the same", original.isExpression(), updated.isExpression());
        assertEquals("Secret flag must stay the same", original.isSecret(), updated.isSecret());

        // Original instance must retain its original value
        assertEquals("Original ConfigValue must keep its original value", "oldValue", original.getValue());
    }
}
