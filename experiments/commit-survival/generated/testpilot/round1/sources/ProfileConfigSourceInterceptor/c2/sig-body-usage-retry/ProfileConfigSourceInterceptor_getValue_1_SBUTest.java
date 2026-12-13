package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // 1) No active profiles – the interceptor should simply delegate to the context
        // -------------------------------------------------
        ConfigSourceInterceptorContext ctxNoProfile = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalNoProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("originalSource")
                .build();

        Mockito.when(ctxNoProfile.proceed("my.prop")).thenReturn(originalNoProfile);

        // an empty string means “no active profile”
        ProfileConfigSourceInterceptor interceptorNoProfile = new ProfileConfigSourceInterceptor("");

        ConfigValue resultNoProfile = interceptorNoProfile.getValue(ctxNoProfile, "my.prop");
        assertSame("When no profiles are defined the interceptor must return the value from the context",
                originalNoProfile, resultNoProfile);

        // -------------------------------------------------
        // 2) With an active profile – the interceptor must compare the profile value
        //    with the original value and return the one with the higher ordinal.
        // -------------------------------------------------
        ConfigSourceInterceptorContext ctxWithProfile = Mockito.mock(ConfigSourceInterceptorContext.class);

        // original (lower‑ordinal) value for the plain name
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("originalSource")
                .build();

        // profile‑specific value (higher ordinal) – the name that the interceptor will look for
        ConfigValue profile = ConfigValue.builder()
                .withName("my.prop%dev")
                .withValue("profile")
                .withConfigSourceName("profileSource")
                .build();

        // the interceptor will ask the context for both the plain name and the profile‑specific name
        Mockito.when(ctxWithProfile.proceed("my.prop")).thenReturn(original);
        Mockito.when(ctxWithProfile.proceed("my.prop%dev")).thenReturn(profile);

        // activate the "dev" profile
        ProfileConfigSourceInterceptor interceptorWithProfile = new ProfileConfigSourceInterceptor("dev");

        ConfigValue resultWithProfile = interceptorWithProfile.getValue(ctxWithProfile, "my.prop");

        // The interceptor should return the profile value (it has the higher ordinal)
        assertNotNull("Result must not be null when a profile value is present", resultWithProfile);
        assertEquals("The name of the returned ConfigValue must be the normalized (profile) name",
                "my.prop%dev", resultWithProfile.getName());
        assertEquals("The value must be the one supplied by the profile source",
                "profile", resultWithProfile.getValue());
        assertEquals("The config source name must be the one supplied by the profile source",
                "profileSource", resultWithProfile.getConfigSourceName());
    }
}
