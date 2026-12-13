package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfileValue_2_STest {

    @Test
    public void testGetProfileValue() {
        // Arrange – a mock interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Two dummy ConfigValue instances – one for the profile‑specific key, one for the fallback
        ConfigValue profileValue = Mockito.mock(ConfigValue.class);
        ConfigValue fallbackValue = Mockito.mock(ConfigValue.class);

        // The profile we want to test with
        String profile = "dev";
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profile);

        // The normalized property name we will query
        String normalizedName = "my.prop";

        // The name that the interceptor will look for when the profile is active
        String profileSpecificName = normalizedName + "%" + profile;

        // -----------------------------------------------------------------
        // 1) Profile‑specific value is present – it should be returned
        // -----------------------------------------------------------------
        Mockito.when(context.proceed(profileSpecificName)).thenReturn(profileValue);
        // (the fallback should never be consulted in this case)
        Mockito.when(context.proceed(normalizedName)).thenReturn(fallbackValue);

        ConfigValue result = interceptor.getValue(context, normalizedName);
        assertSame("When a profile‑specific value exists it must be returned", profileValue, result);
        Mockito.verify(context).proceed(profileSpecificName);
        Mockito.verify(context, Mockito.never()).proceed(normalizedName);

        // Reset interactions for the next scenario
        Mockito.reset(context);

        // -----------------------------------------------------------------
        // 2) No profile‑specific value – the interceptor must fall back
        // -----------------------------------------------------------------
        Mockito.when(context.proceed(profileSpecificName)).thenReturn(null);
        Mockito.when(context.proceed(normalizedName)).thenReturn(fallbackValue);

        ConfigValue fallbackResult = interceptor.getValue(context, normalizedName);
        assertSame("When no profile‑specific value exists the fallback must be returned",
                fallbackValue, fallbackResult);
        Mockito.verify(context).proceed(profileSpecificName);
        Mockito.verify(context).proceed(normalizedName);
    }
}
