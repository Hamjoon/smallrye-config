package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;   // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_42_STest {

    // a simple custom type for which we will register a converter
    static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType other = (MyType) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @Test
    public void testGetConverter() {
        // Build a SmallRyeConfig that includes the default converters and a custom one for MyType
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredConverters()
                .withConverter(MyType.class, (Converter<MyType>) s -> new MyType(s))
                .build();

        // 1. Built‑in converter: Integer
        Optional<Converter<Integer>> intConvOpt = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConvOpt.isPresent());
        Integer intValue = intConvOpt.get().convert("42");
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Custom converter: MyType
        Optional<Converter<MyType>> myTypeConvOpt = config.getConverter(MyType.class);
        assertTrue("Custom MyType converter should be present", myTypeConvOpt.isPresent());
        MyType myValue = myTypeConvOpt.get().convert("hello");
        assertEquals(new MyType("hello"), myValue);

        // 3. No converter registered for an unrelated type (e.g., java.net.URI)
        Optional<Converter<java.net.URI>> uriConvOpt = config.getConverter(java.net.URI.class);
        assertFalse("URI converter should not be present", uriConvOpt.isPresent());
    }
}
