package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class)}.
 */
public class SmallRyeConfig_getConfigMapping_31_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @ConfigProperties(prefix = "my")
    public static class MyProps {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @ConfigMapping // no prefix -> empty prefix
    public interface NoPrefixConfig {
        String foo();
    }

    @Test
    public void testGetConfigMapping() {
        // Build a SmallRyeConfig with a simple in‑memory ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.name", "John");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return "my.name".equals(propertyName) ? "John" : null;
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 275;
                    }
                })
                .addConfigSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("foo", "bar");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return "foo".equals(propertyName) ? "bar" : null;
                    }

                    @Override
                    public String getName() {
                        return "test-source-2";
                    }

                    @Override
                    public int getOrdinal() {
                        return 275;
                    }
                })
                .build();

        // 1. Interface annotated with @ConfigMapping and a prefix
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping for MyConfig should not be null", myConfig);
        assertEquals("John", myConfig.name());

        // 2. Class annotated with @ConfigProperties and the same prefix
        MyProps myProps = config.getConfigMapping(MyProps.class);
        assertNotNull("Mapping for MyProps should not be null", myProps);
        assertEquals("John", myProps.getName());

        // 3. Interface annotated with @ConfigMapping but without a prefix (empty prefix)
        NoPrefixConfig noPrefixConfig = config.getConfigMapping(NoPrefixConfig.class);
        assertNotNull("Mapping for NoPrefixConfig should not be null", noPrefixConfig);
        assertEquals("bar", noPrefixConfig.foo());
    }
}
