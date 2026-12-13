package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_getProfileValue_2_SBTest {

    @Test
    public void testGetProfileValue() throws Exception {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        String normalizeName = "my.prop";

        // Prepare a real ConfigValue that will be returned for the second profile
        ConfigValue baseValue = ConfigValue.builder()
                .withName("%test." + normalizeName)
                .withValue("theValue")
                .withSourceName("testSource")
                .withSourceOrdinal(100)
                .build();

        // Define the profiles the interceptor should iterate over
        List<String> profiles = Arrays.asList("dev", "test");

        // Mock the behaviour of context.proceed(...)
        Mockito.when(context.proceed("%dev." + normalizeName)).thenReturn(null);
        Mockito.when(context.proceed("%test." + normalizeName)).thenReturn(baseValue);

        // Create the interceptor and inject the profiles list via reflection
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, profiles);

        // Act
        ConfigValue result = interceptor.getProfileValue(context, normalizeName);

        // Assert
        assertNotNull("Result should not be null when a profile matches", result);
        assertThat(result.getValue(), is("theValue"));
        assertThat(result.getProfile(), is("test"));
        // Verify that proceed was called for both profiles in order
        Mockito.verify(context).proceed("%dev." + normalizeName);
        Mockito.verify(context).proceed("%test." + normalizeName);
    }
}
