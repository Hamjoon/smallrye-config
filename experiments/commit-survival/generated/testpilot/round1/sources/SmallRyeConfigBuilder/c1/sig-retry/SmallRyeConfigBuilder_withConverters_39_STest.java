package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverters_39_STest {

    // Simple POJO used for conversion testing
    static class MyType {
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

    @Test
    public void testWithConverters() {
        // Arrange: create a builder and a simple converter for MyType
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Converter<MyType> myTypeConverter = (String s) -> new MyType(s);
        // Act: register the converter via withConverters and build the config
        SmallRyeConfig config = builder
                .withConverters(new Converter<?>[]{myTypeConverter})
                .build();

        // Assert: the converter should be present in the resulting config
        Optional<Converter<MyType>> opt = config.getConverter(MyType.class);
        assertTrue("Converter for MyType should be present", opt.isPresent());

        // Verify that the converter actually works
        MyType expected = new MyType("hello");
        MyType actual = opt.get().convert("hello");
        assertEquals("Converted value should match expected", expected, actual);

        // Also verify that a converter for an unrelated type is not present
        Optional<Converter<Integer>> intOpt = config.getConverter(Integer.class);
        assertFalse("Converter for Integer should not be present", intOpt.isPresent());
    }
}
