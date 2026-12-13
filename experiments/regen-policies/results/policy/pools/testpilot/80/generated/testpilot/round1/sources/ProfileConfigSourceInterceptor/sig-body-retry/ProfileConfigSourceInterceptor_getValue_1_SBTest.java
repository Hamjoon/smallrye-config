package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ------------------------------------------------------------
        // Arrange – create an interceptor with a non‑empty profile list
        // ------------------------------------------------------------
        List<String> profiles = Collections.singletonList("test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        // Spy the interceptor so we can stub the private getProfileValue method
        ProfileConfigSourceInterceptor spy = Mockito.spy(interceptor);

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Capture the name that the interceptor normalises (activeName)
        ArgumentCaptor<String> normalisedNameCaptor = ArgumentCaptor.forClass(String.class);

        // -----------------------------------------------------------------
        // Stub getProfileValue – it should be called with the normalised name
        // and return a ConfigValue that carries that name.
        // -----------------------------------------------------------------
        Mockito.doAnswer(invocation -> {
            // arguments: (ConfigSourceInterceptorContext, String)
            String normalised = invocation.getArgument(1);
            // Build a ConfigValue that contains the normalised name
            return ConfigValue.builder()
                    .withName(normalised)
                    .withValue("profileValue")
                    // source name is optional for this test; omit if builder lacks the method
                    .withSourceOrdinal(200)          // give it a high ordinal
                    .build();
        }).when(spy).getProfileValue(Mockito.eq(context), Mockito.anyString());

        // ------------------------------------------------------------
        // Stub context.proceed – for the normalised name we return null
        // (simulating that no original value exists for that key)
        // ------------------------------------------------------------
        Mockito.when(context.proceed(Mockito.anyString())).thenReturn(null);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        String originalKey = "my.prop";
        ConfigValue result = spy.getValue(context, originalKey);

        // ------------------------------------------------------------
        // Assert – the interceptor should have called getProfileValue with
        // the normalised name, and the returned ConfigValue must have that
        // normalised name and the profile value.
        // ------------------------------------------------------------
        // Verify that getProfileValue was called exactly once with the
        // expected context and capture the normalised name.
        Mockito.verify(spy, Mockito.times(1))
                .getProfileValue(Mockito.eq(context), normalisedNameCaptor.capture());

        String normalisedName = normalisedNameCaptor.getValue();
        assertNotNull("Normalised name must not be null", normalisedName);
        // The normalised name is the original name plus the profile suffix.
        // The exact format is implementation‑specific; we only assert that it
        // contains the original key and the profile string.
        assertThat(normalisedName, both(containsString(originalKey)).and(containsString("test")));

        // The result must be the profile ConfigValue, with its name replaced
        // by the normalised name (the interceptor does .withName(normalised)).
        assertNotNull("Result must not be null", result);
        assertEquals("Result name must be the normalised name", normalisedName, result.getName());
        assertEquals("Result value must be the profile value", "profileValue", result.getValue());

        // Verify that context.proceed was called with the normalised name
        Mockito.verify(context, Mockito.times(1)).proceed(normalisedName);
    }
}
