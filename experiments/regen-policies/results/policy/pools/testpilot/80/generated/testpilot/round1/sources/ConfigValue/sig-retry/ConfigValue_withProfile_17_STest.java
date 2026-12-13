package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withProfile_17_STest {

    @Test
    public void testWithProfile() {
        // original ConfigValue with a non‑null profile created via the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("myValue")         // value
                .withRawValue("myRaw")        // rawValue
                .withSourceName("mySource")   // sourceName
                .withSourceOrdinal(100)       // sourceOrdinal
                .withProfile("default")       // profile
                .build();

        // invoke withProfile with a new profile string
        ConfigValue withNewProfile = original.withProfile("test");

        // original must stay unchanged
        assertEquals("default", original.getProfile());

        // the returned instance must contain the new profile
        assertEquals("test", withNewProfile.getProfile());

        // all other attributes must be identical to the original
        assertEquals(original.getName(), withNewProfile.getName());
        assertEquals(original.getValue(), withNewProfile.getValue());
        assertEquals(original.getRawValue(), withNewProfile.getRawValue());
        assertEquals(original.getSourceName(), withNewProfile.getSourceName());
        assertEquals(original.getSourceOrdinal(), withNewProfile.getSourceOrdinal());

        // the method must return a new instance, not the same object
        assertNotSame(original, withNewProfile);

        // also verify that passing null clears the profile
        ConfigValue withNullProfile = original.withProfile(null);
        assertNull(withNullProfile.getProfile());

        // other fields must still match the original
        assertEquals(original.getName(), withNullProfile.getName());
        assertEquals(original.getValue(), withNullProfile.getValue());
        assertEquals(original.getRawValue(), withNullProfile.getRawValue());
        assertEquals(original.getSourceName(), withNullProfile.getSourceName());
        assertEquals(original.getSourceOrdinal(), withNullProfile.getSourceOrdinal());
    }
}
