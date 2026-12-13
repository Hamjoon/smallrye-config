package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

public class ConfigValueMapStringView_get_5_SBUTest {

    @Test
    public void testGet() {
        // Prepare a delegate map with a known entry
        Map<String, String> delegate = new HashMap<>();
        delegate.put("my.key", "myValue");

        // Mock a ConfigSource that will be used to build ConfigValue objects
        ConfigSource source = org.mockito.Mockito.mock(ConfigSource.class);
        org.mockito.Mockito.when(source.getName()).thenReturn("test-source");
        org.mockito.Mockito.when(source.getOrdinal()).thenReturn(123);

        // Create the view under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, source);

        // 1. Existing key – should return a non‑null ConfigValue with correct data
        ConfigValue cv = view.get("my.key");
        assertNotNull("ConfigValue should not be null for an existing key", cv);
        assertThat(cv.getName(), is("my.key"));
        assertThat(cv.getValue(), is("myValue"));
        assertThat(cv.getSourceName(), is("test-source"));
        assertThat(cv.getSourceOrdinal(), is(123));

        // 2. Missing key – should return null
        assertNull("ConfigValue should be null for a missing key", view.get("unknown.key"));
    }
}
