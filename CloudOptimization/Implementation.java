import java.io.FileWriter;
import java.text.DecimalFormat;
import java.util.*;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.DatacenterCharacteristics;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.UtilizationModelFull;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

public class Implementation{
	public static void main(String[] args){
		try{
			FileWriter cleaner = new FileWriter("C:\\Users\\Rakon\\Desktop\\Java Research\\TotalData.txt", false);
			FileWriter writer = new FileWriter("C:\\Users\\Rakon\\Desktop\\Java Research\\TotalData.txt", true);
			for(int n = 0; n < 1000; n++){
			List<Cloudlet> cloudletlist = new ArrayList<Cloudlet>();
			int countOfVMs = 4;
			int countOfCloudlets = 1000;
			long[] cloudletLength = new long[countOfCloudlets];
			int[] cloudletDeadline = new int[countOfCloudlets];
			double[][] completionTimeOfCloudlets = new double[countOfVMs][countOfCloudlets];
			//beta is difference between completion time of cloudlets and their deadline
			double[][] beta = new double[countOfVMs][countOfCloudlets];
			for(int i = 0; i < countOfCloudlets; i++){
				cloudletLength[i] = getRandom(1, 1000000);
				cloudletDeadline[i] = getRandom(1, 2000);
			}
			int num_user = 1;
			Calendar calendar = Calendar.getInstance();
			boolean trace_flag = false;
			CloudSim.init(num_user, calendar, trace_flag);
			//Creating First Datacenter
			List<Pe> pelist0 = new ArrayList<Pe>();
			pelist0.add(new Pe(0, new PeProvisionerSimple(9980)));
			List<Host> hostlist0 = new ArrayList<Host>();
			Host host0 = new Host(0, new RamProvisionerSimple(16348), new BwProvisionerSimple(10000), 1000000, pelist0, new VmSchedulerTimeShared(pelist0));
			hostlist0.add(host0);
			Datacenter datacenter0 = new Datacenter("Datacenter0", new DatacenterCharacteristics("x64", "Linux", "Xen", hostlist0, 10.0, 3.0, 0.05, 0.1, 0.1), new VmAllocationPolicySimple(hostlist0), new ArrayList<Storage>(), 0);
			//DatacenterBroker broker0 = new DatacenterBroker("Broker0");
			List<Vm> vmlist0 = new ArrayList<Vm>();
			for(int i = 0; i < countOfVMs/2; i++){
				vmlist0.add(new Vm(i, 99, (9980 - 1) / (countOfVMs/2 - 0), 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
			}
			//Creating Second Datacenter
			List<Pe> pelist1 = new ArrayList<Pe>();
			pelist1.add(new Pe(1, new PeProvisionerSimple(15000)));
			List<Host> hostlist1 = new ArrayList<Host>();
			Host host1 = new Host(1, new RamProvisionerSimple(16348), new BwProvisionerSimple(10000), 1000000, pelist1, new VmSchedulerTimeShared(pelist1));
			hostlist1.add(host1);
			Datacenter datacenter1 = new Datacenter("Datacenter1", new DatacenterCharacteristics("x64", "Linux", "Xen", hostlist1, 10.0, 3.0, 0.05, 0.1, 0.1), new VmAllocationPolicySimple(hostlist1), new ArrayList<Storage>(), 0);
			DatacenterBroker broker = new DatacenterBroker("Broker1");
			List<Vm> vmlist = new ArrayList<Vm>();
			for(int  i= 0; i < countOfVMs; i++){
				if(i < countOfVMs/2){
					vmlist.add(new Vm(i, broker.getId(), (9980 - 1) / (countOfVMs/2 - 0), 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
				}
				else{
					vmlist.add(new Vm(i, broker.getId(),  (9980 - 1) / (countOfVMs - countOfVMs/2), 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
				}
			}
			broker.submitVmList(vmlist);
			//Creating Cloudlets
			List<Cloudlet> cloudlets = new ArrayList<Cloudlet>();
			for(int j = 0; j < countOfCloudlets; j++){
				Cloudlet cloudlet = new Cloudlet(j, cloudletLength[j], 1, 300, 300, new UtilizationModelFull(), new UtilizationModelFull(), new UtilizationModelFull());
				//cloudlet.setExecStartTime(getRandom(0, 15) + 0.1);
				cloudlet.setUserId(broker.getId());
				cloudletlist.add(cloudlet);
			}
			//Calculating completion time and beta
			long[] spaceOfVMs = new long[countOfVMs];
			for(int i = 0; i < countOfVMs; i++){
				for(int j =0 ;j < countOfCloudlets; j++){
					completionTimeOfCloudlets[i][j] = cloudletLength[j]/vmlist.get(i).getMips();
					beta[i][j] = completionTimeOfCloudlets[i][j] - cloudletDeadline[j];
				}
			}
			//Balancing Algorithm
			int vmIndex = 0;
			double availableMIPS = 5020;
			// k is just iterator
			for(int j = 0; j < countOfCloudlets; j++){
				vmIndex = getRandom(0, countOfVMs);
				cloudletlist.get(j).setVmId(vmIndex);
			}
			for(int j = 0; j < countOfCloudlets; j++){
				vmIndex = cloudletlist.get(j).getVmId();
				if(beta[vmIndex][j] > 0){
					if(vmIndex < countOfVMs/2){
						vmIndex = countOfVMs/2;
					}
					double rec = cloudletLength[j]/(double)cloudletDeadline[j];
					double toGive = rec - vmlist.get(vmIndex).getMips();
					if(vmlist.get(vmIndex).getMips() >= rec){
						cloudletlist.get(j).setVmId(vmIndex);
					}
					else if(availableMIPS+vmlist.get(vmIndex).getMips() >= rec){
						vmlist.get(vmIndex).setMips(rec);
						availableMIPS -= toGive;
						cloudletlist.get(j).setVmId(vmIndex);
					}
				}
				cloudlets.add(cloudletlist.get(j));
			}
			broker.submitCloudletList(cloudlets);
			//Starting Simulation
			CloudSim.startSimulation();
			
			List<Cloudlet> newList = broker.getCloudletReceivedList();
			
			CloudSim.stopSimulation();
			//Results
			printCloudletList(newList);
			//Calculating Makespan, Average Makespan and Average Execution Time
			double averageExecutionTime = 0;
			for(int i = 0; i < newList.size(); i++){
				averageExecutionTime += newList.get(i).getActualCPUTime();
			}
			averageExecutionTime /= newList.size();
			double averageMakespan = 0;
			int count = 0;
			List<Integer> vms = new ArrayList<Integer>();
			List<Double> makespanList = new ArrayList<Double>();
			for(int i = newList.size() - 1; i >= 0; i--){
				if(count == countOfVMs) break;
				else if(!vms.contains(newList.get(i).getVmId())){
					makespanList.add(newList.get(i).getActualCPUTime());
					vms.add(newList.get(i).getVmId());
					count++;
				}
			}
			for(int i = 0; i < makespanList.size(); i++){
				averageMakespan += makespanList.get(i);
			}
			averageMakespan /= vms.size();
			double makespan = 0;
			makespan = newList.get(newList.size() - 1).getActualCPUTime();
			System.out.println("Makespan: " + makespan);
			System.out.println("Average Makespan: " + averageMakespan);
			System.out.println("Average Execution Time: " + averageExecutionTime);
			double util = averageExecutionTime/averageMakespan * 100;
			System.out.println("Utilization: " + util);
			double balancingPercent = averageMakespan/makespan * 100;
			System.out.println("Balancing Percent: " + balancingPercent);
			double exCloudletsPercent = newList.size()/(double)countOfCloudlets * 100;
			System.out.println("Cloudlets executed: " + exCloudletsPercent);
			writer.write(makespan + " " + averageMakespan + " " + averageExecutionTime + " " + util + " " + balancingPercent + " " + exCloudletsPercent + "\n");
			writer.flush();
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	private static void printCloudletList(List<Cloudlet> list) {
		int size = list.size();
		Cloudlet cloudlet;

		String indent = "    ";
		Log.printLine();
		Log.printLine("========== OUTPUT ==========");
		Log.printLine("Cloudlet ID" + indent + "STATUS" + indent +
				"Data center ID" + indent + "VM ID" + indent + indent + "Time" + indent + "Start Time" + indent + "Finish Time");

		DecimalFormat dft = new DecimalFormat("###.##");
		for (int i = 0; i < size; i++) {
			cloudlet = list.get(i);
			Log.print(indent + cloudlet.getCloudletId() + indent + indent);

			if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS){
				Log.print("SUCCESS");

				Log.printLine( indent + indent + cloudlet.getResourceId() + indent + indent + indent + cloudlet.getVmId() +
						indent + indent + indent + dft.format(cloudlet.getActualCPUTime()) +
						indent + indent + dft.format(cloudlet.getExecStartTime())+ indent + indent + indent + dft.format(cloudlet.getFinishTime()));
			}
		}

	}
	private static int getRandom(int min, int max){
        return (int)(Math.random() * (max - min) + min);
	}
	private static double getMax(double a, double b){
		return a >= b ? a : b;
	}
}