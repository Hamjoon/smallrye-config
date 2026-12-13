package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_get_Test {

    private Map<String, ConfigValue> delegate;

    private ConfigValueMapView view;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a mutable map that will be wrapped by ConfigValueMapView
        delegate = new HashMap<>();
        // a regular entry with a value
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        // an entry whose ConfigValue exists but has no value (null)
        delegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").build());
        // an entry that is explicitly null in the delegate map
        delegate.put("my.null", null);
        // additional entries required for the extended test matrix
        delegate.put("emptyStringKey", ConfigValue.builder().withName("emptyStringKey").withValue("").build());
        delegate.put("whitespaceKey", ConfigValue.builder().withName("whitespaceKey").withValue("   ").build());
        delegate.put("unicodeKey", ConfigValue.builder().withName("unicodeKey").withValue("こんにちは").build());
        // a very long string (10 000 characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        delegate.put("largeValueKey", ConfigValue.builder().withName("largeValueKey").withValue(sb.toString()).build());
        // WHEN – the view is created (the constructor makes the map unmodifiable)
        view = new ConfigValueMapView(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse
        delegate = null;
        view = null;
    }

    /**
     * Parameter source that mirrors the JSON test matrix for normal operation.
     */
    private static Stream<Arguments> provideGetScenarios() {
        // a large string of 10 000 'x' characters – same as built in @BeforeEach
        StringBuilder large = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            large.append('x');
        }
        return Stream.of(// existing entry with a regular value
        Arguments.of("my.prop", "1234"), // entry whose ConfigValue has a null value
        Arguments.of("my.null.value", null), // entry explicitly mapped to null
        Arguments.of("my.null", null), // missing key
        Arguments.of("missingKey", null), // non‑String key (Integer)
        Arguments.of(12345, null), // null key
        Arguments.of(null, null), // empty string value
        Arguments.of("emptyStringKey", ""), // whitespace‑only value
        Arguments.of("whitespaceKey", "   "), // Unicode value
        Arguments.of("unicodeKey", "こんにちは"), // Very long value
        Arguments.of("largeValueKey", large.toString()));
    }

    @Test
    void getExistingValue() {
        // THEN – the value stored in the ConfigValue is returned
        assertEquals("1234", view.get("my.prop"));
    }

    @Test
    void getWhenConfigValueHasNoValue() {
        // THEN – a ConfigValue without an explicit value yields null
        assertNull(view.get("my.null.value"));
    }

    @Test
    void getWhenDelegateEntryIsNull() {
        // THEN – a null entry in the delegate map also yields null
        assertNull(view.get("my.null"));
    }

    @Test
    void getWhenKeyIsAbsent() {
        // THEN – a missing key returns null (same contract as Map#get)
        assertNull(view.get("non.existent"));
    }

    @Test
    void getWithNonStringKey() {
        // THEN – passing a key of a different type results in null because the underlying
        // map will not contain such a key (no ClassCastException is expected)
        assertNull(view.get(123));
    }

    @ParameterizedTest(name = "get({0}) → {1}")
    @MethodSource("provideGetScenarios")
    void getVariousScenarios(Object key, String expected) {
        // WHEN
        String actual = view.get(key);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void getThrowsWhenDelegateIsNull() {
        // GIVEN a view constructed with a null delegate
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        // THEN invoking get should throw NPE because delegate.get(...) is dereferenced
        assertThrows(NullPointerException.class, () -> nullDelegateView.get("anyKey"));
    }

    @Test
    void getPropagatesClassCastExceptionFromDelegate(@Mock Map<String, ConfigValue> mockMap) {
        // GIVEN a delegate that throws ClassCastException for any key
        when(mockMap.get(any())).thenThrow(new ClassCastException("bad key type"));
        ConfigValueMapView viewWithBadMap = new ConfigValueMapView(mockMap);
        // THEN the exception propagates unchanged
        assertThrows(ClassCastException.class, () -> viewWithBadMap.get(12345));
    }

    @Test
    void getPropagatesIllegalStateExceptionFromDelegate(@Mock Map<String, ConfigValue> mockMap) {
        // GIVEN a delegate that throws IllegalStateException for a specific key
        when(mockMap.get("badKey")).thenThrow(new IllegalStateException("illegal state"));
        ConfigValueMapView viewWithBadMap = new ConfigValueMapView(mockMap);
        // THEN the exception bubbles up
        assertThrows(IllegalStateException.class, () -> viewWithBadMap.get("badKey"));
    }

    @Test
    void getPropagatesNullPointerExceptionForNullKeyFromDelegate(@Mock Map<String, ConfigValue> mockMap) {
        // GIVEN a delegate that does not allow null keys and throws NPE
        when(mockMap.get(isNull())).thenThrow(new NullPointerException("null keys not allowed"));
        ConfigValueMapView viewWithBadMap = new ConfigValueMapView(mockMap);
        // THEN the NPE is propagated
        assertThrows(NullPointerException.class, () -> viewWithBadMap.get(null));
    }

    @Test
    void getPropagatesExceptionFromConfigValue(@Mock Map<String, ConfigValue> mockMap, @Mock ConfigValue explodingValue) {
        // GIVEN a ConfigValue whose getValue() throws IllegalArgumentException
        when(explodingValue.getValue()).thenThrow(new IllegalArgumentException("bad value"));
        delegate.put("exceptionKey", explodingValue);
        ConfigValueMapView viewWithExplodingValue = new ConfigValueMapView(delegate);
        // THEN the IllegalArgumentException bubbles out of get(...)
        assertThrows(IllegalArgumentException.class, () -> viewWithExplodingValue.get("exceptionKey"));
    }
}
