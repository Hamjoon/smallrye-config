package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Create the interceptor instance with an empty profile list
        List<String> emptyProfiles = Collections.emptyList();
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(emptyProfiles);

        // Force the internal 'profiles' list to be empty so the simple branch is exercised
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, Collections.emptyList());

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Prepare a ConfigValue that the mocked context will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.proceed("my.test.property")).thenReturn(expectedValue);

        // Invoke the method under test
        ConfigValue actual = interceptor.getValue(context, "my.test.property");

        // Verify that the interceptor delegated to the context and returned the same ConfigValue
        assertSame("Interceptor should return the value provided by the context", expectedValue, actual);
        Mockito.verify(context, Mockito.times(1)).proceed("my.test.property");
    }
}
