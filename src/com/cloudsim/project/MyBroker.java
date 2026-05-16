package com.cloudsim.project;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSimTags;

import java.util.*;

public class MyBroker extends DatacenterBroker {

    public MyBroker(String name) throws Exception {
        super(name);
    }

    @Override
    protected void submitCloudlets() {

        List<Vm> vms = getVmList();

        for (Cloudlet cloudlet : getCloudletList()) {

            PriorityCloudlet pc = (PriorityCloudlet) cloudlet;

            // 🔥 PRIORITY-BASED ALLOCATION
            Vm selectedVm;

            if (pc.getPriority() == 1 && vms.size() > 1) {
                selectedVm = vms.get(1); // fast VM
                System.out.println("High priority cloudlet → Fast VM");
            } else {
                selectedVm = vms.get(0); // fallback / normal VM
                System.out.println("Low priority cloudlet → Normal VM");
            }
            cloudlet.setVmId(selectedVm.getId());

            Integer datacenterId = getVmsToDatacentersMap().get(selectedVm.getId());

            if (datacenterId != null) {
                sendNow(
                    datacenterId,
                    CloudSimTags.CLOUDLET_SUBMIT,
                    cloudlet
                );
            } else {
                System.out.println("VM not available, skipping cloudlet " + cloudlet.getCloudletId());
            }
        }
    }
}