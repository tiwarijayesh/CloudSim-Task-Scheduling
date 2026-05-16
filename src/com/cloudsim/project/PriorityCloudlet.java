package com.cloudsim.project;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.UtilizationModel;

public class PriorityCloudlet extends Cloudlet {

    private int priority; // 1 = high, 0 = low

    public PriorityCloudlet(int id, long length, int pesNumber,
                            long fileSize, long outputSize,
                            UtilizationModel cpu,
                            UtilizationModel ram,
                            UtilizationModel bw,
                            int priority) {

        super(id, length, pesNumber, fileSize, outputSize, cpu, ram, bw);
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}