package iFogSim;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;
import org.fog.application.AppEdge;
import org.fog.application.AppLoop;
import org.fog.application.Application;
import org.fog.application.selectivity.FractionalSelectivity;
import org.fog.entities.Actuator;
import org.fog.entities.FogBroker;
import org.fog.entities.FogDevice;
import org.fog.entities.FogDeviceCharacteristics;
import org.fog.entities.Sensor;
import org.fog.entities.Tuple;
import org.fog.placement.Controller;
import org.fog.placement.ModuleMapping;
import org.fog.placement.ModulePlacementEdgewards;
import org.fog.placement.ModulePlacementMapping;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.FogEvents;
import org.fog.utils.FogLinearPowerModel;
import org.fog.utils.FogUtils;
import org.fog.utils.TimeKeeper;
import org.fog.utils.distribution.DeterministicDistribution;


public class FirstCon {
	public static void main(String[] args){
		try{
			FileWriter cleaner = new FileWriter("C:\\Users\\Rakon\\Desktop\\Algos Assigment\\TotalData.txt", false);
			FileWriter writer = new FileWriter("C:\\Users\\Rakon\\Desktop\\Algos Assigment\\TotalData.txt", true);
			for(int n = 0; n < 1; n++){
				double latency = 0;
				boolean CLOUD = false;
				List<FogDevice> fogDevices = new ArrayList<FogDevice>();
				List<Sensor> sensors = new ArrayList<Sensor>();
				List<Actuator> actuators = new ArrayList<Actuator>();
				int numberOfNodes = 6;
				int numberOfTasksForEachNode = 4;
				int numberOfTasks = numberOfNodes*numberOfTasksForEachNode;
				int num_user = 1;
				Calendar calendar = Calendar.getInstance();
				boolean trace_flag = false;
				CloudSim.init(num_user, calendar, trace_flag);
				String appId = "ioht";
				FogBroker broker = new FogBroker("broker");
				
				Application application = Application.createApplication(appId, broker.getId());
				application.setUserId(broker.getId());
				application.addAppModule("CLIENT_MODULE", 10);
				application.addAppModule("PROCESSING_MODULE", 10);
				application.addAppModule("STORAGE_MODULE", 10);
				application.addAppEdge("IOT_SENSOR", "CLIENT_MODULE", 2000, 500, "IOT_SENSOR", Tuple.UP, AppEdge.SENSOR);
				application.addAppEdge("CLIENT_MODULE", "PROCESSING_MODULE", 1000, 500, "SENDED_DATA", Tuple.UP, AppEdge.MODULE);
				application.addAppEdge("PROCESSING_MODULE", "STORAGE_MODULE", 1000, 1000, "STORE_DATA", Tuple.UP, AppEdge.MODULE);
				application.addAppEdge("PROCESSING_MODULE", "CLIENT_MODULE", 1000, 500, "RESULT_DATA", Tuple.UP, AppEdge.MODULE);
				application.addAppEdge("CLIENT_MODULE", "DISPLAY", 1, 14, 1000, "RESPONSE", Tuple.DOWN, AppEdge.ACTUATOR);
				
				application.addTupleMapping("CLIENT_MODULE", "IOT_SENSOR", "SENDED_DATA", new FractionalSelectivity(1.0));
				application.addTupleMapping("PROCESSING_MODULE", "SENDED_DATA", "STORE_DATA", new FractionalSelectivity(1.0));
				
				final AppLoop loop0 = new AppLoop(new ArrayList<String>(){{add("CLIENT_MODULE");add("PROCESSING_MODULE");}});
				final AppLoop loop1 = new AppLoop(new ArrayList<String>(){{add("CLIENT_MODULE");add("DISPLAY");}});
				List<AppLoop> loops = new ArrayList<AppLoop>(){{add(loop0);add(loop1);}};
				application.setLoops(loops);
				
				FogDevice cloud = createFogDevice("cloud", 44800, 40000, 10000, 10000, 0, 0.01, 1648, 1332);
				cloud.setLevel(0);
				cloud.setParentId(-1);
				fogDevices.add(cloud);
				
				FogDevice proxy = createFogDevice("proxy", 2800, 4000, 10000, 10000, 1, 0.0, 107.339, 83.4333);
				proxy.setLevel(1);
				proxy.setParentId(cloud.getId());
				fogDevices.add(proxy);
				ArrayList<FogDevice> nodeList = new ArrayList<>();
				ArrayList<FogDevice> deviceList = new ArrayList<>();
				int[][] coordinatesOfNodes = new int[numberOfNodes][2]; 
				int[][] coordinatesOfDevices = new int[numberOfTasks][2];
				double[] TL = new double[numberOfNodes];
				double[] CL = new double[numberOfNodes];
				double[] LM = new double[numberOfNodes];
				double[] LP = new double[numberOfNodes];
				for(int i = 0;i < numberOfNodes;i++){
					FogDevice node = createFogDevice("n-"+i, 2800, 4000, 10000, 10000, 2, 0, 107.339, 83.4333);
					node.setUplinkLatency(2);
					fogDevices.add(node);
					nodeList.add(node);
					coordinatesOfNodes[i][0] = getRandom(0, 2000);
					coordinatesOfNodes[i][1] = getRandom(0, 3000);
					for(int j = 0; j < numberOfTasksForEachNode;j++){
						FogDevice task = createFogDevice("d-"+i+"-"+j, 2800, 4000, 10000, 10000, 3, 0, 107.339, 83.4333);
						Sensor sensor1 = new Sensor("sen1-"+i+"-"+j, "IOT_SENSOR", broker.getId(), appId, new DeterministicDistribution(100));
						sensors.add(sensor1);
						Sensor sensor2 = new Sensor("sen2-"+i+"-"+j, "IOT_SENSOR", broker.getId(), appId, new DeterministicDistribution(100));
						sensors.add(sensor2);
						Actuator actuator = new Actuator("act-"+i+"-"+j, broker.getId(), appId, "DISPLAY");
						actuators.add(actuator);
						sensor1.setGatewayDeviceId(task.getId());
						sensor1.setLatency(1.0);
						sensor2.setGatewayDeviceId(task.getId());
						sensor2.setLatency(1.0);
						actuator.setGatewayDeviceId(task.getId());
						actuator.setLatency(1.0);
						fogDevices.add(task);
						task.setUplinkLatency(2);
						coordinatesOfDevices[i*numberOfTasksForEachNode+j][0] = getRandom(0, 2000);
						coordinatesOfDevices[i*numberOfTasksForEachNode+j][1] = getRandom(0, 3000);
						deviceList.add(task);
					}
					node.setParentId(proxy.getId());
				}
				for(int i = 0; i < numberOfTasks; i++){
					int minIndex = 0;
					for(int j = 0; j < numberOfNodes; j++){
						if(LM[minIndex] + LP[minIndex] >= LM[j] + LP[j] && Math.pow(coordinatesOfNodes[j][0] - coordinatesOfDevices[i][0], 2)
								+ Math.pow(coordinatesOfNodes[j][1] - coordinatesOfDevices[i][1], 2) < 250000) minIndex = j;
					}
					double distance = Math.sqrt(Math.pow(coordinatesOfNodes[minIndex][0] - coordinatesOfDevices[i][0], 2)
							+ Math.pow(coordinatesOfNodes[minIndex][1] - coordinatesOfDevices[i][1], 2));
					double eax = 25/(double)(10000 * (1 + (Math.log10(Math.pow((3e8/2.11e9)/ (4 * Math.PI * distance), 2))
							/ Math.pow(104, 2))));
					double ebx = 25/(double)70000;
					TL[minIndex] += eax;
					CL[minIndex] += ebx;
					LM[minIndex] = TL[minIndex]/(1.0 - TL[minIndex]) * 1000;
					LP[minIndex] = CL[minIndex]/(1.0 - CL[minIndex]) * 1000;
					deviceList.get(i).setParentId(nodeList.get(minIndex).getId());
				}
				for(int i = 0; i < numberOfNodes; i++){
					latency += LM[i] + LP[i];
				}
				writer.write(latency + "\n");
				writer.flush();
				ModuleMapping moduleMapping = ModuleMapping.createModuleMapping();
				for(FogDevice device : fogDevices){
					if(device.getName().startsWith("d")){ 
						moduleMapping.addModuleToDevice("CLIENT_MODULE", device.getName());
					}
					if(device.getName().startsWith("n")){
						moduleMapping.addModuleToDevice("PROCESSING_MODULE", device.getName());
					}
				}
				moduleMapping.addModuleToDevice("STORAGE_MODULE", "cloud");
				if(CLOUD){
					moduleMapping.addModuleToDevice("PROCESSING_MODULE", "cloud");
				}
				Controller controller = new Controller("master-controller", fogDevices, sensors, actuators);
				controller.submitApplication(application, (CLOUD)?(new ModulePlacementMapping(fogDevices, application, moduleMapping)):(new ModulePlacementEdgewards(fogDevices, sensors, actuators, application, moduleMapping)));
				TimeKeeper.getInstance().setSimulationStartTime(Calendar.getInstance().getTimeInMillis());
				
				CloudSim.startSimulation();
				
				CloudSim.stopSimulation();
			}
		} catch (Exception e) {
				e.printStackTrace();
				Log.printLine("Unwanted errors happen");
		}
	}
	private static FogDevice createFogDevice(String nodeName, long mips, int ram, long upBw, long downBw, int level, double ratePerMips, double busyPower, double idlePower) {
		List<Pe> peList = new ArrayList<Pe>();
		peList.add(new Pe(0, new PeProvisionerOverbooking(mips)));
		PowerHost host = new PowerHost(FogUtils.generateEntityId(), new RamProvisionerSimple(ram), new BwProvisionerOverbooking(10000), 1000000, peList, new StreamOperatorScheduler(peList), new FogLinearPowerModel(busyPower, idlePower));
		List<Host> hostList = new ArrayList<Host>();
		hostList.add(host);
		LinkedList<Storage> storageList = new LinkedList<Storage>();
		FogDeviceCharacteristics characteristics = new FogDeviceCharacteristics("x86", "Linux", "Xen", host, 10.0, 3.0, 0.05, 0.001, 0.0);
		FogDevice fogdevice = null;
		try {
			fogdevice = new FogDevice(nodeName, characteristics, new AppModuleAllocationPolicy(hostList), storageList, 10, upBw, downBw, 0, ratePerMips);
		}catch (Exception e) {
			e.printStackTrace();
		}
		fogdevice.setLevel(level);
		return fogdevice;
	}
	private static int getRandom(int min, int max){
		return (int)(Math.random() * (max - min) + min);
	}
}
