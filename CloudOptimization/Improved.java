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

public class Improved{
	public static void main(String[] args){
		try{
			FileWriter cleaner = new FileWriter("C:\\Users\\Rakon\\Desktop\\Java Research\\TotalData.txt", false);
			FileWriter writer = new FileWriter("C:\\Users\\Rakon\\Desktop\\Java Research\\TotalData.txt", true);
			for(int n = 0; n < 1; n++){
			List<Cloudlet> cloudletlist = new ArrayList<Cloudlet>();
			int countOfVMs = 2;
			int countOfCloudlets = 100;
			long[] cloudletLength = new long[countOfCloudlets];
			int[] cloudletDeadline = new int[countOfCloudlets];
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
					vmlist.add(new Vm(i, broker.getId(), (9980 - 1) / (countOfVMs/2), 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
				}
				else{
					vmlist.add(new Vm(i, broker.getId(),  15000 / (countOfVMs - countOfVMs/2), 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
				}
			}
			broker.submitVmList(vmlist);
			//Creating Cloudlets
			for(int j = 0; j < countOfCloudlets; j++){
				Cloudlet cloudlet = new Cloudlet(j, cloudletLength[j], 1, 300, 300, new UtilizationModelFull(), new UtilizationModelFull(), new UtilizationModelFull());
				//cloudlet.setExecStartTime(getRandom(0, 15) + 0.1);
				cloudlet.setUserId(broker.getId());
				cloudletlist.add(cloudlet);
			}
			//Calculating completion time and beta
			double[] completionTimeOfVMs = new double[countOfVMs];
			double[] neededMIPS = new double[countOfVMs];
			double[] cangive = new double[countOfVMs];
			boolean[] haveEnough = new boolean[countOfVMs];
			for(int i = 0; i < countOfVMs; i++){
				neededMIPS[i] = 1000;
			}
			//Balancing Algorithm
			int min = 0;
			// k is just iterator
			for(int j = 0; j < countOfCloudlets; j++){
				//finding VM with less completion time
				for(int i = 0; i < countOfVMs; i++){
					if(!(cloudletLength[j]/vmlist.get(i).getMips() - cloudletDeadline[j] > 0) && completionTimeOfVMs[i] < completionTimeOfVMs[min]){
						min = i;
					}
				}
				//allocate cloudlet to VM
				if(!(cloudletLength[j]/vmlist.get(min).getMips() - cloudletDeadline[j] > 0)){
					cloudletlist.get(j).setVmId(min);
				}
				//if completion time is less than deadline send it to second datacenter
				else{
					min = countOfVMs/2;
					double availableMIPS = 0;
					for(int k = countOfVMs/2 + 1; k < countOfVMs; k++){
						availableMIPS += vmlist.get(k).getMips() - neededMIPS[k];
						cangive[k] = vmlist.get(k).getMips() - neededMIPS[k];
					}
					double need = cloudletLength[j]/(double)cloudletDeadline[j];
					//need is needed MIPS to allocate cloudlet
					double toGive = need - vmlist.get(min).getMips();
					double send = toGive;
					//if MIPS is already enough just allocate
					if(vmlist.get(min).getMips() >= need){
						cloudletlist.get(j).setVmId(min);
					}
					//if we have enough number of MIPS in Datacenter recompute MIPS for each VM
					else if(availableMIPS+vmlist.get(min).getMips() >= need){
						vmlist.get(min).setMips(need);
						int h = 0;
						//h is a number of that can not give equal portion of MIPS like others
						for(int l = countOfVMs/2 + 1; l < countOfVMs; l++){
							if(cangive[l] < toGive/(countOfVMs/2 - 1)){
								haveEnough[l] = false;
								send -= cangive[l];
								h++;
							}
							else{
								haveEnough[l] = true;
							}
						}
						for(int l = countOfVMs/2 + 1; l < countOfVMs; l++){
							if(haveEnough[l]){
								vmlist.get(l).setMips(vmlist.get(l).getMips() - send/(countOfVMs/2 - 1 - h));
							}
							else{
								vmlist.get(l).setMips(vmlist.get(l).getMips() - cangive[l]);
							}
						}
						//after recomputing MIPS for VMs we need to recompute their completion time
						for(int i = countOfVMs/2; i < countOfVMs; i++){
							completionTimeOfVMs[i] = 0;
							for(int u = 0; u <= j; u++){
								if(cloudletlist.get(u).getVmId() == i){
									completionTimeOfVMs[i] += cloudletlist.get(u).getCloudletLength()/vmlist.get(i).getMips();
								}
							}
						}
						cloudletlist.get(j).setVmId(min);
					}
					else{
						cloudletlist.get(j).setVmId(min);
					}
				}
				//if MIPS are not enough cloudlet will not be allocated
				//update VMs completion time
				completionTimeOfVMs[min] += cloudletlist.get(j).getCloudletLength()/vmlist.get(min).getMips();
				neededMIPS[min] = getMax(neededMIPS[min], (cloudletLength[j]/cloudletDeadline[j]));
			}
			broker.submitCloudletList(cloudletlist);
			//Starting Simulation
			CloudSim.startSimulation();
			
			List<Cloudlet> newList = broker.getCloudletReceivedList();
			
			CloudSim.stopSimulation();
			//Results
			printCloudletList(newList);
			//Calculating Makespan, Average Makespan and Average Execution Time
			List<Double> executionTimeList = new ArrayList<Double>();
			for(int i = 0; i < newList.size(); i++){
				executionTimeList.add(newList.get(i).getActualCPUTime());
			}
			double averageExecutionTime = 0;
			for(int i = 0; i < executionTimeList.size(); i++){
				averageExecutionTime += executionTimeList.get(i);
			}
			averageExecutionTime /= countOfCloudlets;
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
			averageMakespan /= countOfVMs;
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

		String indent = "   ";
		Log.printLine();
		Log.printLine("========== OUTPUT ==========");
		Log.printLine("Cloudlet ID" + indent + "STATUS" + indent +
				"Data center ID" + indent + "VM ID" + indent + indent + "Time" + indent + "Start Time" + indent + "Finish Time");

		DecimalFormat dft = new DecimalFormat("###.##");
		indent = "    ";
		for (int i = 0; i < size; i++) {
			cloudlet = list.get(i);
			Log.print(indent + cloudlet.getCloudletId() + indent + indent);

			if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS){
				Log.print("SUCCESS");

				Log.printLine( indent + indent + cloudlet.getResourceId() + indent + indent + indent + cloudlet.getVmId() +
						indent + indent + dft.format(cloudlet.getActualCPUTime()) +
						indent + indent + dft.format(cloudlet.getExecStartTime())+ indent + indent + dft.format(cloudlet.getFinishTime()));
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