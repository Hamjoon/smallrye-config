package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverter_41_SBTest {

    // Simple type used for conversion tests
    static final class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType myType = (MyType) o;
            return value.equals(myType.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyType{" + "value='" + value + '\'' + '}';
        }
    }

    // Low‑priority converter – should be ignored when a higher‑priority one is present
    static final class LowPriorityConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType("low");
        }
    }

    // High‑priority converter – should win
    static final class HighPriorityConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType("high");
        }
    }

    // Minimal ConfigSource that supplies a single property
    static final class SinglePropertyConfigSource implements ConfigSource {
        private final Map<String, String> props;

        SinglePropertyConfigSource(String key, String value) {
            this.props = Collections.singletonMap(key, value);
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return "single-property";
        }
    }

    @Test
    public void testWithConverter() {
        // Arrange – a config source with a dummy value for the key we will read
        ConfigSource source = new SinglePropertyConfigSource("my.prop", "ignored");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addConfigSource(source);

        // Act – register two converters for the same type with different priorities
        SmallRyeConfigBuilder returned = builder
                .withConverter(MyType.class, 100, new LowPriorityConverter())
                .withConverter(MyType.class, 200, new HighPriorityConverter());

        // Verify that the builder returns itself (fluent API)
        assertSame("withConverter should return the same builder instance", builder, returned);

        SmallRyeConfig config = builder.build();

        // Retrieve the value as MyType – the high‑priority converter must be used
        MyType result = config.getValue("my.prop", MyType.class);

        // Assert – the result must be produced by the high‑priority converter
        assertEquals("Converter with higher priority should be selected", new MyType("high"), result);
    }
}
