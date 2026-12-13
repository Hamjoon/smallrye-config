package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#get(Object)}.
 */
public class ConfigValueMapStringView_get_5_STest {

    @Test
    public void testGet() {
        // ----- arrange -------------------------------------------------------
        // a mock ConfigValue that will be stored in the underlying map
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);

        // underlying map that the view will wrap
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("present-key", mockValue);

        // the view under test – it simply delegates to the backing map
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // ----- act & assert ---------------------------------------------------
        // 1. a key that exists returns the associated ConfigValue
        ConfigValue resultPresent = view.get("present-key");
        assertThat("Existing key should return the stored ConfigValue", resultPresent, Matchers.sameInstance(mockValue));

        // 2. a missing key returns null
        ConfigValue resultMissing = view.get("missing-key");
        assertThat("Missing key should return null", resultMissing, Matchers.nullValue());

        // 3. a non‑String key (e.g. Integer) should also return null rather than throwing
        ConfigValue resultNonString = view.get(123);
        assertThat("Non‑String key should return null", resultNonString, Matchers.nullValue());
    }
}
