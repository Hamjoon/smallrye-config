package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapView_size_1_SBTest {

    @Test
    public void testSize() {
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockDelegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        Mockito.when(mockDelegate.size()).thenReturn(5);

        ConfigValueMapView view = new ConfigValueMapView(mockDelegate);

        assertEquals(5, view.size());
        Mockito.verify(mockDelegate).size();
    }
}
