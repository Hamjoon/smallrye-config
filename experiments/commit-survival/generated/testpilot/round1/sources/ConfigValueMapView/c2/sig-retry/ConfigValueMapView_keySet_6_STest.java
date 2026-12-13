package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Arrange – mock a Config that reports two property names
        Config mockConfig = Mockito.mock(Config.class);
        Set<String> propertyNames = new HashSet<>(Arrays.asList("alpha", "beta"));
        Mockito.when(mockConfig.getPropertyNames()).thenReturn(propertyNames);

        // Provide dummy ConfigValue objects for the two keys
        ConfigValue alphaValue = Mockito.mock(ConfigValue.class);
        ConfigValue betaValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfig.getConfigValue("alpha")).thenReturn(alphaValue);
        Mockito.when(mockConfig.getConfigValue("beta")).thenReturn(betaValue);

        // Act – create the view and obtain its key set
        ConfigValueMapView view = new ConfigValueMapView(mockConfig);
        Set<String> keys = view.keySet();

        // Assert – the key set contains exactly the expected keys
        assertThat(keys, Matchers.containsInAnyOrder("alpha", "beta"));
        assertEquals(2, keys.size());

        // The returned set should reflect the underlying Config's property names,
        // therefore modifications to the original set should not affect the view.
        propertyNames.add("gamma");
        assertFalse(keys.contains("gamma"));
    }
}
