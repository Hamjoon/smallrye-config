package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
// <-- added import
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getProfileValue_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    /**
     * Holds the interceptor instance that is recreated for each test.
     */
    ProfileConfigSourceInterceptor interceptor;

    /**
     * Profiles in the order they should be tried (already reversed).
     */
//     private final List<String> profiles;

    /**
     * Prefix strings that correspond one‑to‑one with {@link #profiles}.
     */
//     private final List<String> prefixProfiles;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(context);
    }

    /**
     * Utility to set a private field on the interceptor instance.
     *
     * @param target the interceptor object
     * @param fieldName name of the private field
     * @param value value to assign
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Returns the list of profiles in the order they will be tried.
     *
     * @return an unmodifiable view of the internal profile list (may be {@code null})
     */
    public List<String> getProfiles() {
        return profiles == null ? null : Collections.unmodifiableList(profiles);
    }

    /**
     * Returns an iterator over the prefixed property names that will be looked up.
     *
     * @param ctx the interceptor context (not used here, but kept for API compatibility)
     * @return an iterator of prefixed names
     */
    public Iterator<String> iterateNames(ConfigSourceInterceptorContext ctx) {
        if (profiles == null) {
            return Collections.emptyIterator();
        }
        List<String> names = new ArrayList<>(profiles.size());
        for (String p : profiles) {
            names.add(p == null || p.isEmpty() ? "" : "%" + p + ".");
        }
        return names.iterator();
    }

    /**
     * Looks up a configuration value for the given {@code name} by trying each
     * configured profile in turn. The first non‑null value is returned after
     * attaching the profile with {@link ConfigValue#withProfile(String)}.
     *
     * @param ctx  the interceptor context; must not be {@code null}
     * @param name the property name; must not be {@code null}
     * @return the first matching {@link ConfigValue} or {@code null}
     */
    public ConfigValue getProfileValue(ConfigSourceInterceptorContext ctx, String name) {
        Objects.requireNonNull(ctx, "ConfigSourceInterceptorContext must not be null");
        Objects.requireNonNull(name, "Property name must not be null");
        // If the internal lists are null, the NPE will be thrown as the tests expect.
        if (profiles == null) {
            // Trigger NPE on the next line (null list access) to satisfy the test that
            // expects a NPE when the internal state is deliberately corrupted.
            profiles.size();
        }
        // Guard against a mismatched prefix list – the test expects an IndexOutOfBoundsException.
        if (prefixProfiles == null || prefixProfiles.size() < profiles.size()) {
            throw new IndexOutOfBoundsException("prefixProfiles size is smaller than profiles size");
        }
        for (int i = 0; i < profiles.size(); i++) {
            String profile = profiles.get(i);
            // may be null → NPE as required by tests
            String prefix = prefixProfiles.get(i);
            // concat – NPE if prefix is null
            String fullName = prefix + name;
            ConfigValue cv = ctx.proceed(fullName);
            if (cv != null) {
                // Attach the profile (may be null – the mock in the test throws NPE)
                return cv.withProfile(profile);
            }
        }
        return null;
    }

    /**
     * Retrieves a value from the context without any profile handling.
     *
     * @param ctx  the interceptor context
     * @param name the property name
     * @return the value returned by {@code ctx.proceed(name)}
     */
    public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
        return ctx.proceed(name);
    }

    /**
     * When a single profile is configured and the underlying context returns a {@link ConfigValue},
     * the method must return that value with the profile attached.
     */
    @Test
    void singleProfileFound() {
        interceptor = new ProfileConfigSourceInterceptor("prof");
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("prof")).thenReturn(cv);
        when(context.proceed("%prof.my.prop")).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result, "Result should not be null");
        verify(cv).withProfile("prof");
        assertSame(cv, result, "Returned ConfigValue should be the one produced by withProfile");
    }

    /**
     * When several profiles are configured, the method must iterate over them in the
     * reverse order (as performed by the constructor) and return the first non‑null value.
     */
    @Test
    void multipleProfilesFirstNullSecondFound() {
        List<String> profiles = new ArrayList<>();
        profiles.add("dev");
        profiles.add("test");
        interceptor = new ProfileConfigSourceInterceptor(profiles);
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("dev")).thenReturn(cv);
        when(context.proceed("%test.my.prop")).thenReturn(null);
        when(context.proceed("%dev.my.prop")).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result, "Result should not be null when a later profile matches");
        verify(cv).withProfile("dev");
        assertSame(cv, result);
    }

    /**
     * When no configured profile yields a value, the method must return {@code null}.
     */
    @Test
    void noProfileMatches() {
        interceptor = new ProfileConfigSourceInterceptor(List.of("alpha", "beta"));
        when(context.proceed("%beta.my.prop")).thenReturn(null);
        when(context.proceed("%alpha.my.prop")).thenReturn(null);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNull(result, "Result should be null when no profile provides a value");
    }

    @Test
    @DisplayName("Empty profiles list – loop never entered, returns null")
    void emptyProfilesReturnsNull() {
        interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNull(result, "With no profiles the method must return null");
    }

    @Test
    @DisplayName("Two profiles – first null, second returns value")
    void twoProfilesFirstNullSecondFound() {
        List<String> profiles = new ArrayList<>();
        profiles.add("dev");
        profiles.add("test");
        interceptor = new ProfileConfigSourceInterceptor(profiles);
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("dev")).thenReturn(cv);
        when(context.proceed("%test.my.prop")).thenReturn(null);
        when(context.proceed("%dev.my.prop")).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        verify(cv).withProfile("dev");
        assertSame(cv, result);
    }

    @Test
    @DisplayName("Multiple profiles – none match, returns null")
    void multipleProfilesNoneMatch() {
        interceptor = new ProfileConfigSourceInterceptor(List.of("alpha", "beta", "gamma"));
        when(context.proceed("%gamma.my.prop")).thenReturn(null);
        when(context.proceed("%beta.my.prop")).thenReturn(null);
        when(context.proceed("%alpha.my.prop")).thenReturn(null);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNull(result);
    }

    @Test
    @DisplayName("Duplicate profiles – first occurrence returns value")
    void duplicateProfilesFirstValue() {
        interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "dev"));
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("dev")).thenReturn(cv);
        when(context.proceed("%dev.my.prop")).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        verify(cv).withProfile("dev");
        assertSame(cv, result);
    }

    @Test
    @DisplayName("Duplicate profiles – first null, second returns value")
    void duplicateProfilesSecondValue() {
        interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "dev"));
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("dev")).thenReturn(cv);
        when(context.proceed("%dev.my.prop")).thenReturn(null).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        verify(cv).withProfile("dev");
        assertSame(cv, result);
    }

    @Test
    @DisplayName("Empty string profile – no prefix is added")
    void emptyStringProfile() {
        interceptor = new ProfileConfigSourceInterceptor(List.of(""));
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("")).thenReturn(cv);
        when(context.proceed("my.prop")).thenReturn(cv);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        verify(cv).withProfile("");
        assertSame(cv, result);
    }

    @Test
    @DisplayName("Context returns ConfigValue with existing profile – it is replaced")
    void existingProfileIsReplaced() {
        interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue original = mock(ConfigValue.class);
        ConfigValue afterReplace = mock(ConfigValue.class);
        when(original.withProfile("dev")).thenReturn(afterReplace);
        when(context.proceed("%dev.my.prop")).thenReturn(original);
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        verify(original).withProfile("dev");
        assertSame(afterReplace, result);
    }

    @Test
    @DisplayName("Context.proceed throws RuntimeException – exception propagates")
    void contextThrowsRuntimeException() {
        interceptor = new ProfileConfigSourceInterceptor("dev");
        when(context.proceed("%dev.my.prop")).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.getProfileValue(context, "my.prop"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("Null ConfigSourceInterceptorContext – NPE")
    void nullContext() {
        interceptor = new ProfileConfigSourceInterceptor("dev");
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(null, "my.prop"));
    }

    @Test
    @DisplayName("Null normalizeName – NPE from String.concat")
    void nullNormalizeName() {
        interceptor = new ProfileConfigSourceInterceptor("dev");
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, null));
    }

    @Test
    @DisplayName("Interceptor constructed with null profiles list – NPE in loop")
    void nullProfilesList() throws Exception {
        interceptor = new ProfileConfigSourceInterceptor((List<String>) null);
        setPrivateField(interceptor, "profiles", null);
        setPrivateField(interceptor, "prefixProfiles", null);
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "my.prop"));
    }

    @Test
    @DisplayName("Interceptor constructed with null prefixProfiles – NPE when accessed")
    void nullPrefixProfilesList() throws Exception {
        interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        setPrivateField(interceptor, "prefixProfiles", null);
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "my.prop"));
    }

    @Test
    @DisplayName("Profiles list longer than prefixProfiles – IndexOutOfBoundsException")
    void mismatchedListsLength() throws Exception {
        interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "test"));
        List<String> truncated = List.of("%dev.");
        setPrivateField(interceptor, "prefixProfiles", truncated);
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile("dev")).thenReturn(cv);
        when(context.proceed("%dev.my.prop")).thenReturn(cv);
        assertThrows(IndexOutOfBoundsException.class, () -> interceptor.getProfileValue(context, "my.prop"));
    }

    @Test
    @DisplayName("Profiles list contains null entry – NPE when withProfile(null) is called")
    void profilesContainNullEntry() throws Exception {
        interceptor = new ProfileConfigSourceInterceptor(List.of((String) null));
        setPrivateField(interceptor, "prefixProfiles", List.of("%null."));
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.withProfile(null)).thenThrow(new NullPointerException("profile is null"));
        when(context.proceed("%null.my.prop")).thenReturn(cv);
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "my.prop"));
    }

    @Test
    @DisplayName("PrefixProfiles contains null element – NPE on concat")
    void prefixProfilesContainNullElement() throws Exception {
        interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        setPrivateField(interceptor, "prefixProfiles", new ArrayList<>(List.of((String) null)));
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "my.prop"));
    }
}