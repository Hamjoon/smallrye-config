package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testConstructObject() {
        // -----------------------------------------------------------------
        // 1️⃣ Build a minimal Config containing the property required by the
        //    mapping interface (my.name=Test)
        // -----------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.name", "Test");
            }

            @Override
            public String getValue(String key) {
                return "my.name".equals(key) ? "Test" : null;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton("my.name");
            }
        };

        Config config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // -----------------------------------------------------------------
        // 2️⃣ Create the ConfigMappingContext that will be used for the test
        // -----------------------------------------------------------------
        ConfigMappingContext context = new ConfigMappingContext(config);

        // -----------------------------------------------------------------
        // 3️⃣ Invoke the method under test – constructObject(String)
        // -----------------------------------------------------------------
        ConfigMappingContext.ObjectCreator<MyConfig> creator = context.constructObject("my");

        // -----------------------------------------------------------------
        // 4️⃣ Verify the returned ObjectCreator is not null and can create the
        //    expected mapping instance
        // -----------------------------------------------------------------
        assertNotNull("ObjectCreator must not be null", creator);
        MyConfig mapped = creator.get();
        assertNotNull("Mapped configuration instance must not be null", mapped);
        assertEquals("The mapped value must match the supplied config", "Test", mapped.name());
    }
}
