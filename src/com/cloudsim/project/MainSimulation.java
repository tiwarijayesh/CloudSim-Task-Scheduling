package com.cloudsim.project;

import java.util.*;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

public class MainSimulation {

    public static void main(String[] args) {

        try {
            System.out.println("Initialising...");

            int numUser = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            CloudSim.init(numUser, calendar, traceFlag);

            Datacenter datacenter0 = createDatacenter("Datacenter_0");

            MyBroker broker = new MyBroker("Broker");
            int brokerId = broker.getId();

            // ================= VM SETUP =================
            List<Vm> vmlist = new ArrayList<>();

            Vm vm1 = new Vm(0, brokerId, 1000, 1, 512, 1000, 10000,
                    "Xen", new CloudletSchedulerTimeShared());

            Vm vm2 = new Vm(1, brokerId, 2000, 1, 1024, 1000, 10000,
                    "Xen", new CloudletSchedulerTimeShared());

            vmlist.add(vm1);
            vmlist.add(vm2);

            // 🔥 Auto-scaling
            int predictedLoad = 1;

            if (predictedLoad == 1) {
                System.out.println("Predicted HIGH load → scaling UP");

                Vm extraVm = new Vm(2, brokerId, 3000, 1, 1024, 1000, 10000,
                        "Xen", new CloudletSchedulerTimeShared());

                vmlist.add(extraVm);
            }

            broker.submitVmList(vmlist);

            // ================= CLOUDLETS =================
            List<Cloudlet> cloudletList = new ArrayList<>();

            for (int i = 0; i < 6; i++) {

                PriorityCloudlet cloudlet = new PriorityCloudlet(
                        i,
                        20000 + i * 2000,
                        1,
                        300,
                        300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        (i % 2 == 0) ? 1 : 0
                );

                cloudlet.setUserId(brokerId);
                cloudletList.add(cloudlet);
            }

            broker.submitCloudletList(cloudletList);

            // ================= RUN =================
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            // ================= RESULTS =================
            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            System.out.println("\n========== RESULTS ==========");

            double totalWT = 0;
            double totalTAT = 0;

            for (Cloudlet cl : resultList) {

                double startTime = cl.getExecStartTime();
                double finishTime = cl.getFinishTime();
                double executionTime = cl.getActualCPUTime();

                // ✔ Correct metrics
                double responseTime = startTime;
                double turnaroundTime = finishTime;
                double waitingTime = turnaroundTime - executionTime;

                totalWT += waitingTime;
                totalTAT += turnaroundTime;

                System.out.println(
                        "Cloudlet ID: " + cl.getCloudletId() +
                        " | Priority: " + ((PriorityCloudlet) cl).getPriority() +
                        " | VM: " + cl.getVmId() +
                        " | Start: " + startTime +
                        " | Finish: " + finishTime +
                        " | Response Time: " + responseTime +
                        " | Waiting Time: " + waitingTime +
                        " | Turnaround Time: " + turnaroundTime
                );
            }

            // ================= AVERAGE METRICS =================
            System.out.println("\n========== AVERAGE METRICS ==========");
            System.out.println("Average Waiting Time: " + (totalWT / resultList.size()));
            System.out.println("Average Turnaround Time: " + (totalTAT / resultList.size()));

            // ================= GRAPH =================
            GraphPlotter.showGraph();

            System.out.println("Simulation finished!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DATACENTER =================
    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = new ArrayList<>();

        peList.add(new Pe(0, new PeProvisionerSimple(8000)));

        int hostId = 0;
        int ram = 16384;
        long storage = 1000000;
        int bw = 10000;

        hostList.add(
                new Host(
                        hostId,
                        new RamProvisionerSimple(ram),
                        new BwProvisionerSimple(bw),
                        storage,
                        peList,
                        new VmSchedulerTimeShared(peList)
                )
        );

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";

        double timeZone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        arch, os, vmm, hostList, timeZone,
                        cost, costPerMem, costPerStorage, costPerBw
                );

        Datacenter datacenter = null;
        try {
            datacenter = new Datacenter(name, characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return datacenter;
    }
}