package com.samplesolutiondev.sample_solution_dev.utility;

import java.util.EnumSet;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;

import com.github.f4b6a3.uuid.UuidCreator;

public class TimeBasedUuidGenerator implements BeforeExecutionGenerator {

    @Override
    public boolean generatedOnExecution() {
        return false;
    }
    
    @Override
    public EnumSet<EventType> getEventTypes() {
        return EnumSet.of(EventType.INSERT);
    }

    @Override
    public Object generate(SharedSessionContractImplementor session, Object owner, Object currentValue,
            EventType eventType) {
        if (currentValue != null){
            return currentValue;
        }
        return UuidCreator.getTimeOrderedEpoch();
    }
}
