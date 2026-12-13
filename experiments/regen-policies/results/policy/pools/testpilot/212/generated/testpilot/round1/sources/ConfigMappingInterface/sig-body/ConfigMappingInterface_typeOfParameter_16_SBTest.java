package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedParameterizedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_typeOfParameter_16_SBTest {

    @Test
    public void testTypeOfParameter() {
        // ----- Parameterized type case -----
        // Mock a parameterized type with two actual type arguments
        AnnotatedParameterizedType paramType = Mockito.mock(AnnotatedParameterizedType.class);
        AnnotatedType arg0 = Mockito.mock(AnnotatedType.class);
        AnnotatedType arg1 = Mockito.mock(AnnotatedType.class);
        Mockito.when(paramType.getAnnotatedActualTypeArguments())
               .thenReturn(new AnnotatedType[] { arg0, arg1 });

        // Verify that the correct argument is returned for each index
        assertSame("Index 0 should return the first actual type argument",
                   arg0,
                   ConfigMappingInterface.typeOfParameter(paramType, 0));
        assertSame("Index 1 should return the second actual type argument",
                   arg1,
                   ConfigMappingInterface.typeOfParameter(paramType, 1));

        // ----- Non‑parameterized type case -----
        // Mock a plain AnnotatedType (not an AnnotatedParameterizedType)
        AnnotatedType simpleType = Mockito.mock(AnnotatedType.class);
        // The method should return the same instance when the type is not parameterized
        assertSame("Non‑parameterized type should be returned unchanged",
                   simpleType,
                   ConfigMappingInterface.typeOfParameter(simpleType, 0));
    }
}
