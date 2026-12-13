package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapStringView_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Case 1: delegate reports empty -> view should be empty
        @SuppressWarnings("unchecked")
        Map<String, String> emptyDelegate = Mockito.mock(Map.class);
        Mockito.when(emptyDelegate.isEmpty()).thenReturn(true);
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyDelegate, "empty", 0);
        assertTrue("View should be empty when delegate is empty", emptyView.isEmpty());

        // Case 2: delegate reports not empty -> view should not be empty
        @SuppressWarnings("unchecked")
        Map<String, String> nonEmptyDelegate = Mockito.mock(Map.class);
        Mockito.when(nonEmptyDelegate.isEmpty()).thenReturn(false);
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyDelegate, "nonEmpty", 0);
        assertFalse("View should not be empty when delegate is not empty", nonEmptyView.isEmpty());
    }
}
