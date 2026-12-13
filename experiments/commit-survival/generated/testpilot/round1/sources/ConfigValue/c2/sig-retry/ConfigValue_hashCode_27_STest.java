package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_hashCode_27_STest {

    private ConfigValue buildConfigValue(String name,
                                         String value,
                                         String rawValue,
                                         String sourceName,
                                         int sourceOrdinal,
                                         String profile) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(rawValue)
                .withSourceName(sourceName)
                .withSourceOrdinal(sourceOrdinal)
                .withProfile(profile)
                .build();
    }

    @Test
    public void testHashCode() {
        // two identical ConfigValue instances
        ConfigValue cv1 = buildConfigValue(
                "my.prop",          // name
                "value1",           // value
                "rawValue1",        // rawValue
                "sourceA",          // sourceName
                100,                // sourceOrdinal
                "dev"               // profile
        );

        ConfigValue cv2 = buildConfigValue(
                "my.prop",
                "value1",
                "rawValue1",
                "sourceA",
                100,
                "dev"
        );

        // a different ConfigValue instance (different name)
        ConfigValue cv3 = buildConfigValue(
                "other.prop",
                "value1",
                "rawValue1",
                "sourceA",
                100,
                "dev"
        );

        // hashCode must be consistent
        int h1 = cv1.hashCode();
        assertEquals(h1, cv1.hashCode());

        // equal objects must have the same hashCode
        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // objects that are not equal should (very likely) have different hashCodes
        assertNotEquals(cv1, cv3);
        assertNotEquals(cv1.hashCode(), cv3.hashCode());
    }
}
