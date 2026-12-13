package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapPropertySource;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;

import static org.junit.Assert.*;

public class SmallRyeConfigSourceInterceptorContext_restart_2_STest {

    @Test
    public void testRestart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a minimal SmallRyeConfig containing a single property
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapPropertySource("test-source",
                        Collections.singletonMap("my.prop", "myValue")))
                .build();

        // -----------------------------------------------------------------
        // 2. Create an empty interceptor chain – the context does not need any
        //    real interceptors for this test
        // -----------------------------------------------------------------
        ConfigSourceInterceptor[] emptyChain = new ConfigSourceInterceptor[0];

        // -----------------------------------------------------------------
        // 3. Use reflection to instantiate the package‑private constructor of
        //    SmallRyeConfigSourceInterceptorContext:
        //       SmallRyeConfigSourceInterceptorContext(SmallRyeConfig config,
        //                                            ConfigSourceInterceptor[] interceptors,
        //                                            int index)
        // -----------------------------------------------------------------
        Constructor<SmallRyeConfigSourceInterceptorContext> ctor =
                SmallRyeConfigSourceInterceptorContext.class
                        .getDeclaredConstructor(SmallRyeConfig.class,
                                                ConfigSourceInterceptor[].class,
                                                int.class);
        ctor.setAccessible(true);
        SmallRyeConfigSourceInterceptorContext ctx =
                ctor.newInstance(config, emptyChain, 0);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        ConfigValue result = ctx.restart("my.prop");

        // -----------------------------------------------------------------
        // 5. Verify that the returned ConfigValue reflects the property we
        //    defined in the configuration source
        // -----------------------------------------------------------------
        assertNotNull("restart should return a non‑null ConfigValue", result);
        assertEquals("ConfigValue name must match the requested property name",
                "my.prop", result.getName());
        assertEquals("ConfigValue value must match the value from the source",
                "myValue", result.getValue());
    }
}
