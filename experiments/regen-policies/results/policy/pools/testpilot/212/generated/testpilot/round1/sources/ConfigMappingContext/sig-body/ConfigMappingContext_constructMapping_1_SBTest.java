package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructMapping_1_SBTest {

    // Simple mapping interface – no annotation, prefix supplied at call time
    public interface MyConfig extends ConfigMapping {
        String name();
    }

    @Test
    public void testConstructMapping() {
        // 1. Prepare a config source containing the expected property
        Map<String, String> values = Collections.singletonMap("my.prefix.name", "hello");
        MapConfigSource source = new MapConfigSource("test-source", values);

        // 2. Build a SmallRyeConfig that knows about the mapping interface
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class);
        SmallRyeConfig config = builder.build();

        // 3. Create a fresh problems list and the ConfigMappingContext under test
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        ConfigMappingContext context = new ConfigMappingContext(config, problems);

        // 4. Invoke the method under test
        MyConfig mapping = context.constructMapping(MyConfig.class, "my.prefix");

        // 5. Verify the mapping instance is created and returns the correct value
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.name());

        // 6. No validation problems should have been recorded
        assertTrue("Problems list should be empty", problems.isEmpty());
    }
}
