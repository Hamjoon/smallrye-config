package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext // mocked context used in all tests
    ctx;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference.
        reset(ctx);
    }

    /**
     * When no profiles are configured the interceptor must simply delegate
     * to {@code context.proceed(name)} and return whatever that call returns.
     */
//     @Test
//     void getValue_noProfiles_delegatesToContext() {
//         // Arrange – interceptor with an empty profile list
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
//         // Mock the context to return a dummy ConfigValue for the original name
//         ConfigValue expected = mock(ConfigValue.class);
//         when(ctx.proceed("my.prop")).thenReturn(expected);
//         // Act
//         ConfigValue result = interceptor.getValue(ctx, "my.prop");
//         // Assert
//         assertSame(expected, result, "When no profiles are active the interceptor should return the value from context.proceed");
//         verify(ctx, times(1)).proceed("my.prop");
//         verifyNoMoreInteractions(ctx);
//     }

    /**
     * When a profile value exists and there is no original value, the interceptor
     * must return the profile value (with the normalized name).
     */
//     @Test
//     void getValue_profileValueFound_noOriginal_returnsProfileValue() {
//         // Arrange – interceptor with a single profile "prof"
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         // The name that will be looked up after profile normalisation
//         String normalizedName = "%prof.my.prop";
//         // Mock the profile value that the interceptor will obtain via its own method
//         ConfigValue profileValue = mock(ConfigValue.class);
//         // the method is expected to be called
//         when(profileValue.withName(normalizedName)).thenReturn(profileValue);
//         // Spy the interceptor to stub the protected getProfileValue call
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalizedName);
//         // No original value – context.proceed should return null for the normalized name
//         when(ctx.proceed(normalizedName)).thenReturn(null);
//         // Act
//         ConfigValue result = spy.getValue(ctx, "my.prop");
//         // Assert
//         assertSame(profileValue, result, "When a profile value exists and no original value is present, the profile value should be returned");
//         verify(ctx, times(1)).proceed(normalizedName);
//         verifyNoMoreInteractions(ctx);
//     }

    /**
     * When both a profile value and an original value exist, the interceptor must compare
     * their priorities using {@link ConfigValue#CONFIG_SOURCE_COMPARATOR}. If the original
     * value has a higher priority (greater comparator result) it should be returned.
     */
//     @Test
//     void getValue_profileAndOriginal_originalHigherPriority_returnsOriginal() {
//         // Arrange – interceptor with a single profile "prof"
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalizedName = "%prof.my.prop";
//         // Mock profile value (lower ordinal)
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.getOrdinal()).thenReturn(100);
//         when(profileValue.withName(normalizedName)).thenReturn(profileValue);
//         // Mock original value (higher ordinal)
//         ConfigValue originalValue = mock(ConfigValue.class);
//         when(originalValue.getOrdinal()).thenReturn(200);
//         // Spy the interceptor to stub getProfileValue
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalizedName);
//         // Context returns the original value for the normalized name
//         when(ctx.proceed(normalizedName)).thenReturn(originalValue);
//         // Act
//         ConfigValue result = spy.getValue(ctx, "my.prop");
//         // Assert
//         assertSame(originalValue, result, "When the original value has a higher priority, it should be returned");
//         verify(ctx, times(1)).proceed(normalizedName);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_profilesPresent_profileValueNull_fallbackToContext() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         // Normalised name that activeName would produce
//         String normalized = "%dev.my.prop";
//         // Spy to stub getProfileValue → null
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(null).when(spy).getProfileValue(ctx, normalized);
//         ConfigValue expected = mock(ConfigValue.class);
//         // because profileValue is null, we fall back to original name
//         when(ctx.proceed("my.prop")).thenReturn(expected);
//         ConfigValue result = spy.getValue(ctx, "my.prop");
//         assertSame(expected, result);
//         // The interceptor should have called proceed with the original name (not the normalized one)
//         verify(ctx, times(1)).proceed("my.prop");
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_profileValueFound_originalNull_returnsProfileValue() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalized = "%prof.my.prop";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenReturn(null);
//         ConfigValue result = spy.getValue(ctx, "my.prop");
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(normalized);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_profileAndOriginal_profileHigherOrEqualPriority_returnsProfile() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalized = "%prof.my.prop";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.getOrdinal()).thenReturn(300);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ConfigValue originalValue = mock(ConfigValue.class);
//         // lower priority
//         when(originalValue.getOrdinal()).thenReturn(200);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenReturn(originalValue);
//         ConfigValue result = spy.getValue(ctx, "my.prop");
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(normalized);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_nameNormalization_addsProfileSuffix() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         // activeName is expected to produce "app.timeout%dev%" (suffix with %)
//         String normalized = "app.timeout%dev%";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenReturn(null);
//         ConfigValue result = spy.getValue(ctx, "app.timeout");
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(normalized);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_nameNormalization_alreadyProfiledNameUnchanged() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         String alreadyProfiled = "service.url%dev%";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(alreadyProfiled)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, alreadyProfiled);
//         when(ctx.proceed(alreadyProfiled)).thenReturn(null);
//         ConfigValue result = spy.getValue(ctx, alreadyProfiled);
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(alreadyProfiled);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_multipleProfiles_firstProfileWins() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "test"));
//         String normalized = "db.pool.size%dev%";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenReturn(null);
//         ConfigValue result = spy.getValue(ctx, "db.pool.size");
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(normalized);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_multipleProfiles_nameAlreadyContainsLaterProfile() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev", "test"));
//         String alreadyProfiled = "db.pool.size%test%";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(alreadyProfiled)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, alreadyProfiled);
//         when(ctx.proceed(alreadyProfiled)).thenReturn(null);
//         ConfigValue result = spy.getValue(ctx, alreadyProfiled);
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(alreadyProfiled);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_emptyProfileString_treatedAsNoProfiles() {
//         // empty string
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of(""));
//         ConfigValue expected = mock(ConfigValue.class);
//         when(ctx.proceed("cache.enabled")).thenReturn(expected);
//         ConfigValue result = interceptor.getValue(ctx, "cache.enabled");
//         assertSame(expected, result);
//         verify(ctx, times(1)).proceed("cache.enabled");
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_comparatorEquality_profileWinsWhenZero() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalized = "%prof.feature.flag";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.getOrdinal()).thenReturn(100);
//         when(profileValue.getConfigSourceOrdinal()).thenReturn(100);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ConfigValue originalValue = mock(ConfigValue.class);
//         when(originalValue.getOrdinal()).thenReturn(100);
//         when(originalValue.getConfigSourceOrdinal()).thenReturn(100);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenReturn(originalValue);
//         ConfigValue result = spy.getValue(ctx, "feature.flag");
//         // When comparator returns 0 the code falls back to profileValue
//         assertSame(profileValue, result);
//         verify(ctx, times(1)).proceed(normalized);
//         verifyNoMoreInteractions(ctx);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getValue_nullProfilesArray_throwsNPE() throws Exception {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("any"));
        // Force the private field 'profiles' to null via reflection
        Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        f.setAccessible(true);
        f.set(interceptor, null);
        assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, "app.timeout"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValue_nullName_throwsNPE() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValue_nullContext_throwsNPE() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "db.url"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValue_getProfileValueThrows_propagatesException() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
        String normalized = "%prof.service.endpoint";
        ProfileConfigSourceInterceptor spy = spy(interceptor);
        doThrow(new IllegalStateException("boom")).when(spy).getProfileValue(ctx, normalized);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.getValue(ctx, "service.endpoint"));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_contextProceedThrows_propagatesException() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalized = "%prof.feature.toggle";
//         ConfigValue profileValue = mock(ConfigValue.class);
//         when(profileValue.withName(normalized)).thenReturn(profileValue);
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doReturn(profileValue).when(spy).getProfileValue(ctx, normalized);
//         when(ctx.proceed(normalized)).thenThrow(new RuntimeException("context failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.getValue(ctx, "feature.toggle"));
//         assertEquals("context failure", ex.getMessage());
//     }
}