package com.ddm.server.core.network.proto;

import java.util.ArrayList;
import java.util.List;

public class TaskActive {
    int id;
    int value;
    public List<Integer> stepStatus;

    public TaskActive() {
        stepStatus = new ArrayList<Integer>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public List<Integer> getStepStatus() {
        return stepStatus;
    }

    public void setStepStatus(List<Integer> stepStatus) {
        this.stepStatus = stepStatus;
    }

}
