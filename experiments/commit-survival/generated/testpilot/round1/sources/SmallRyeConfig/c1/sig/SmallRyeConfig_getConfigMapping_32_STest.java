package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_STest {

    // Simple config‑mapping interface – no @ConfigMapping annotation is required
    // because we will supply the prefix explicitly in the test.
    public interface MyConfig {
        String foo();   // maps to <prefix>.foo
        int bar();      // maps to <prefix>.bar
    }

    @Test
    public void testGetConfigMapping() {
        // --------------------------------------------------------------------
        // 1️⃣  Prepare a configuration source with known values
        // --------------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.foo", "hello");
        values.put("my.bar", "42");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(values, "test-source"))
                .build();

        // --------------------------------------------------------------------
        // 2️⃣  Retrieve a mapping for the interface using the supplied prefix
        // --------------------------------------------------------------------
        MyConfig mapping = config.getConfigMapping(MyConfig.class, "my");

        // --------------------------------------------------------------------
        // 3️⃣  Verify that the mapping correctly reflects the underlying data
        // --------------------------------------------------------------------
        assertNotNull("Mapping must not be null", mapping);
        assertEquals("hello", mapping.foo());
        assertEquals(42, mapping.bar());
    }
}
