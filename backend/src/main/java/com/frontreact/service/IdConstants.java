package com.frontreact.service;

public final class IdConstants {

    private IdConstants() {}

    // Sequence names
    public static final String SEQ_SIMULATION_SESSION = "simulation_session_seq";
    public static final String SEQ_SIMULATION_ACTUATOR_STATE = "simulation_actuator_state_seq";
    public static final String SEQ_SIMULATION_CLIMATE_EVENT_STATE = "simulation_climate_event_state_seq";

    public static final String SEQ_USER = "user_seq";
    public static final String SEQ_CROP = "crop_seq";
    public static final String SEQ_PLANTING = "planting_seq";
    public static final String SEQ_GREENHOUSE = "greenhouse_seq";
    public static final String SEQ_GREENHOUSE_SENSOR = "greenhouse_sensor_seq";
    public static final String SEQ_GREENHOUSE_ACTUATOR = "greenhouse_actuator_seq";

    // Prefixes
    public static final String PREF_SIM = "SIM";
    public static final String PREF_USE = "USE";
    public static final String PREF_CRO = "CRO";
    public static final String PREF_PLA = "PLA";
    public static final String PREF_INV = "INV";
    public static final String PREF_INS = "INS";
    public static final String PREF_GAC = "GAC";
    public static final String PREF_SAS = "SAS";
    public static final String PREF_SCS = "SCS";

    public static String format(String prefix, long seq) {
        return "%s-%04d".formatted(prefix, seq);
    }
}
