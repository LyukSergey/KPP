package com.adidas.mlm;

class UAV {

    private String id;
    private UAVType type;
    private int missionsCompleted;
    private int hoursFlown;
    private boolean operational;

    public UAV(String id, UAVType type, int missionsCompleted, int hoursFlown, boolean operational) {
        this.id = id;
        this.type = type;
        this.missionsCompleted = missionsCompleted;
        this.hoursFlown = hoursFlown;
        this.operational = operational;
    }

    public String getId() {
        return id;
    }

    public UAVType getType() {
        return type;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public int getHoursFlown() {
        return hoursFlown;
    }

    public boolean isOperational() {
        return operational;
    }

    @Override
    public String toString() {
        return String.format("UAV{id='%s', type=%s, missions=%d, hours=%d, op=%b}",
                id, type, missionsCompleted, hoursFlown, operational);
    }
}