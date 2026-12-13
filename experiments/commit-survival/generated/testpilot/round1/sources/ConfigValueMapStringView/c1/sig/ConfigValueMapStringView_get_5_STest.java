package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ConfigValueMapStringView_get_5_STest {

    @Test
    public void testGet() {
        // Arrange – create a mock backing map and a mock ConfigValue
        ConfigValueMap backingMap = Mockito.mock(ConfigValueMap.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        // Define behaviour of the mock map
        when(backingMap.get("presentKey")).thenReturn(expectedValue);
        // For any other key (including non‑String) return null
        when(backingMap.get(any())).thenReturn(null);
        // Ensure the specific stub for "presentKey" is used
        when(backingMap.get(eq("presentKey"))).thenReturn(expectedValue);

        // Create the view that delegates to the mock map
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // Act & Assert – key that exists
        ConfigValue actual = view.get("presentKey");
        assertThat(actual, Matchers.sameInstance(expectedValue));
        // Verify delegation
        verify(backingMap, times(1)).get("presentKey");

        // Act & Assert – key that does not exist
        assertNull(view.get("absentKey"));
        verify(backingMap, times(1)).get("absentKey");

        // Act & Assert – non‑String key (should be treated as absent)
        assertNull(view.get(123));
        verify(backingMap, times(1)).get(123);
    }
}
