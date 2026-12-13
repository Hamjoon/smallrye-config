package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.Config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Arrange – create a mock Config that returns a known set of property names
        Config mockConfig = Mockito.mock(Config.class);
        Set<String> expectedNames = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        Mockito.when(mockConfig.getPropertyNames()).thenReturn(expectedNames);

        // The view under test – empty prefix means we expose all names unchanged
        ConfigValueMapView view = new ConfigValueMapView(mockConfig, "");

        // Act – obtain the key set from the view
        Set<String> actualKeySet = view.keySet();

        // Assert – the key set must contain exactly the names supplied by the Config
        assertEquals("keySet should contain the same elements as Config#getPropertyNames()", expectedNames, actualKeySet);

        // Additionally verify that the returned set is unmodifiable (as required by Map.keySet())
        try {
            actualKeySet.add("delta");
            fail("keySet should be unmodifiable and throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
