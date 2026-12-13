package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getValue_Test {

    /**
     * Interceptor under test – created per test to keep a clean state.
     */
    private ProfileConfigSourceInterceptor interceptor;

    /**
     * Mock of the {@link ConfigSourceInterceptorContext} passed to {@code getValue}.
     */
    @Mock
    ConfigSourceInterceptorContext context;

    /**
     * Common test data.
     */
    private static final String PROP_NAME = "my.prop";

    private static final String PROFILE = "prof";

    @BeforeEach
    void setupBeforeEach() {
        // By default we start with *no* profiles – individual tests will replace the interceptor
        // with the appropriate configuration (empty list or a concrete profile).
        interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
    }

    @AfterEach
    void teardownAfterEach() {
        // Resetting the mock guarantees isolation between tests.
        reset(context);
    }

    private ProfileConfigSourceInterceptor withProfiles(String... profiles) {
        // The real class has a constructor that accepts a List or var‑args; we use the var‑args one.
        return new ProfileConfigSourceInterceptor(List.of(profiles));
    }

    /**
     * Sets the private {@code profiles} field to {@code null} via reflection.
     */
    private void setProfilesToNull(ProfileConfigSourceInterceptor interceptor) throws Exception {
        Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        f.setAccessible(true);
        f.set(interceptor, null);
    }

//     private static Stream<Arguments> provideSimpleScenarios() {
//         return // group: Profiles list is empty – fallback to context.proceed(name)
//         Stream.// group: Profiles list is empty – fallback to context.proceed(name)
//         of(Arguments.of(List.of(), PROP_NAME, (Function<ProfileConfigSourceInterceptor, ConfigValue>) interceptor -> {
//             ConfigValue cv = mock(ConfigValue.class);
//             when(interceptor.contextProceed(PROP_NAME)).thenReturn(cv);
//             return cv;
//         }), // group: Profiles present but getProfileValue returns null – fallback
//         Arguments.of(List.of(PROFILE), PROP_NAME, (Function<ProfileConfigSourceInterceptor, ConfigValue>) interceptor -> {
//             return null;
//         }));
//     }

    /**
     * When the interceptor has no active profiles it must delegate directly to the context.
     */
    @Test
    void getValue_withoutProfiles_delegatesToContext() {
        // Arrange – interceptor already created with an empty profile list in @BeforeEach
        ConfigValue original = mock(ConfigValue.class);
        when(context.proceed(PROP_NAME)).thenReturn(original);
        // Act
        ConfigValue result = interceptor.getValue(context, PROP_NAME);
        // Assert
        assertSame(original, result, "Result should be the value returned by the context");
        verify(context).proceed(PROP_NAME);
        verifyNoMoreInteractions(context);
    }

    /**
     * Profile value exists, original value is {@code null}. The interceptor must return the profile value
     * (after applying {@code withName} to keep the normalized name).
     */
    @Test
    void getValue_profileValuePresent_originalNull_returnsProfileValue() {
        // Arrange
        interceptor = new ProfileConfigSourceInterceptor(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileValueWithName = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileValueWithName);
        // Spy the interceptor to stub the private helper
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        // original is null
        when(context.proceed(normalized)).thenReturn(null);
        // Act
        ConfigValue result = spy.getValue(context, PROP_NAME);
        // Assert
        assertSame(profileValueWithName, result, "Should return the profile value with the normalized name");
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
        verify(profileValue).withName(normalized);
    }

    /**
     * Both profile and original values are present. If the original value has a higher ordinal
     * (i.e. the comparator returns a positive number) the original value must win.
     */
    @Test
    void getValue_bothValuesPresent_originalHigherOrdinal_returnsOriginal() {
        // Arrange
        interceptor = new ProfileConfigSourceInterceptor(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        when(originalValue.getSourceOrdinal()).thenReturn(200);
        when(profileValue.getSourceOrdinal()).thenReturn(100);
        // Act
        ConfigValue result = spy.getValue(context, PROP_NAME);
        // Assert
        assertSame(originalValue, result, "Original value with higher ordinal should be returned");
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
    }

    /**
     * Both values are present but the profile value has a higher ordinal, therefore the profile value
     * (after {@code withName}) should be returned.
     */
    @Test
    void getValue_bothValuesPresent_profileHigherOrdinal_returnsProfile() {
        // Arrange
        interceptor = new ProfileConfigSourceInterceptor(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileValueWithName = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileValueWithName);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        when(originalValue.getSourceOrdinal()).thenReturn(100);
        when(profileValue.getSourceOrdinal()).thenReturn(200);
        // Act
        ConfigValue result = spy.getValue(context, PROP_NAME);
        // Assert
        assertSame(profileValueWithName, result, "Profile value should win when it has higher ordinal");
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
        verify(profileValue).withName(normalized);
    }

    @Test
    void getValue_profileValueNull_fallbackToContextProceed() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(null).when(spy).getProfileValue(context, normalized);
        ConfigValue original = mock(ConfigValue.class);
        when(context.proceed(PROP_NAME)).thenReturn(original);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(original, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(PROP_NAME);
    }

    @Test
    void getValue_profilePresent_originalNull_returnsProfileWithName() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileWithName = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileWithName);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(null);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(profileWithName, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
        verify(profileValue).withName(normalized);
    }

    @Test
    void getValue_bothPresent_originalHigherOrdinal_returnsOriginal() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        when(originalValue.getSourceOrdinal()).thenReturn(200);
        when(profileValue.getSourceOrdinal()).thenReturn(100);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(originalValue, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
    }

    @Test
    void getValue_bothPresent_profileHigherOrEqualOrdinal_returnsProfile() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileWithName = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileWithName);
        when(originalValue.getSourceOrdinal()).thenReturn(100);
        when(profileValue.getSourceOrdinal()).thenReturn(200);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(profileWithName, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
        verify(profileValue).withName(normalized);
    }

    @Test
    void getValue_multipleProfiles_activeNameUsesFirstMatch() {
        interceptor = withProfiles("dev", "test");
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of("dev", "test"));
        assertTrue(normalized.startsWith(PROP_NAME), "normalized name must start with original name");
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileWithName = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileWithName);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(null);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(profileWithName, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
    }

    @Test
    void getValue_comparatorReturnsZero_profileWins() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileWithName = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileWithName);
        when(originalValue.getSourceOrdinal()).thenReturn(100);
        when(profileValue.getSourceOrdinal()).thenReturn(100);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(profileWithName, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
        verify(profileValue).withName(normalized);
    }

    @Test
    void getValue_originalHigher_ensureProceedCalledWithNormalized() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        when(originalValue.getSourceOrdinal()).thenReturn(300);
        when(profileValue.getSourceOrdinal()).thenReturn(100);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(originalValue, result);
        verify(context).proceed(normalized);
    }

    @Test
    void getValue_emptyProfileString_nameUnchanged() {
        interceptor = withProfiles("");
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(""));
        assertEquals(PROP_NAME, normalized, "Empty profile should not modify the name");
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue profileWithName = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenReturn(profileWithName);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(null);
        ConfigValue result = spy.getValue(context, PROP_NAME);
        assertSame(profileWithName, result);
        verify(spy).getProfileValue(context, normalized);
        verify(context).proceed(normalized);
    }

    @Test
    void getValue_nullContext_throwsNPE() {
        interceptor = withProfiles(PROFILE);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, PROP_NAME));
    }

    @Test
    void getValue_nullName_throwsNPE() {
        interceptor = withProfiles(PROFILE);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, null));
    }

    @Test
    void getValue_nullProfilesList_throwsNPE() throws Exception {
        interceptor = withProfiles(PROFILE);
        setProfilesToNull(interceptor);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, PROP_NAME));
    }

    @Test
    void getValue_profilesContainNull_throwsNPE() {
        interceptor = withProfiles((String) null);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(context, PROP_NAME));
    }

    @Test
    void getValue_getProfileValueThrows_propagatesException() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doThrow(new RuntimeException("I/O failure")).when(spy).getProfileValue(context, normalized);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.getValue(context, PROP_NAME));
        assertEquals("I/O failure", ex.getMessage());
    }

    @Test
    void getValue_profileWithNameThrows_propagatesException() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        when(profileValue.withName(normalized)).thenThrow(new IllegalArgumentException("bad name"));
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.getValue(context, PROP_NAME));
        assertEquals("bad name", ex.getMessage());
    }

    @Test
    void getValue_comparatorThrows_propagatesException() {
        interceptor = withProfiles(PROFILE);
        String normalized = ProfileConfigSourceInterceptor.activeName(PROP_NAME, List.of(PROFILE));
        ConfigValue profileValue = mock(ConfigValue.class);
        ConfigValue originalValue = mock(ConfigValue.class);
        // Force the comparator to call getSourceOrdinal which we make throw.
        when(originalValue.getSourceOrdinal()).thenThrow(new RuntimeException("compare failure"));
        when(profileValue.getSourceOrdinal()).thenReturn(100);
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doReturn(profileValue).when(spy).getProfileValue(context, normalized);
        when(context.proceed(normalized)).thenReturn(originalValue);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.getValue(context, PROP_NAME));
        assertEquals("compare failure", ex.getMessage());
    }
}