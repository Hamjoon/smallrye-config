package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapStringView#isEmpty()}.
 */
public class ConfigValueMapStringView_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // ----- case 1: underlying value is an empty string -----
        ConfigValue emptyConfigValue = Mockito.mock(ConfigValue.class);
        Mockito.when(emptyConfigValue.getValue()).thenReturn("");
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyConfigValue);
        assertTrue("isEmpty() should return true for an empty string value", emptyView.isEmpty());

        // ----- case 2: underlying value is a non‑empty string -----
        ConfigValue nonEmptyConfigValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nonEmptyConfigValue.getValue()).thenReturn("some value");
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyConfigValue);
        assertFalse("isEmpty() should return false for a non‑empty string value", nonEmptyView.isEmpty());
    }
}
