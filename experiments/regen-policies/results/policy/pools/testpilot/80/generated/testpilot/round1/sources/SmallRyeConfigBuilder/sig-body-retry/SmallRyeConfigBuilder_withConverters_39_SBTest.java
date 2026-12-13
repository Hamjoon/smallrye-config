package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverters_39_SBTest {

    @Test
    public void testWithConverters() {
        // ----- arrange -------------------------------------------------------
        // a simple custom type
        class MyType {
            final String value;
            MyType(String v) { this.value = v; }
        }

        // a converter for the custom type
        class MyTypeConverter implements Converter<MyType> {
            @Override
            public MyType convert(String value) {
                return new MyType(value);
            }
        }

        MyTypeConverter converter = new MyTypeConverter();

        // ----- act -----------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // register the custom converter via withConverters(...)
        builder.withConverters(new Converter<?>[] { converter });
        SmallRyeConfig config = builder.build();

        // ----- assert --------------------------------------------------------
        // the converter should be available from the built config
        Converter<MyType> retrieved = config.getConverter(MyType.class);
        assertNotNull("Converter should have been registered", retrieved);
        assertSame("The same converter instance should be returned", converter, retrieved);

        // conversion itself should work as expected
        MyType result = retrieved.convert("test-value");
        assertNotNull("Conversion result must not be null", result);
        assertEquals("Converted value must match input", "test-value", result.value);
    }
}
