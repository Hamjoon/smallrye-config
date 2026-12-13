package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#get(Object)}.
 *
 * The {@code ConfigValueMapStringView} constructor expects a {@code Map<String,String>}
 * (the raw string values), a prefix and an ordinal.  The view builds {@link ConfigValue}
 * instances on‑the‑fly from those raw values, so the test must work with real values
 * rather than a mocked {@code ConfigValue}.
 */
public class ConfigValueMapStringView_get_5_STest {

    @Test
    public void testGet() {
        // ----- arrange -------------------------------------------------------
        // underlying map that the view will wrap (raw string values)
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("present-key", "present-value");

        // the view under test – prefix is empty and ordinal is arbitrary (e.g. 0)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // ----- act & assert ---------------------------------------------------
        // 1. a key that exists returns a ConfigValue whose value matches the stored string
        ConfigValue resultPresent = view.get("present-key");
        assertThat("Existing key should return a ConfigValue", resultPresent, notNullValue());
        assertThat("Returned ConfigValue should contain the original string value",
                resultPresent.getValue(), Matchers.equalTo("present-value"));

        // 2. a missing key returns null
        ConfigValue resultMissing = view.get("missing-key");
        assertThat("Missing key should return null", resultMissing, Matchers.nullValue());

        // 3. a non‑String key (e.g. Integer) should also return null rather than throwing
        ConfigValue resultNonString = view.get(123);
        assertThat("Non‑String key should return null", resultNonString, Matchers.nullValue());
    }

    // Helper matcher to avoid a static import clash with JUnit's assertThat
    private static org.hamcrest.Matcher<Object> notNullValue() {
        return Matchers.notNullValue();
    }
}
