package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // Arrange – set the active profile to "dev"
        // -------------------------------------------------
        System.setProperty("smallrye.config.profile", "dev");
        // the interceptor expects the active profile (or a list of profiles) in its constructor
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // -------------------------------------------------
        // Scenario 1 – a profile‑specific value exists
        // -------------------------------------------------
        ConfigSourceInterceptorContext ctx1 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue profileValue = ConfigValue.builder()
                .withName("my.prop%dev")
                .withValue("devValue")
                .withConfigSourceName("profileSource")
                .withConfigSourceOrdinal(400)
                .build();
        ConfigValue defaultValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("defaultValue")
                .withConfigSourceName("defaultSource")
                .withConfigSourceOrdinal(300)
                .build();

        // profile‑specific value is present
        Mockito.when(ctx1.proceed("my.prop%dev")).thenReturn(profileValue);
        // default value would be returned if the interceptor fell back
        Mockito.when(ctx1.proceed("my.prop")).thenReturn(defaultValue);

        ConfigValue result1 = interceptor.getValue(ctx1, "my.prop");

        // The interceptor must return the profile‑specific value
        assertThat(result1, is(profileValue));
        // It must not have asked for the non‑profile name
        Mockito.verify(ctx1, Mockito.never()).proceed("my.prop");

        // -------------------------------------------------
        // Scenario 2 – no profile‑specific value, fallback to default
        // -------------------------------------------------
        ConfigSourceInterceptorContext ctx2 = Mockito.mock(ConfigSourceInterceptorContext.class);
        // profile‑specific value is absent
        Mockito.when(ctx2.proceed("my.prop%dev")).thenReturn(null);
        // default value is present
        Mockito.when(ctx2.proceed("my.prop")).thenReturn(defaultValue);

        ConfigValue result2 = interceptor.getValue(ctx2, "my.prop");

        // The interceptor must return the default value
        assertThat(result2, is(defaultValue));
        // Verify that both look‑ups were performed (profile first, then default)
        Mockito.verify(ctx2).proceed("my.prop%dev");
        Mockito.verify(ctx2).proceed("my.prop");
    }
}
