package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValueMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapStringView#isEmpty()}.
 */
public class ConfigValueMapStringView_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // ----- empty case ----------------------------------------------------
        ConfigValueMap emptyDelegate = Mockito.mock(ConfigValueMap.class);
        Mockito.when(emptyDelegate.isEmpty()).thenReturn(true);
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyDelegate);
        assertTrue("View should report empty when delegate is empty", emptyView.isEmpty());

        // ----- non‑empty case ------------------------------------------------
        ConfigValueMap nonEmptyDelegate = Mockito.mock(ConfigValueMap.class);
        Mockito.when(nonEmptyDelegate.isEmpty()).thenReturn(false);
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyDelegate);
        assertFalse("View should report non‑empty when delegate is non‑empty", nonEmptyView.isEmpty());
    }
}
