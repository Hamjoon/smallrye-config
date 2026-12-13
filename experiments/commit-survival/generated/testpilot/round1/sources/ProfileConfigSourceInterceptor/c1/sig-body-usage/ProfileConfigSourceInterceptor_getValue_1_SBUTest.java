package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Arrange ------------------------------------------------------------
        // Interceptor with a non‑empty profile list
        ProfileConfigSourceInterceptor interceptor =
                Mockito.spy(new ProfileConfigSourceInterceptor(new String[]{"dev"}));

        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the profile value returned by getProfileValue()
        ConfigValue profileValue = Mockito.mock(ConfigValue.class);
        Mockito.when(profileValue.getSourceOrdinal()).thenReturn(250);
        // withName should return the same mock (simplify)
        Mockito.when(profileValue.withName(Mockito.anyString())).thenReturn(profileValue);

        // Mock the original value that would be returned by the underlying config source
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        Mockito.when(originalValue.getSourceOrdinal()).thenReturn(500); // higher ordinal than profile

        // The context should return the original value for any name it is asked to proceed with
        Mockito.when(context.proceed(Mockito.anyString())).thenReturn(originalValue);

        // Stub the private getProfileValue(...) method to return our mocked profile value
        Mockito.doReturn(profileValue).when(interceptor).getProfileValue(Mockito.eq(context), Mockito.anyString());

        // Act ----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert -------------------------------------------------------------
        // The result should be the original value because its ordinal is higher
        assertSame("When original value has higher ordinal it must be returned", originalValue, result);

        // Verify that the interceptor asked for the profile value using a normalized name
        ArgumentCaptor<String> normalizedNameCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(interceptor).getProfileValue(Mockito.eq(context), normalizedNameCaptor.capture());
        String normalizedName = normalizedNameCaptor.getValue();
        assertNotNull("Normalized name should not be null", normalizedName);
        // The normalized name must be different from the original name (profile suffix added)
        assertThat(normalizedName, not(equalTo("my.prop")));

        // Verify that the context proceeded with the same normalized name
        Mockito.verify(context).proceed(normalizedName);
    }
}
