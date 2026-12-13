package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_get_Test {

    private static final String CONFIG_SOURCE_NAME = "test";

    private static final int CONFIG_SOURCE_ORDINAL = 1;

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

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
}
