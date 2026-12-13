package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.function.Function;

public class RelocateConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mapping: old.prop -> new.prop, everything else stays unchanged
        Function<String, String> mapping = name -> name.equals("old.prop") ? "new.prop" : name;

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ConfigValue for the relocated name (ordinal 200)
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(relocatedValue.getSourceOrdinal()).thenReturn(200);
        Mockito.when(relocatedValue.getName()).thenReturn("new.prop");
        Mockito.when(relocatedValue.getValue()).thenReturn("relocated");

        // ConfigValue for the original name (ordinal 300 – higher)
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        Mockito.when(originalValue.getSourceOrdinal()).thenReturn(300);
        Mockito.when(originalValue.getName()).thenReturn("old.prop");
        Mockito.when(originalValue.getValue()).thenReturn("original");

        // ConfigValue for a name that is not relocated (ordinal 150)
        ConfigValue sameValue = Mockito.mock(ConfigValue.class);
        Mockito.when(sameValue.getSourceOrdinal()).thenReturn(150);
        Mockito.when(sameValue.getName()).thenReturn("same.prop");
        Mockito.when(sameValue.getValue()).thenReturn("same");

        // Mock context behavior
        Mockito.when(context.proceed("new.prop")).thenReturn(relocatedValue);
        Mockito.when(context.proceed("old.prop")).thenReturn(originalValue);
        Mockito.when(context.proceed("same.prop")).thenReturn(sameValue);

        // ----- Act -----------------------------------------------------------
        // 1. Property that is relocated and has a higher‑ordinal original value
        ConfigValue resultRelocated = interceptor.getValue(context, "old.prop");

        // 2. Property that maps to itself (no relocation)
        ConfigValue resultSame = interceptor.getValue(context, "same.prop");

        // ----- Assert --------------------------------------------------------
        // For the relocated property the interceptor must return the value
        // with the higher ordinal (originalValue, ordinal 300)
        assertThat(resultRelocated, is(sameInstance(originalValue)));
        assertThat(resultRelocated.getValue(), is("original"));
        assertThat(resultRelocated.getSourceOrdinal(), is(300));

        // For the non‑relocated property the interceptor should return the
        // value obtained from the single proceed call (sameValue)
        assertThat(resultSame, is(sameInstance(sameValue)));
        assertThat(resultSame.getValue(), is("same"));
        assertThat(resultSame.getSourceOrdinal(), is(150));
    }
}
