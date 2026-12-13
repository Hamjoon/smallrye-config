package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedParameterizedType;

/**
 * Tests for {@link ConfigMappingInterface#typeOfParameter(AnnotatedType, int)}.
 */
public class ConfigMappingInterface_typeOfParameter_14_SBTest {

    @Test
    public void testTypeOfParameter() {
        // --------------------------------------------------------------------
        // 1. Non‑parameterized type: the method must return the original type.
        // --------------------------------------------------------------------
        AnnotatedType simpleType = Mockito.mock(AnnotatedType.class);
        AnnotatedType resultSimple = ConfigMappingInterface.typeOfParameter(simpleType, 0);
        assertSame("When the supplied type is not an AnnotatedParameterizedType the original type must be returned",
                simpleType, resultSimple);

        // --------------------------------------------------------------------
        // 2. Parameterized type: the method must return the indexed actual type argument.
        // --------------------------------------------------------------------
        AnnotatedParameterizedType paramType = Mockito.mock(AnnotatedParameterizedType.class);
        AnnotatedType arg0 = Mockito.mock(AnnotatedType.class);
        AnnotatedType arg1 = Mockito.mock(AnnotatedType.class);
        // Simulate a parameterized type with two actual type arguments.
        Mockito.when(paramType.getAnnotatedActualTypeArguments())
               .thenReturn(new AnnotatedType[] { arg0, arg1 });

        // Index 0 should yield the first argument.
        AnnotatedType result0 = ConfigMappingInterface.typeOfParameter(paramType, 0);
        assertSame("Index 0 should return the first actual type argument", arg0, result0);

        // Index 1 should yield the second argument.
        AnnotatedType result1 = ConfigMappingInterface.typeOfParameter(paramType, 1);
        assertSame("Index 1 should return the second actual type argument", arg1, result1);
    }
}
