package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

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
                .withOrdinal(400)
                .build();

        Mockito.when(ctxNoProfile.proceed("my.prop")).thenReturn(originalNoProfile);

        ProfileConfigSourceInterceptor interceptorNoProfile = new ProfileConfigSourceInterceptor(new String[0]);

        ConfigValue resultNoProfile = interceptorNoProfile.getValue(ctxNoProfile, "my.prop");
        assertSame("When no profiles are defined the interceptor must return the value from the context",
                originalNoProfile, resultNoProfile);

        // -------------------------------------------------
        // 2) With an active profile – the interceptor must compare the profile value
        //    with the original value and return the one with the higher ordinal.
        // -------------------------------------------------
        ConfigSourceInterceptorContext ctxWithProfile = Mockito.mock(ConfigSourceInterceptorContext.class);
        // original value (lower ordinal) that would be returned for the *normalized* name
        ConfigValue originalLow = ConfigValue.builder()
                .withName("my.prop-dev")
                .withValue("originalLow")
                .withConfigSourceName("originalSource")
                .withOrdinal(200)          // lower than the profile value
                .build();

        Mockito.when(ctxWithProfile.proceed("my.prop-dev")).thenReturn(originalLow);

        // Create a subclass that forces a known normalized name and supplies a profile value
        ProfileConfigSourceInterceptor interceptorWithProfile = new ProfileConfigSourceInterceptor(new String[]{"dev"}) {
            @Override
            protected String activeName(final String name, final String[] profiles) {
                // force a deterministic normalized name for the test
                return "my.prop-dev";
            }

            @Override
            protected ConfigValue getProfileValue(final ConfigSourceInterceptorContext context, final String name) {
                if ("my.prop-dev".equals(name)) {
                    // profile value has a higher ordinal than the original value above
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("profile")
                            .withConfigSourceName("profileSource")
                            .withOrdinal(300)   // higher than 200
                            .build();
                }
                return null;
            }
        };

        ConfigValue resultWithProfile = interceptorWithProfile.getValue(ctxWithProfile, "my.prop");

        // The interceptor should return the profile value, but with the normalized name
        assertNotNull("Result must not be null when a profile value is present", resultWithProfile);
        assertEquals("The name of the returned ConfigValue must be the normalized name",
                "my.prop-dev", resultWithProfile.getName());
        assertEquals("The value must be the one supplied by the profile source",
                "profile", resultWithProfile.getValue());
        assertEquals("The config source name must be the one supplied by the profile source",
                "profileSource", resultWithProfile.getConfigSourceName());
        assertEquals("The ordinal must be the one supplied by the profile source",
                300, resultWithProfile.getOrdinal());
    }
}
