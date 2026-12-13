package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // a non‑empty profile list forces the interceptor to go through the profiling logic
        ProfileConfigSourceInterceptor interceptor = Mockito.spy(
                new ProfileConfigSourceInterceptor(Collections.singletonList("dev")));

        // the name that the interceptor will try to resolve after profile normalisation
        final String normalizedName = "my.prop%dev";

        // stub the name normalisation logic so we know exactly what will be used
        Mockito.doReturn(normalizedName)
                .when(interceptor)
                .activeName(Mockito.anyString(), Mockito.anyList());

        // create a ConfigValue that represents the value coming from the profile source
        ConfigValue profileValue = ConfigValue.builder()
                .withName("original")
                .withValue("profile‑value")
                .withConfigSourceName("profile-source")
                .withConfigSourceOrdinal(200)
                .build();

        // make the interceptor return the above profile value when it looks it up
        Mockito.doReturn(profileValue)
                .when(interceptor)
                .getProfileValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq(normalizedName));

        // mock the interceptor context – the original (non‑profile) value is absent (null)
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.proceed(normalizedName)).thenReturn(null);

        // ----- act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // ----- assert --------------------------------------------------------
        // the result must be the profile value with its name replaced by the normalized name
        assertNotNull("Result must not be null", result);
        assertEquals("The name must be the normalized one", normalizedName, result.getName());
        assertEquals("The value must be taken from the profile source", "profile‑value", result.getValue());
        assertEquals("The source name must be preserved", "profile-source", result.getSourceName());
        assertEquals("The source ordinal must be preserved", 200, result.getSourceOrdinal());

        // verify that the interceptor never fell back to the original name
        Mockito.verify(context, Mockito.never()).proceed("my.prop");
    }
}
