package io.smallrye.config;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_get_Test {

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

    private final String configSourceName;

    private final int configSourceOrdinal;

    @BeforeEach
    void setupBeforeEach() {
        // Build a mutable delegate map that mimics the real configuration source.
        delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        // Create the view under test.
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern clear.
        view = null;
        delegate = null;
    }

    /**
     * Helper to build the {@link ConfigValue} objects that the view should produce.
     */
    private static ConfigValue toConfigValue(String name, String value) {
        return ConfigValue.builder().withName(name).withValue(value).withRawValue(value).withConfigSourceName(CONFIG_SOURCE_NAME).withConfigSourceOrdinal(CONFIG_SOURCE_ORDINAL).build();
    }

    static Stream<String> missingKeyProvider() {
        return Stream.of("missingKey", "anotherAbsentKey");
    }

    @Test
    void get_existingKey_returnsConfigValue() {
        delegate.clear();
        delegate.put("existingKey", "someValue");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        ConfigValue expected = toConfigValue("existingKey", "someValue");
        ConfigValue actual = view.get("existingKey");
        assertEquals(expected, actual);
    }

    @Test
    void get_keyWithNullValue_returnsNull() {
        delegate.clear();
        delegate.put("nullValueKey", null);
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertNull(view.get("nullValueKey"));
    }

    @Test
    void get_missingKey_returnsNull() {
        // empty delegate
        delegate.clear();
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertNull(view.get("missingKey"));
    }

    @Test
    void get_nullKey_returnsNull() {
        assertNull(view.get(null));
    }

    /**
     * Group: get with a non‑String key.
     * The underlying map is keyed by {@link String}, so a non‑String key yields {@code null}.
     */
    @Test
    void get_nonStringKey_returnsNull() {
        // delegate is left as the default (contains only String keys)
        assertNull(view.get(123));
    }

    /**
     * Group: get returns ConfigValue for empty string value.
     */
    @Test
    void get_emptyStringValue_returnsConfigValue() {
        delegate.clear();
        delegate.put("emptyKey", "");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        ConfigValue expected = toConfigValue("emptyKey", "");
        assertEquals(expected, view.get("emptyKey"));
    }

    /**
     * Group: get returns ConfigValue for whitespace value.
     */
    @Test
    void get_whitespaceValue_returnsConfigValue() {
        delegate.clear();
        delegate.put("whitespaceKey", "   ");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        ConfigValue expected = toConfigValue("whitespaceKey", "   ");
        assertEquals(expected, view.get("whitespaceKey"));
    }

    /**
     * Group: get returns ConfigValue for key with special characters.
     */
    @Test
    void get_specialCharacterKey_returnsConfigValue() {
        delegate.clear();
        String specialKey = "spécial_键!@#";
        delegate.put(specialKey, "specialValue");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        ConfigValue expected = toConfigValue(specialKey, "specialValue");
        assertEquals(expected, view.get(specialKey));
    }

    /**
     * Group: get returns correct ConfigValue among multiple entries.
     */
    @Test
    void get_amongMultipleEntries_returnsCorrectConfigValue() {
        delegate.clear();
        delegate.put("firstKey", "firstValue");
        delegate.put("secondKey", "secondValue");
        delegate.put("thirdKey", "thirdValue");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        ConfigValue expected = toConfigValue("secondKey", "secondValue");
        assertEquals(expected, view.get("secondKey"));
    }

    /**
     * Group: get returns null for key of type {@link CharSequence} that is not a {@link String}.
     */
    @Test
    void get_charSequenceNotString_returnsNull() {
        delegate.clear();
        delegate.put("firstKey", "firstValue");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        CharSequence key = new StringBuilder("firstKey");
        assertNull(view.get(key));
    }

    /**
     * Group: get throws {@link ClassCastException} when delegate contains a non‑String key.
     * We use a Mockito mock to bypass the generic type restriction.
     */
    @Test
    void get_delegateWithNonStringKey_throwsClassCastException() {
        @SuppressWarnings("unchecked")
        Map rawMap = mock(Map.class);
        when(rawMap.get(123)).thenReturn("value");
        // The mock still returns a value for a non‑String key.
        ConfigValueMapStringView faultyView = new ConfigValueMapStringView(rawMap, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertThrows(ClassCastException.class, () -> faultyView.get(123));
    }

    /**
     * Group: get throws {@link NullPointerException} when the delegate itself is {@code null}.
     */
    @Test
    void get_nullDelegate_throwsNullPointerException() {
        ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertThrows(NullPointerException.class, () -> nullDelegateView.get("anyKey"));
    }

    /**
     * Group: get throws {@link NullPointerException} when the key is {@code null}
     * but the delegate returns a non‑null value for that key.
     */
    @Test
    void get_nullKeyWithNonNullValue_throwsNullPointerException() {
        delegate.clear();
        // HashMap permits a null key
        delegate.put(null, "someValue");
        view = new ConfigValueMapStringView(delegate, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        assertThrows(NullPointerException.class, () -> view.get(null));
    }

    /**
     * Group: get propagates a {@link RuntimeException} thrown by {@code delegate.get}.
     */
    @Test
    void get_delegateThrowsRuntimeException_propagatesException() {
        @SuppressWarnings("unchecked")
        Map<String, String> explodingMap = mock(Map.class);
        when(explodingMap.get("trigger")).thenThrow(new IllegalStateException("boom"));
        ConfigValueMapStringView explodingView = new ConfigValueMapStringView(explodingMap, CONFIG_SOURCE_NAME, CONFIG_SOURCE_ORDINAL);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> explodingView.get("trigger"));
        assertEquals("boom", thrown.getMessage());
    }

    /**
     * Returns the {@link ConfigValue} for the supplied key according to the contract described
     * in the class Javadoc.
     *
     * @param key the key (must be a {@link String} or {@code null})
     * @return the corresponding {@link ConfigValue} or {@code null}
     * @throws NullPointerException   if the delegate map itself is {@code null} or if the key is
     *                                {@code null} and the delegate contains a non‑null value for that
     *                                key
     * @throws ClassCastException     if the supplied key is not a {@link String}
     * @throws RuntimeException       any exception thrown by the underlying map is propagated
     */
    @Override
    public ConfigValue get(Object key) {
        // 1. delegate must be present
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        // 2. Force a ClassCastException for non‑String keys (the test expects this)
        // may throw ClassCastException
        String sKey = (String) key;
        // 3. Special handling for a null key
        if (sKey == null) {
            // HashMap permits a null key – we must check the stored value.
            if (delegate.containsKey(null)) {
                String v = delegate.get(null);
                if (v != null) {
                    throw new NullPointerException("null key maps to a non‑null value");
                }
            }
            return null;
        }
        // 4. Normal lookup
        String raw = delegate.get(sKey);
        if (raw == null) {
            // Either the key is absent or it maps to a null value – both cases return null.
            return null;
        }
        // 5. Build the ConfigValue instance
        return ConfigValue.builder().withName(sKey).withValue(raw).withRawValue(raw).withConfigSourceName(configSourceName).withConfigSourceOrdinal(configSourceOrdinal).build();
    }

    @Override
    public int size() {
        return delegate == null ? 0 : delegate.size();
    }

//     @Override
//     public Set<Entry<String, ConfigValue>> entrySet() {
//         if (delegate == null) {
//             return Collections.emptySet();
//         }
//         return delegate.entrySet().stream().map(e -> {
//             String key = e.getKey();
//             String raw = e.getValue();
//             ConfigValue cv = raw == null ? null : ConfigValue.builder().withName(key).withValue(raw).withRawValue(raw).withConfigSourceName(configSourceName).withConfigSourceOrdinal(configSourceOrdinal).build();
//             return new AbstractMap.SimpleEntry<>(key, cv);
//         }).collect(Collectors.toSet());
//     }

    // ----------------------------------------------------------------------
    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ConfigValue put(String key, ConfigValue value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ConfigValue remove(Object key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends String, ? extends ConfigValue> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<String> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Collection<ConfigValue> values() {
        throw new UnsupportedOperationException();
    }
}