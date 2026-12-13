package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // Arrange – mock the interceptor context
        // -------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // The active profile is "dev"
        ConfigValue profileConfig = ConfigValue.builder()
                .withName("smallrye.profile")
                .withValue("dev")
                .build();
        // The interceptor may call getValue(name) *or* getValue(name, defaultValue);
        // we stub both signatures to be safe.
        Mockito.when(context.getValue("smallrye.profile")).thenReturn(profileConfig);
        Mockito.when(context.getValue(Mockito.eq("smallrye.profile"), Mockito.isNull()))
               .thenReturn(profileConfig);

        // Profile‑specific property (my.prop%dev) – should be chosen when present
        ConfigValue devValue = ConfigValue.builder()
                .withName("my.prop%dev")
                .withValue("devValue")
                .build();
        Mockito.when(context.getValue("my.prop%dev")).thenReturn(devValue);
        Mockito.when(context.getValue(Mockito.eq("my.prop%dev"), Mockito.isNull()))
               .thenReturn(devValue);

        // Generic property (my.prop) – fallback when no profile‑specific value exists
        ConfigValue defaultValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("defaultValue")
                .build();
        Mockito.when(context.getValue("my.prop")).thenReturn(defaultValue);
        Mockito.when(context.getValue(Mockito.eq("my.prop"), Mockito.isNull()))
               .thenReturn(defaultValue);

        // -------------------------------------------------
        // Act – invoke the interceptor
        // -------------------------------------------------
        // The interceptor needs to know the active profile; we pass it via the constructor.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // 1) Profile‑specific value is present → should be returned
        ConfigValue resultWithProfile = interceptor.getValue(context, "my.prop");
        assertSame("When a profile‑specific value exists it must be returned", devValue, resultWithProfile);

        // -------------------------------------------------
        // Arrange – remove the profile‑specific value to test fallback
        // -------------------------------------------------
        Mockito.when(context.getValue("my.prop%dev")).thenReturn(null);
        Mockito.when(context.getValue(Mockito.eq("my.prop%dev"), Mockito.any()))
               .thenReturn(null);

        // 2) No profile‑specific value → generic value must be returned
        ConfigValue resultFallback = interceptor.getValue(context, "my.prop");
        assertSame("When no profile‑specific value exists the generic value must be returned",
                defaultValue, resultFallback);
    }
}
