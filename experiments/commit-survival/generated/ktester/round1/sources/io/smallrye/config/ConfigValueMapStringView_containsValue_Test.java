package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow the stubbings used in the tests
@MockitoSettings(strictness = Strictness.LENIENT)
class ConfigValueMapStringView_containsValue_Test {

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a map that contains a non‑null entry and a null entry.
        delegate = new HashMap<>();
        delegate.put("present.key", "present");
        delegate.put("null.key", null);
        // The following entry is required for the test
        // {@code containsValue_matchingConfigValue_returnsTrue}.
        delegate.put("my.prop", "1234");
        view = new ConfigValueMapStringView(delegate, "test", 1);
    }

    private static Stream<Arguments> delegateContainsNullEntryProvider() {
        ConfigValue cvNull = ConfigValue.builder().withName("null.key").withValue(null).withRawValue(null).withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        ConfigValue cvPresent = ConfigValue.builder().withName("present.key").withValue("present").withRawValue("present").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        ConfigValue cvAbsent = ConfigValue.builder().withName("absent.key").withValue("absent").withRawValue("absent").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        return Stream.of(// null argument → delegate.containsValue(null) → true
        Arguments.of(null, true), // ConfigValue whose getValue() is null → delegate.containsValue(null) → true
        Arguments.of(cvNull, true), // ConfigValue whose value exists in delegate → true
        Arguments.of(cvPresent, true), // ConfigValue whose value does NOT exist → false
        Arguments.of(cvAbsent, false));
    }

    private static Stream<Arguments> delegateWithoutNullEntryProvider() {
        ConfigValue cvNullValue = ConfigValue.builder().withName("any").withValue(null).withRawValue(null).withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        return Stream.of(// null argument → delegate.containsValue(null) → false
        Arguments.of(null, false), // ConfigValue with null value → delegate.containsValue(null) → false
        Arguments.of(cvNullValue, false));
    }

    private static Stream<Arguments> emptyDelegateProvider() {
        ConfigValue anyCv = ConfigValue.builder().withName("any").withValue("any").withRawValue("any").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        return Stream.of(Arguments.of(null, false), Arguments.of(anyCv, false));
    }

    @Test
    void containsValue_matchingConfigValue_returnsTrue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    void containsValue_nullConfigValue_returnsTrue() {
        assertTrue(view.containsValue(null));
    }

    @Test
    void containsValue_configValueWithNullValue_returnsTrue() {
        ConfigValue cv = ConfigValue.builder().withName("my.null").withValue(null).withRawValue(null).withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    void containsValue_nonExistingValue_returnsFalse() {
        ConfigValue cv = ConfigValue.builder().withName("other.prop").withValue("5678").withRawValue("5678").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        assertFalse(view.containsValue(cv));
    }

    @Test
    void containsValue_invalidObject_throwsClassCastException() {
        // The implementation casts the argument to ConfigValue, so a wrong type should fail
        assertThrows(ClassCastException.class, () -> view.containsValue("not a ConfigValue"));
    }

    /* --------------------------------------------------------------
     *  Group: delegate contains null entry
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] value={0} → expected={1}")
    @MethodSource("delegateContainsNullEntryProvider")
    void containsValue_delegateContainsNullEntry(Object argument, boolean expected) {
        // The delegate already contains a null value (key "null.key").
        // The map also contains the string "present".
        assertEquals(expected, view.containsValue(argument));
    }

    /* --------------------------------------------------------------
     *  Group: delegate does NOT contain null entry
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] value={0} → expected={1}")
    @MethodSource("delegateWithoutNullEntryProvider")
    void containsValue_delegateWithoutNullEntry(Object argument, boolean expected) {
        // Re‑initialise delegate without any null values.
        delegate = new HashMap<>();
        delegate.put("present.key", "present");
        view = new ConfigValueMapStringView(delegate, "test", 1);
        assertEquals(expected, view.containsValue(argument));
    }

    /* --------------------------------------------------------------
     *  Group: invalid argument type
     * -------------------------------------------------------------- */
    @Test
    void containsValue_invalidArgumentType_throwsClassCastException() {
        // The implementation casts the argument to ConfigValue, so a wrong type must fail.
        assertThrows(ClassCastException.class, () -> view.containsValue("just a plain String"));
    }

    /* --------------------------------------------------------------
     *  Group: empty delegate map
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] value={0} → expected={1}")
    @MethodSource("emptyDelegateProvider")
    void containsValue_emptyDelegate(Object argument, boolean expected) {
        // empty map
        delegate = new HashMap<>();
        view = new ConfigValueMapStringView(delegate, "test", 1);
        assertEquals(expected, view.containsValue(argument));
    }

    /* --------------------------------------------------------------
     *  Group: delegate throws UnsupportedOperationException
     * -------------------------------------------------------------- */
    @Test
    void containsValue_delegateThrowsUnsupportedOperationException_nullArgument() {
        @SuppressWarnings("unchecked")
        Map<String, String> throwingDelegate = mock(Map.class);
        when(throwingDelegate.containsValue(null)).thenThrow(new UnsupportedOperationException());
        view = new ConfigValueMapStringView(throwingDelegate, "test", 1);
        assertThrows(UnsupportedOperationException.class, () -> view.containsValue(null));
    }

    @Test
    void containsValue_delegateThrowsUnsupportedOperationException_nonNullArgument() {
        @SuppressWarnings("unchecked")
        Map<String, String> throwingDelegate = mock(Map.class);
        when(throwingDelegate.containsValue("anyString")).thenThrow(new UnsupportedOperationException());
        view = new ConfigValueMapStringView(throwingDelegate, "test", 1);
        ConfigValue cv = ConfigValue.builder().withName("any").withValue("anyString").withRawValue("anyString").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        assertThrows(UnsupportedOperationException.class, () -> view.containsValue(cv));
    }

    /* --------------------------------------------------------------
     *  Group: delegate throws IllegalStateException for non‑null values
     * -------------------------------------------------------------- */
    @Test
    void containsValue_delegateThrowsIllegalStateException_nonNullArgument() {
        @SuppressWarnings("unchecked")
        Map<String, String> throwingDelegate = mock(Map.class);
        // null argument is allowed (return false), non‑null throws.
        when(throwingDelegate.containsValue(null)).thenReturn(false);
        when(throwingDelegate.containsValue("trigger")).thenThrow(new IllegalStateException("boom"));
        view = new ConfigValueMapStringView(throwingDelegate, "test", 1);
        ConfigValue cv = ConfigValue.builder().withName("trigger").withValue("trigger").withRawValue("trigger").withConfigSourceName("test").withConfigSourceOrdinal(1).build();
        assertThrows(IllegalStateException.class, () -> view.containsValue(cv));
    }

    /* --------------------------------------------------------------
     *  Group: ConfigValue.getValue throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void containsValue_configValueGetValueThrowsRuntimeException() {
        // Create a ConfigValue mock that throws from getValue()
        ConfigValue throwingCv = mock(ConfigValue.class);
        when(throwingCv.getName()).thenReturn("bad");
        when(throwingCv.getValue()).thenThrow(new RuntimeException("boom from getValue"));
        when(throwingCv.getRawValue()).thenReturn(null);
        when(throwingCv.getConfigSourceName()).thenReturn("test");
        when(throwingCv.getConfigSourceOrdinal()).thenReturn(1);
        // delegate does not matter – we just need a valid instance
        delegate = new HashMap<>();
        delegate.put("any", "any");
        view = new ConfigValueMapStringView(delegate, "test", 1);
        assertThrows(RuntimeException.class, () -> view.containsValue(throwingCv));
    }
}
