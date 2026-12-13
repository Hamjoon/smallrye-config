package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#proceed(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_STest {

    @Test
    public void testProceed() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ConfigValue that will be returned by a mock interceptor
        // -----------------------------------------------------------------
        ConfigValue interceptedValue = Mockito.mock(ConfigValue.class);
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(interceptor.getValue(eq("my.key"), Mockito.any(ConfigSourceInterceptorContext.class)))
                .thenReturn(interceptedValue);

        // -----------------------------------------------------------------
        // 2. Prepare a ConfigSource (not used by the interceptor but required by the context)
        // -----------------------------------------------------------------
        ConfigSource configSource = Mockito.mock(ConfigSource.class);
        // The config source would normally return a String; we don't need it for this test
        Mockito.when(configSource.getValue("my.key")).thenReturn("unused");

        // -----------------------------------------------------------------
        // 3. Instantiate SmallRyeConfigSourceInterceptorContext via reflection
        //    and inject the interceptor list, index and config source.
        // -----------------------------------------------------------------
        Constructor<SmallRyeConfigSourceInterceptorContext> ctor =
                SmallRyeConfigSourceInterceptorContext.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SmallRyeConfigSourceInterceptorContext ctx = ctor.newInstance();

        // The internal fields are named "interceptors", "index" and "configSource"
        // (this matches the current SmallRye implementation).  We set them via reflection.
        Field interceptorsField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        List<ConfigSourceInterceptor> interceptors = Collections.singletonList(interceptor);
        interceptorsField.set(ctx, interceptors);

        Field indexField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("index");
        indexField.setAccessible(true);
        indexField.setInt(ctx, 0); // start at the first interceptor

        Field configSourceField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("configSource");
        configSourceField.setAccessible(true);
        configSourceField.set(ctx, configSource);

        // -----------------------------------------------------------------
        // 4. Call proceed and verify that the interceptor's value is returned
        // -----------------------------------------------------------------
        ConfigValue result = ctx.proceed("my.key");
        assertThat("The value returned by proceed should be the one supplied by the interceptor",
                result, is(sameInstance(interceptedValue)));

        // -----------------------------------------------------------------
        // 5. Verify that the interceptor was invoked exactly once with the correct arguments
        // -----------------------------------------------------------------
        Mockito.verify(interceptor, Mockito.times(1))
                .getValue(eq("my.key"), Mockito.any(ConfigSourceInterceptorContext.class));
    }
}
