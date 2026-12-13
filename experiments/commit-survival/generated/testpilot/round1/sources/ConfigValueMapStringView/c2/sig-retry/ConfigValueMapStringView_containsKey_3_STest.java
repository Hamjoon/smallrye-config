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
        Map<String, String> underlying = (Map<String, String>) Mockito.mock(Map.class);

        // Define behaviour for two keys.
        Mockito.when(underlying.containsKey("present")).thenReturn(true);
        Mockito.when(underlying.containsKey("absent")).thenReturn(false);

        // The constructor of ConfigValueMapStringView expects:
        //   1) the underlying map,
        //   2) a prefix (empty string means no prefix),
        //   3) an ordinal (0 is a safe default).
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying, "", 0);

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
