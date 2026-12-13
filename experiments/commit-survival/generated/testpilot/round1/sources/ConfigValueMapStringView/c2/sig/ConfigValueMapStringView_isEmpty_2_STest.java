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
    public void testIsEmpty() throws Exception {
        // ----- scenario 1: underlying map reports empty -----
        ConfigValueMap emptyDelegate = Mockito.mock(ConfigValueMap.class);
        Mockito.when(emptyDelegate.isEmpty()).thenReturn(true);

        ConfigValueMapStringView emptyView = (ConfigValueMapStringView)
                ConfigValueMapStringView.class
                        .getDeclaredConstructor(ConfigValueMap.class)
                        .newInstance(emptyDelegate);

        assertTrue("View should be empty when delegate is empty", emptyView.isEmpty());

        // ----- scenario 2: underlying map reports not empty -----
        ConfigValueMap nonEmptyDelegate = Mockito.mock(ConfigValueMap.class);
        Mockito.when(nonEmptyDelegate.isEmpty()).thenReturn(false);

        ConfigValueMapStringView nonEmptyView = (ConfigValueMapStringView)
                ConfigValueMapStringView.class
                        .getDeclaredConstructor(ConfigValueMap.class)
                        .newInstance(nonEmptyDelegate);

        assertFalse("View should not be empty when delegate is not empty", nonEmptyView.isEmpty());
    }
}
