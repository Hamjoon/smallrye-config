package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getValue_Test {

//     @Mock
    ConfigSourceInterceptorContext // mock of the chain context
    context;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the @Mock fields automatically
        // Reset any previous interactions
        reset(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original comparator after each test that may have replaced it
        // (If a test did not replace it, this is a no‑op)
        Field field = ConfigValue.class.getDeclaredField("CONFIG_SOURCE_COMPARATOR");
        field.setAccessible(true);
        // The original comparator is stored in a system property by the test that replaced it
        String original = System.getProperty("originalComparator");
        if (original != null) {
            // Not a perfect restore but ensures we do not leak a custom comparator between tests
            field.set(null, (Comparator<ConfigValue>) (a, b) -> Integer.parseInt(original));
            System.clearProperty("originalComparator");
        }
    }

    /**
     * Helper that temporarily replaces the static CONFIG_SOURCE_COMPARATOR with a custom one.
     */
    private static Comparator<ConfigValue> replaceComparator(Comparator<ConfigValue> newComparator) throws Exception {
        Field field = ConfigValue.class.getDeclaredField("CONFIG_SOURCE_COMPARATOR");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Comparator<ConfigValue> old = (Comparator<ConfigValue>) field.get(null);
        field.set(null, newComparator);
        return old;
    }

    /**
     * When the interceptor has no active profiles it must delegate directly to the
     * {@link ConfigSourceInterceptorContext#proceed(String)} method and return whatever
     * that method returns.
     */
    @Test
    void getValue_noProfiles_delegatesToContext() {
        // Arrange: interceptor with an empty profile list
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(new ArrayList<>());
        // Mock a ConfigValue that the context will return
        ConfigValue expected = mock(ConfigValue.class);
        when(context.proceed("my.prop")).thenReturn(expected);
        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // Assert
        assertSame(expected, result, "Result should be the value returned by context.proceed()");
        verify(context, times(1)).proceed("my.prop");
        // No interaction with getProfileValue (it is never called because profiles list is empty)
    }

    /**
     * When a profile is active and a profile‑specific value exists, the interceptor must
     * return that profile value (potentially after calling {@code withName} to adjust the name).
     * The original value from the context is {@code null} in this scenario.
     */
    @Test
    void getValue_profileValueExists_originalIsNull_returnsProfileValue() {
        // Arrange: interceptor with a single profile "prof"
        ProfileConfigSourceInterceptor real = new ProfileConfigSourceInterceptor("prof");
        // Spy the interceptor so we can stub the protected method getProfileValue
        ProfileConfigSourceInterceptor interceptor = Mockito.spy(real);
        // Normalised name for the test (activeName will simply prepend the profile)
        String normalizedName = "my.prop";
        // Mock the profile value that should be returned
        ConfigValue profileValue = mock(ConfigValue.class);
        // The interceptor calls profileValue.withName(normalizedName) before returning it
        when(profileValue.withName(normalizedName)).thenReturn(profileValue);
        // Stub getProfileValue to return the mocked profile value
        doReturn(profileValue).when(interceptor).getProfileValue(any(ConfigSourceInterceptorContext.class), eq(normalizedName));
        // The original value (context.proceed) is null – this forces the interceptor to use the profile value
        when(context.proceed(normalizedName)).thenReturn(null);
        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // Assert
        assertSame(profileValue, result, "Result should be the profile value after withName() is applied");
        // Verify that the interceptor asked for the profile value first
        verify(interceptor, times(1)).getProfileValue(context, normalizedName);
        // Verify that the context was still consulted for the original value (which is null)
        verify(context, times(1)).proceed(normalizedName);
        // Ensure no further interactions
        verifyNoMoreInteractions(context, interceptor);
    }

    /**
     * When a profile is active but no profile‑specific value exists, the interceptor must
     * fall back to the original value supplied by {@code context.proceed(name)}.
     */
    @Test
    void getValue_profileValueMissing_fallsBackToOriginal() {
        // Arrange: interceptor with a single profile "prof"
        ProfileConfigSourceInterceptor real = new ProfileConfigSourceInterceptor("prof");
        ProfileConfigSourceInterceptor interceptor = Mockito.spy(real);
        String normalizedName = "my.prop";
        // No profile value – stub getProfileValue to return null
        doReturn(null).when(interceptor).getProfileValue(any(ConfigSourceInterceptorContext.class), eq(normalizedName));
        // Original value that should be returned
        ConfigValue originalValue = mock(ConfigValue.class);
        when(context.proceed(normalizedName)).thenReturn(originalValue);
        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");
        // Assert
        assertSame(originalValue, result, "When no profile value is present, the original value should be returned");
        verify(interceptor, times(1)).getProfileValue(context, normalizedName);
        verify(context, times(1)).proceed(normalizedName);
        verifyNoMoreInteractions(context, interceptor);
    }

    @Test
    void getValue_profileValuePresent_originalHigherPriority_returnsOriginal() throws Exception {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        // Force comparator to treat original as higher priority (return >0)
        Comparator<ConfigValue> higher = (o, p) -> 1;
        Comparator<ConfigValue> old = replaceComparator(higher);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue profile = mock(ConfigValue.class);
        when(profile.withName("my.prop")).thenReturn(profile);
        // Spy to stub getProfileValue
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);
        doReturn(profile).when(spy).getProfileValue(any(), eq("my.prop"));
        when(context.proceed("my.prop")).thenReturn(original);
        ConfigValue result = spy.getValue(context, "my.prop");
        assertSame(original, result, "When original has higher priority it must be returned");
        verify(spy).getProfileValue(context, "my.prop");
        verify(context).proceed("my.prop");
        // restore original comparator
        replaceComparator(old);
    }

    @Test
    void getValue_profileValuePresent_originalLowerOrEqualPriority_returnsProfileWithName() throws Exception {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        // Comparator returns -1 (original lower) -> profile should win
        Comparator<ConfigValue> lower = (o, p) -> -1;
        Comparator<ConfigValue> old = replaceComparator(lower);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue profile = mock(ConfigValue.class);
        when(profile.withName("my.prop")).thenReturn(profile);
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);
        doReturn(profile).when(spy).getProfileValue(any(), eq("my.prop"));
        when(context.proceed("my.prop")).thenReturn(original);
        ConfigValue result = spy.getValue(context, "my.prop");
        assertSame(profile, result, "Profile value (after withName) must be returned when original priority is not higher");
        verify(spy).getProfileValue(context, "my.prop");
        verify(context).proceed("my.prop");
        replaceComparator(old);
    }

    @Test
    void getValue_nullPropertyName_throwsNullPointerException() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, null));
    }

    @Test
    void getValue_profilesListContainsEmptyString_behavesLikeNoProfile() {
        // profiles list with a single empty string
        List<String> profiles = Collections.singletonList("");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        ConfigValue expected = mock(ConfigValue.class);
        when(context.proceed("my.prop")).thenReturn(expected);
        ConfigValue result = interceptor.getValue(context, "my.prop");
        assertSame(expected, result);
        verify(context).proceed("my.prop");
    }

    @Test
    void getValue_originalEqualPriority_returnsProfileValue() throws Exception {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("stage");
        // Comparator returns 0 (equal priority)
        Comparator<ConfigValue> equal = (o, p) -> 0;
        Comparator<ConfigValue> old = replaceComparator(equal);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue profile = mock(ConfigValue.class);
        when(profile.withName("stage.my.prop")).thenReturn(profile);
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);
        doReturn(profile).when(spy).getProfileValue(any(), eq("stage.my.prop"));
        when(context.proceed("stage.my.prop")).thenReturn(original);
        ConfigValue result = spy.getValue(context, "my.prop");
        assertSame(profile, result, "When priorities are equal, profile value should be chosen");
        verify(spy).getProfileValue(context, "stage.my.prop");
        verify(context).proceed("stage.my.prop");
        replaceComparator(old);
    }

    @Test
    void getValue_nullProfilesList_throwsNullPointerException() {
        // Directly use the constructor that accepts a List (null)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((List<String>) null);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, "some.prop"));
    }

    @Test
    void getValue_nullContext_throwsNullPointerException() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "my.prop"));
    }

    @Test
    void getValue_contextProceedThrowsConfigException_propagates() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(new ArrayList<>());
        when(context.proceed("my.prop")).thenThrow(new ConfigException("lookup failed"));
        ConfigException thrown = assertThrows(ConfigException.class, () -> interceptor.getValue(context, "my.prop"));
        assertEquals("lookup failed", thrown.getMessage());
        verify(context).proceed("my.prop");
    }

    @Test
    void getValue_profilesListContainsNullElement_throwsNullPointerException() {
        List<String> profiles = new ArrayList<>();
        profiles.add("dev");
        profiles.add(null);
        profiles.add("test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        // activeName will iterate over profiles and hit the null entry → NPE
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, "my.prop"));
    }

    @Test
    void getValue_multipleProfiles_firstMatchingUsed() throws Exception {
        // profiles ["dev","test"]; name without prefix should become "dev.my.prop"
        List<String> profiles = new ArrayList<>();
        profiles.add("dev");
        profiles.add("test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        ConfigValue devValue = mock(ConfigValue.class);
        when(devValue.withName("dev.my.prop")).thenReturn(devValue);
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);
        doReturn(devValue).when(spy).getProfileValue(any(), eq("dev.my.prop"));
        // context.proceed should never be called for the original name in this path
        when(context.proceed("dev.my.prop")).thenReturn(null);
        ConfigValue result = spy.getValue(context, "my.prop");
        assertSame(devValue, result);
        verify(spy).getProfileValue(context, "dev.my.prop");
        verify(context).proceed("dev.my.prop");
    }

    @Test
    void getValue_nameAlreadyNormalized_withProfileValue_lowerPriority_returnsProfile() throws Exception {
        // name already contains profile prefix "prod."
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("prod");
        // Comparator returns -1 (original lower) → profile wins
        Comparator<ConfigValue> lower = (o, p) -> -1;
        Comparator<ConfigValue> old = replaceComparator(lower);
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue profile = mock(ConfigValue.class);
        when(profile.withName("prod.my.prop")).thenReturn(profile);
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);
        doReturn(profile).when(spy).getProfileValue(any(), eq("prod.my.prop"));
        when(context.proceed("prod.my.prop")).thenReturn(original);
        ConfigValue result = spy.getValue(context, "prod.my.prop");
        assertSame(profile, result);
        verify(spy).getProfileValue(context, "prod.my.prop");
        verify(context).proceed("prod.my.prop");
        replaceComparator(old);
    }
}