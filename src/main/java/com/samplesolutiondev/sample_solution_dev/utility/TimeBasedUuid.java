package com.samplesolutiondev.sample_solution_dev.utility;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import org.hibernate.annotations.IdGeneratorType;

@IdGeneratorType(TimeBasedUuidGenerator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
public @interface TimeBasedUuid {
}