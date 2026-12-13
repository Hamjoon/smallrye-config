package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

public class ConfigValueMapStringView_get_5_STest {

    @Test
    public void testGet() {
        // Arrange – create a real backing map and a mock ConfigValue
        ConfigValue expectedValue = org.mockito.Mockito.mock(ConfigValue.class);
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("presentKey", expectedValue);

        // Create the view that delegates to the real map
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // Act & Assert – key that exists
        ConfigValue actual = view.get("presentKey");
        assertThat(actual, sameInstance(expectedValue));

        // Act & Assert – key that does not exist
        assertNull(view.get("absentKey"));

        // Act & Assert – non‑String key (should be treated as absent)
        assertNull(view.get(123));
    }
}
