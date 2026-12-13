package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapStringView;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_get_5_SBTest {

    @Test
    public void testGet() {
        // ----- arrange -------------------------------------------------------
        // a simple delegate map containing one entry
        Map<String, String> delegate = new HashMap<>();
        delegate.put("existingKey", "existingValue");

        // a mock ConfigSource that supplies name and ordinal for the ConfigValue
        ConfigSource source = Mockito.mock(ConfigSource.class);
        Mockito.when(source.getName()).thenReturn("testSource");
        Mockito.when(source.getOrdinal()).thenReturn(123);

        // the view under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, source);

        // ----- act & assert ---------------------------------------------------
        // 1. key present in the delegate → a non‑null ConfigValue is returned
        ConfigValue cv = view.get("existingKey");
        assertNotNull("ConfigValue should not be null for an existing key", cv);
        assertEquals("Key name must match the requested key", "existingKey", cv.getName());
        assertEquals("Value must be the one stored in the delegate", "existingValue", cv.getValue());
        assertEquals("Source name must be propagated from the ConfigSource", "testSource", cv.getSourceName());
        assertEquals("Source ordinal must be propagated from the ConfigSource", 123, cv.getSourceOrdinal());

        // 2. key absent from the delegate → null is returned
        assertNull("ConfigValue should be null for a missing key", view.get("missingKey"));
    }
}
