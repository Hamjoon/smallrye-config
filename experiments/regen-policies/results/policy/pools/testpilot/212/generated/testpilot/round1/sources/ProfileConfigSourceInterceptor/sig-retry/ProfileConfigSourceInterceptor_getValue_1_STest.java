package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // set the active profile to "dev"
        String previous = System.getProperty("smallrye.config.profile");
        System.setProperty("smallrye.config.profile", "dev");

        try {
            // the interceptor under test – initialise it with the active profile
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));

            // mock the interceptor context
            ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

            // a profile‑specific ConfigValue that the context will return
            ConfigValue profileValue = ConfigValue.builder()
                    .withName("%dev.my.prop")
                    .withValue("profileValue")
                    .withRawValue("profileValue")
                    .build();

            // a default ConfigValue that would be returned if the profile value is absent
            ConfigValue defaultValue = ConfigValue.builder()
                    .withName("my.prop")
                    .withValue("defaultValue")
                    .withRawValue("defaultValue")
                    .build();

            // configure the mock: first try the profile‑specific name, then the plain name
            Mockito.when(ctx.proceed("%dev.my.prop")).thenReturn(profileValue);
            Mockito.when(ctx.proceed("my.prop")).thenReturn(defaultValue);

            // invoke the method under test
            ConfigValue result = interceptor.getValue(ctx, "my.prop");

            // the interceptor should have returned the profile‑specific value
            assertNotNull(result);
            assertThat(result.getValue(), is("profileValue"));
            // the name exposed to callers must be the original (non‑profile) name
            assertThat(result.getName(), is("my.prop"));
            // verify that the interceptor asked the context for the profile‑specific key
            Mockito.verify(ctx).proceed("%dev.my.prop");
        } finally {
            // restore the original system property (or clear it)
            if (previous != null) {
                System.setProperty("smallrye.config.profile", previous);
            } else {
                System.clearProperty("smallrye.config.profile");
            }
        }
    }
}
