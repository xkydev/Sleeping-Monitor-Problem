package edu.icesi.so.monitor;

public class Main {
	public static void main(String[] args) throws InterruptedException {
		int students = args.length > 0 ? Integer.parseInt(args[0]) : 5;
		int runSeconds = args.length > 1 ? Integer.parseInt(args[1]) : 20;

		SleepingMonitorSimulation sim = new SleepingMonitorSimulation(students);
		sim.start();
		Thread.sleep(runSeconds * 1000L);
		sim.stop();
	}
}