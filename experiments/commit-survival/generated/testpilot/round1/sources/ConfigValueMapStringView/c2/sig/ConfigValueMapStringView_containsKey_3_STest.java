package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsKey(Object)}.
 */
public class ConfigValueMapStringView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Mock the underlying map that the view delegates to.
        @SuppressWarnings("unchecked")
        Map<String, Object> underlying = (Map<String, Object>) Mockito.mock(Map.class);

        // Define behaviour for two keys.
        Mockito.when(underlying.containsKey("present")).thenReturn(true);
        Mockito.when(underlying.containsKey("absent")).thenReturn(false);

        // Create the view – the constructor of ConfigValueMapStringView accepts the underlying map.
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying);

        // Positive case – key is present.
        assertTrue("containsKey should return true for a key that the underlying map reports as present",
                view.containsKey("present"));

        // Negative case – key is absent.
        assertFalse("containsKey should return false for a key that the underlying map reports as absent",
                view.containsKey("absent"));

        // Non‑String key – the implementation should safely return false rather than throwing.
        assertFalse("containsKey should return false for a key of an unexpected type",
                view.containsKey(123));
    }
}
