package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ProfileConfigSourceInterceptor_getProfileValue_2_SBTest {

    @Test
    public void testGetProfileValue() {
        // Arrange – profiles that the interceptor will iterate over
        List<String> profiles = Arrays.asList("dev", "test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // Normalised property name used in the call
        String normalizeName = "my.prop";

        // Expected prefixed name for the first profile ("dev")
        String devPrefixedName = "%dev." + normalizeName;
        String testPrefixedName = "%test." + normalizeName;

        // Mock ConfigValue that will be returned for the first profile
        ConfigValue devValue = mock(ConfigValue.class);
        // The interceptor adds the profile to the ConfigValue via withProfile(...)
        when(devValue.withProfile("dev")).thenReturn(devValue);

        // Configure the mock context:
        // – return devValue for the first profile,
        // – return null for the second profile (as the interceptor will still call it)
        when(context.proceed(devPrefixedName)).thenReturn(devValue);
        when(context.proceed(testPrefixedName)).thenReturn(null);

        // Act – invoke the method under test
        ConfigValue result = interceptor.getProfileValue(context, normalizeName);

        // Assert – the result should be the ConfigValue returned from withProfile(...)
        assertSame("The returned ConfigValue should be the one produced by withProfile()", devValue, result);

        // Verify that the context was asked for the correct prefixed names.
        // The interceptor iterates over all profiles, so both calls should have happened.
        verify(context, times(1)).proceed(devPrefixedName);
        verify(context, times(1)).proceed(testPrefixedName);
        verifyNoMoreInteractions(context);
    }
}
