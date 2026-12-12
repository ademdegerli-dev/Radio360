package com.radio360.universal;
import java.util.Set;
/** Implementations must report only verified capabilities. No guessed MCU commands. */
public interface RadioDriver extends AutoCloseable {
 enum State { UNAVAILABLE, DETECTED, READY }
 enum Feature { TUNE, SEEK, RDS, AF, TA, AUDIO }
 String name();
 State state();
 Set<RadioBand> bands();
 Set<Feature> features();
 String detail();
 boolean tune(RadioBand band,int channel);
 boolean seek(boolean forward);
 default boolean setAlternativeFrequency(boolean enabled){return false;}
 default boolean setTrafficAnnouncements(boolean enabled){return false;}
 default String stationName(){return "";}
 @Override default void close(){}
}
