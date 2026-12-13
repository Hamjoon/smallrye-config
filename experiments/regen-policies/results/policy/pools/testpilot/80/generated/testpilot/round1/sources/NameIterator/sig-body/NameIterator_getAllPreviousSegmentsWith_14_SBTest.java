package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#getAllPreviousSegmentsWith(String)}.
 */
public class NameIterator_getAllPreviousSegmentsWith_14_SBTest {

    @Test
    public void testGetAllPreviousSegmentsWith() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – the iterator reports no previous segment (position == -1)
        // -----------------------------------------------------------------
        NameIterator iteratorNoPrev = new NameIterator("any.name");
        // force the internal position to -1
        setPrivateField(iteratorNoPrev, "position", -1);
        String suffix = "suffixValue";
        assertEquals("When position is -1 the suffix should be returned unchanged",
                suffix,
                iteratorNoPrev.getAllPreviousSegmentsWith(suffix));

        // -----------------------------------------------------------------
        // Scenario 2 – there is a previous segment (position >= 0)
        // -----------------------------------------------------------------
        // name = "my.prop.name"
        NameIterator iteratorPrev = new NameIterator("my.prop.name");
        // we want the method to cut the name at the first dot (index 2)
        // i.e. name.substring(0, 2) == "my"
        setPrivateField(iteratorPrev, "position", 2);
        String expected = "my." + suffix;
        assertEquals("When position >= 0 the method should return the prefix up to the position "
                        + "followed by a dot and the supplied suffix",
                expected,
                iteratorPrev.getAllPreviousSegmentsWith(suffix));
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
