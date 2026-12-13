package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapStringView#get(Object)}.
 */
public class ConfigValueMapStringView_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange – create a mock delegate map
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = Mockito.mock(Map.class);

        // Define behaviour for two keys: one present, one absent
        Mockito.when(delegate.get("presentKey")).thenReturn("presentValue");
        Mockito.when(delegate.get("absentKey")).thenReturn(null);

        // Create the view under test.
        // The constructor requires a delegate map, a prefix (empty string for no prefix),
        // and an ordinal (0 is fine for tests).
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // Act – retrieve a present key
        ConfigValue presentResult = view.get("presentKey");

        // Assert – the result must be a non‑null ConfigValue with correct name/value
        assertNotNull("ConfigValue for presentKey should not be null", presentResult);
        assertThat(presentResult.getName(), is("presentKey"));
        assertThat(presentResult.getValue(), is("presentValue"));

        // Act – retrieve an absent key
        ConfigValue absentResult = view.get("absentKey");

        // Assert – the result must be null when the delegate returns null
        assertNull("ConfigValue for absentKey should be null", absentResult);
    }
}
