package com.world.fxmaven.utils;

public class Mapping {

    /**
     * Maps a value from one range to another.
     *
     * @param value  The value to map.
     * @param inMin  The minimum of the input range.
     * @param inMax  The maximum of the input range.
     * @param outMin The minimum of the output range.
     * @param outMax The maximum of the output range.
     * @return The mapped value in the output range.
     */
    public static float map(float value, float inMin, float inMax, float outMin, float outMax) {
        return (value - inMin) * (outMax - outMin) / (inMax - inMin) + outMin;
    }

    public static double map(double value, double inMin, double inMax, double outMin, double outMax) {
        return (value - inMin) * (outMax - outMin) / (inMax - inMin) + outMin;
    }
}
