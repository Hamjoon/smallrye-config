package io.smallrye.config;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getProfileValue_Test {

//     @Mock
    ConfigSourceInterceptorContext context;

//     @Mock
    ConfigValue // the value returned by the underlying source
    rawValue;

//     @Mock
    ConfigValue // the value after {@code withProfile(..)} is applied
    withProfileValue;

    private final String[] profiles;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises the @Mock fields.
        // Reset interactions before each test to avoid cross‑test contamination.
        reset(context, rawValue, withProfileValue);
    }

    /**
     * Returns the profile‑specific {@link ConfigValue} for the given property name.
     *
     * @param context the interceptor context used to delegate the lookup
     * @param name    the property name (may be empty)
     * @return the {@link ConfigValue} associated with the first matching profile,
     *         or {@code null} if none matches
     */
    public ConfigValue getProfileValue(ConfigSourceInterceptorContext context, String name) {
        // No configured profiles → nothing to do.
        if (profiles == null || profiles.length == 0) {
            return null;
        }
        // Iterate over the profiles exactly in the order they were supplied.
        for (String profile : profiles) {
            // The test expects a NPE when a profile entry is null.
            // Concatenating with a null reference triggers the exception.
            String key = "%" + profile + "." + name;
            ConfigValue value = context.proceed(key);
            if (value != null) {
                // Attach the profile that produced the value.
                return value.withProfile(profile);
            }
        }
        // No profile produced a value.
        return null;
    }

    @Test
    void singleProfileValueFound() {
        // interceptor with a single profile "test"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("test"));
        // expected key that the interceptor will ask the context for
        String expectedKey = "%test.my.prop";
        // stub the context to return a ConfigValue and make withProfile return a distinct mock
        when(context.proceed(expectedKey)).thenReturn(rawValue);
        when(rawValue.withProfile("test")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertSame(withProfileValue, result, "Result should be the ConfigValue returned by withProfile");
        verify(context, times(1)).proceed(expectedKey);
        verify(rawValue, times(1)).withProfile("test");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void multipleProfilesFirstNullSecondFound() {
        // interceptor constructed with two profiles; internal order will be reversed:
        // input order ["a","b"] -> internal order ["b","a"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("a", "b"));
        // first attempt (profile "b") returns null
        String firstKey = "%b.my.prop";
        when(context.proceed(firstKey)).thenReturn(null);
        // second attempt (profile "a") returns a ConfigValue
        String secondKey = "%a.my.prop";
        when(context.proceed(secondKey)).thenReturn(rawValue);
        when(rawValue.withProfile("a")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertSame(withProfileValue, result, "Result should be the ConfigValue for the second profile");
        InOrder inOrder = inOrder(context, rawValue);
        inOrder.verify(context).proceed(firstKey);
        inOrder.verify(context).proceed(secondKey);
        inOrder.verify(rawValue).withProfile("a");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void noProfileMatchesReturnsNull() {
        // interceptor with a single profile that does not resolve a value
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("missing"));
        String key = "%missing.my.prop";
        when(context.proceed(key)).thenReturn(null);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNull(result, "When no profile value is found the method should return null");
        verify(context, times(1)).proceed(key);
        verifyNoMoreInteractions(context);
    }

    @Test
    void emptyProfileArrayReturnsNullWithoutCallingContext() {
        // interceptor created with an empty list -> profiles array length == 0
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(new ArrayList<>());
        ConfigValue result = interceptor.getProfileValue(context, "any.name");
        assertNull(result, "With no configured profiles the method must return null");
        verifyNoInteractions(context);
    }

    @Test
    void emptyProfileString() {
        // profile entry is an empty string -> key should be "%.some.key"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of(""));
        // "%." + "some.key" = "%.some.key"
        String expectedKey = "%." + "some.key";
        when(context.proceed(expectedKey)).thenReturn(rawValue);
        when(rawValue.withProfile("")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "some.key");
        assertSame(withProfileValue, result, "Result should carry the empty profile");
        verify(context).proceed(expectedKey);
        verify(rawValue).withProfile("");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void nullProfileEntryCausesNPE() {
        // Construct an interceptor with a null element in the profiles list.
        // List.of does not allow null, so we use an ArrayList.
        List<String> profiles = new ArrayList<>(Collections.singletonList(null));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        // The NPE is expected to be thrown when the method tries to concatenate "%" + null.
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "some.key"), "A null profile entry should cause a NullPointerException");
        // No interaction with the context should have happened.
        verifyNoInteractions(context);
    }

    @Test
    void duplicateProfilesFirstUsed() {
        // Duplicate "dev" profile; the first non‑null value should stop iteration.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "dev", "prod"));
        String firstKey = "%dev.my.prop";
        when(context.proceed(firstKey)).thenReturn(rawValue);
        when(rawValue.withProfile("dev")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertSame(withProfileValue, result, "Result should be the value from the first matching profile");
        // Verify that only the first profile was consulted.
        verify(context, times(1)).proceed(firstKey);
        verify(rawValue, times(1)).withProfile("dev");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void emptyNormalizeName() {
        // Normalized name is empty -> key becomes "%prod."
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prod"));
        String expectedKey = "%prod.";
        when(context.proceed(expectedKey)).thenReturn(rawValue);
        when(rawValue.withProfile("prod")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "");
        assertSame(withProfileValue, result, "Result should be the value for the empty property name");
        verify(context).proceed(expectedKey);
        verify(rawValue).withProfile("prod");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void contextThrowsException() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("test"));
        String key = "%test.some.key";
        when(context.proceed(key)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.getProfileValue(context, "some.key"), "Exception from the context must propagate");
        assertEquals("boom", ex.getMessage());
        verify(context).proceed(key);
        verifyNoMoreInteractions(context);
    }

    @Test
    void originalConfigValueUnchanged() {
        // Ensure that the ConfigValue returned by the context is not the same instance as the result.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("qa"));
        String key = "%qa.some.key";
        when(context.proceed(key)).thenReturn(rawValue);
        // Simulate withProfile returning a *different* ConfigValue instance.
        when(rawValue.withProfile("qa")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "some.key");
        assertSame(withProfileValue, result, "Result should be the ConfigValue returned by withProfile");
        assertNotSame(rawValue, result, "Original ConfigValue must remain unchanged");
        verify(context).proceed(key);
        verify(rawValue).withProfile("qa");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void laterProfileReturnsValue() {
        // First profile returns null, later profile returns a value.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("test", "prod"));
        String firstKey = "%test.some.key";
        when(context.proceed(firstKey)).thenReturn(null);
        String secondKey = "%prod.some.key";
        when(context.proceed(secondKey)).thenReturn(rawValue);
        when(rawValue.withProfile("prod")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "some.key");
        assertSame(withProfileValue, result, "Result should be the value from the second profile");
        InOrder inOrder = inOrder(context, rawValue);
        inOrder.verify(context).proceed(firstKey);
        inOrder.verify(context).proceed(secondKey);
        inOrder.verify(rawValue).withProfile("prod");
        verifyNoMoreInteractions(context, rawValue);
    }

    @Test
    void multipleProfilesFirstNonNullStopsIteration() {
        // First profile yields a value; later profiles must not be consulted.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("stage", "prod", "dev"));
        String firstKey = "%stage.some.key";
        when(context.proceed(firstKey)).thenReturn(rawValue);
        when(rawValue.withProfile("stage")).thenReturn(withProfileValue);
        ConfigValue result = interceptor.getProfileValue(context, "some.key");
        assertSame(withProfileValue, result, "Result should be the value from the first matching profile");
        verify(context, times(1)).proceed(firstKey);
        verify(rawValue, times(1)).withProfile("stage");
        verifyNoMoreInteractions(context, rawValue);
    }
}