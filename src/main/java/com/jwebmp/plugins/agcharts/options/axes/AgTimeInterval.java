package com.jwebmp.plugins.agcharts.options.axes;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Date;

/**
 * Represents a time interval with a unit and optional step and epoch.
 * Example: { unit: 'day', step: 2, epoch: new Date('2024-01-01') }.
 *
 * Backwards compatibility: legacy "count" maps to "step".
 *
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgTimeInterval<J extends AgTimeInterval<J>> {
    private AgTimeIntervalUnit unit;
    /** Multiple of the unit to use (a.k.a. legacy "count"). */
    private Integer step; // optional, defaults to 1 in runtime
    /** Optional anchor date for aligning intervals (e.g., start week on Monday). */
    private Date epoch;

    public AgTimeInterval() {}

    public AgTimeInterval(AgTimeIntervalUnit unit) {
        this.unit = unit;
    }

    public AgTimeInterval(AgTimeIntervalUnit unit, Integer step) {
        this.unit = unit;
        this.step = step;
    }

    public AgTimeIntervalUnit getUnit() {
        return unit;
    }

    public @org.jspecify.annotations.NonNull J setUnit(AgTimeIntervalUnit unit) {
        this.unit = unit;
        return (J) this;
    }

    public Integer getStep() {
        return step;
    }

    public @org.jspecify.annotations.NonNull J setStep(Integer step) {
        this.step = step;
        return (J) this;
    }

    public Date getEpoch() {
        return epoch;
    }

    public @org.jspecify.annotations.NonNull J setEpoch(Date epoch) {
        this.epoch = epoch;
        return (J) this;
    }

    // --- Backward-compatibility helpers for legacy "count" naming ---
    public Integer getCount() {
        return step;
    }

    public @org.jspecify.annotations.NonNull J setCount(Integer count) {
        this.step = count;
        return (J) this;
    }
}
