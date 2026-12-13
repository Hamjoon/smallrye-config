package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_40_STest {

    @Test
    public void testGetConverter() {
        // Build a config with the default discovered converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredConverters()
                .build();

        // 1. Verify that a built‑in converter (Integer) is present and works
        Optional<Converter<Integer>> intConvOpt = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConvOpt.isPresent());
        Converter<Integer> intConv = intConvOpt.get();
        assertEquals(Integer.valueOf(123), intConv.convert("123"));

        // 2. Verify that a built‑in converter (Boolean) is present and works
        Optional<Converter<Boolean>> boolConvOpt = config.getConverter(Boolean.class);
        assertTrue("Boolean converter should be present", boolConvOpt.isPresent());
        Converter<Boolean> boolConv = boolConvOpt.get();
        assertEquals(Boolean.TRUE, boolConv.convert("true"));

        // 3. Verify that a type without a registered converter returns empty
        class Dummy {}
        Optional<Converter<Dummy>> dummyConvOpt = config.getConverter(Dummy.class);
        assertFalse("Dummy converter should not be present", dummyConvOpt.isPresent());
    }
}
