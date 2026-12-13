package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_containsKey_Test {

    private Map<String, ConfigValue> delegate;

    private ConfigValueMapView view;

    @BeforeEach
    void setupBeforeEach() {
        // The default delegate used by the three simple tests at the bottom of the file.
        delegate = new HashMap<>();
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        delegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").// value is null
        build());
        // explicit null entry (key is non‑null)
        delegate.put("my.null", null);
        view = new ConfigValueMapView(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        delegate = null;
        view = null;
    }

    /**
     * Provides a stream of arguments: key to query, expected boolean result,
     * and a short description (used only for readability in the test method).
     */
    private static Stream<Arguments> provideContainsKeyScenarios() {
        // Prepare a delegate map that contains all keys required for the positive cases.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("existingKey", ConfigValue.builder().withName("existingKey").withValue("v").build());
        map.put("", ConfigValue.builder().withName("").withValue("empty").build());
        map.put("CaseSensitive", ConfigValue.builder().withName("CaseSensitive").withValue("c").build());
        map.put("special!@#", ConfigValue.builder().withName("special!@#").withValue("s").build());
        map.put("keyWithSpaces", ConfigValue.builder().withName("keyWithSpaces").withValue("w").build());
        // null key entry
        map.put(null, ConfigValue.builder().withName(null).withValue(null).build());
        // Very long key (over 1000 characters)
        String longKey = "veryLongKey_" + "x".repeat(1000);
        map.put(longKey, ConfigValue.builder().withName(longKey).withValue("long").build());
        // The view created from the above map will be used for all non‑exceptional cases.
        ConfigValueMapView view = new ConfigValueMapView(map);
        return Stream.of(// existing key (String)
        Arguments.of(view, "existingKey", true, "The delegate map contains the given String key; should return true."), // missing key
        Arguments.of(view, "missingKey", false, "The delegate map does not contain the given String key; should return false."), // null key present in delegate
        Arguments.of(view, null, true, "The delegate map contains a null key; should return true."), // null key absent – we will use a view without a null entry later (see separate test)
        // non‑String key (Integer)
        Arguments.of(view, 12345, false, "Non‑String key (Integer) should not match any entry; should return false."), // empty string key present
        Arguments.of(view, "", true, "Empty String key exists; should return true."), // whitespace‑only key not present
        Arguments.of(view, "   ", false, "Whitespace‑only key not present; should return false."), // case‑sensitive match
        Arguments.of(view, "CaseSensitive", true, "Exact case match; should return true."), // case‑different key
        Arguments.of(view, "casesensitive", false, "Different case; should return false."), // special characters key
        Arguments.of(view, "special!@#", true, "Key with special characters exists; should return true."), // trailing whitespace (no exact match)
        Arguments.of(view, "keyWithSpaces ", false, "Trailing whitespace prevents exact match; should return false."), // CharSequence implementation (StringBuilder)
        Arguments.of(view, new StringBuilder("builderKey"), false, "StringBuilder is not a String; should return false."), // very long key
        Arguments.of(view, longKey, true, "Very long key exists; should return true."));
    }

    @Test
    void containsKey_existingKeys() {
        // Keys that are present in the delegate map should be reported as present.
        assertTrue(view.containsKey("my.prop"), "Delegate contains key \"my.prop\"");
        assertTrue(view.containsKey("my.null.value"), "Delegate contains key \"my.null.value\"");
        assertTrue(view.containsKey("my.null"), "Delegate contains key \"my.null\"");
    }

    @Test
    void containsKey_missingKey() {
        // A key that was never added must return false.
        assertFalse(view.containsKey("non.existent"), "Delegate should not contain \"non.existent\"");
    }

    @Test
    void containsKey_nullKey() {
        // The underlying map does not contain a null key, so the view should also return false.
        assertFalse(view.containsKey(null), "Delegate does not contain a null key");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideContainsKeyScenarios")
    void containsKey_variousScenarios(ConfigValueMapView viewUnderTest, Object key, boolean expected, String description) {
        // The assertion itself is the focus; the description is shown by JUnit in case of failure.
        assertEquals(expected, viewUnderTest.containsKey(key), () -> "containsKey(" + String.valueOf(key) + ") expected " + expected);
    }

    @Test
    void containsKey_nullKeyAbsent() {
        // Delegate without a null key – should return false.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", ConfigValue.builder().withName("a").withValue("v").build());
        ConfigValueMapView localView = new ConfigValueMapView(map);
        assertFalse(localView.containsKey(null), "Delegate does not contain a null key, should return false");
    }

    @Test
    void containsKey_emptyDelegate() {
        // An empty delegate map must report false for any non‑null key.
        ConfigValueMapView emptyView = new ConfigValueMapView(Collections.emptyMap());
        assertFalse(emptyView.containsKey("anyKey"), "Empty delegate should return false for any key");
    }

    @Test
    void containsKey_nullDelegate_throwsNPE() {
        // Constructing with a null delegate should cause a NPE when containsKey is invoked.
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        assertThrows(NullPointerException.class, () -> nullDelegateView.containsKey("anyKey"), "Calling containsKey on a view with null delegate must throw NullPointerException");
    }

    @Test
    void containsKey_nullKeyOnConcurrentHashMap_throwsNPE() {
        // ConcurrentHashMap does not allow null keys; the underlying map will throw NPE.
        Map<String, ConfigValue> concurrentMap = new ConcurrentHashMap<>();
        ConfigValueMapView concurrentView = new ConfigValueMapView(concurrentMap);
        assertThrows(NullPointerException.class, () -> concurrentView.containsKey(null), "ConcurrentHashMap should propagate NullPointerException for null key");
    }

    @Test
    void containsKey_nonStringKeyOnTreeMap_throwsClassCastException() {
        // TreeMap with natural ordering expects comparable keys (String). Passing an Integer triggers ClassCastException.
        Map<String, ConfigValue> treeMap = new TreeMap<>();
        treeMap.put("intKey", ConfigValue.builder().withName("intKey").withValue("v").build());
        ConfigValueMapView treeView = new ConfigValueMapView(treeMap);
        assertThrows(ClassCastException.class, () -> treeView.containsKey(123), "TreeMap should throw ClassCastException for non‑String key");
    }

    @Test
    void containsKey_existingKeys_usingDefaultSetup() {
        // Keys that are present in the delegate map should be reported as present.
        assertTrue(view.containsKey("my.prop"), "Delegate contains key \"my.prop\"");
        assertTrue(view.containsKey("my.null.value"), "Delegate contains key \"my.null.value\"");
        assertTrue(view.containsKey("my.null"), "Delegate contains key \"my.null\"");
    }

    @Test
    void containsKey_missingKey_usingDefaultSetup() {
        // A key that was never added must return false.
        assertFalse(view.containsKey("non.existent"), "Delegate should not contain \"non.existent\"");
    }

    @Test
    void containsKey_nullKey_usingDefaultSetup() {
        // The underlying map does not contain a null key, so the view should also return false.
        assertFalse(view.containsKey(null), "Delegate does not contain a null key");
    }
}
