package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import org.mockito.Mockito;
import java.lang.reflect.Constructor;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_SUTest {

    @Test
    public void testProceed() throws Exception {
        // Mock a ConfigSource that returns a ConfigValue for a known property name
        ConfigSource configSource = Mockito.mock(ConfigSource.class);
        ConfigValue expected = new ConfigValueImpl("my.prop", "original", "mySource", 100, null);
        Mockito.when(configSource.getValue("my.prop")).thenReturn(expected);
        Mockito.when(configSource.getName()).thenReturn("mySource");
        Mockito.when(configSource.getOrdinal()).thenReturn(100);

        // No interceptors in the chain – we want to test the bare proceed logic
        List<ConfigSourceInterceptor> interceptors = Collections.emptyList();

        // SmallRyeConfigSourceInterceptorContext has a package‑private constructor;
        // use reflection to instantiate it for the test.
        Constructor<SmallRyeConfigSourceInterceptorContext> ctor =
                SmallRyeConfigSourceInterceptorContext.class.getDeclaredConstructor(List.class, int.class, ConfigSource.class);
        ctor.setAccessible(true);
        SmallRyeConfigSourceInterceptorContext ctx = ctor.newInstance(interceptors, 0, configSource);

        // 1️⃣ When the property exists, proceed should return the ConfigValue from the ConfigSource unchanged.
        ConfigValue result = ctx.proceed("my.prop");
        assertSame("Proceed should return the ConfigValue supplied by the ConfigSource", expected, result);

        // 2️⃣ When the property does not exist, proceed should return null.
        ConfigValue missing = ctx.proceed("missing");
        assertNull("Proceed should return null for an unknown property name", missing);
    }
}
