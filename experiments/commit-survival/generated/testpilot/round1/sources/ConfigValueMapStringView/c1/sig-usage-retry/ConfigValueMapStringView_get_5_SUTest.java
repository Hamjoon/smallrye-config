package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.Config;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.CoreMatchers.sameInstance;

public class ConfigValueMapStringView_get_5_SUTest {

    @Test
    public void testGet() {
        // ------------------------------------------------------------
        // Arrange – mock the Config and a few ConfigValue instances
        // ------------------------------------------------------------
        Config mockConfig = Mockito.mock(Config.class);
        ConfigValue valueForStringKey = Mockito.mock(ConfigValue.class);
        ConfigValue valueForIntKey = Mockito.mock(ConfigValue.class);

        // Stubbing: known keys return a ConfigValue, unknown returns null
        Mockito.when(mockConfig.getConfigValue("my.key")).thenReturn(valueForStringKey);
        Mockito.when(mockConfig.getConfigValue("123")).thenReturn(valueForIntKey);
        Mockito.when(mockConfig.getConfigValue("missing")).thenReturn(null);

        // Create the view under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(mockConfig);

        // ------------------------------------------------------------
        // Act & Assert – existing String key
        // ------------------------------------------------------------
        ConfigValue resultStringKey = view.get("my.key");
        assertThat("Existing String key should return the stubbed ConfigValue",
                resultStringKey, sameInstance(valueForStringKey));

        // ------------------------------------------------------------
        // Act & Assert – non‑String key (Integer) – should be converted via toString()
        // ------------------------------------------------------------
        ConfigValue resultIntKey = view.get(123);
        assertThat("Non‑String key should be converted to String via toString()",
                resultIntKey, sameInstance(valueForIntKey));

        // ------------------------------------------------------------
        // Act & Assert – missing key returns null
        // ------------------------------------------------------------
        ConfigValue resultMissing = view.get("missing");
        assertNull("Missing key must return null", resultMissing);

        // ------------------------------------------------------------
        // Act & Assert – null key returns null without delegating to Config
        // ------------------------------------------------------------
        ConfigValue resultNull = view.get(null);
        assertNull("Null key must return null", resultNull);
        // Verify that Config#getConfigValue was never called with a null argument
        Mockito.verify(mockConfig, Mockito.never()).getConfigValue(Mockito.isNull());
    }
}
