package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapView_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Mock a delegate that reports being empty
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> emptyDelegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        Mockito.when(emptyDelegate.isEmpty()).thenReturn(true);
        ConfigValueMapView emptyView = new ConfigValueMapView(emptyDelegate);
        assertTrue("View should be empty when delegate is empty", emptyView.isEmpty());

        // Mock a delegate that reports being non‑empty
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> nonEmptyDelegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        Mockito.when(nonEmptyDelegate.isEmpty()).thenReturn(false);
        ConfigValueMapView nonEmptyView = new ConfigValueMapView(nonEmptyDelegate);
        assertFalse("View should not be empty when delegate is not empty", nonEmptyView.isEmpty());
    }
}
