// Channing Bellamy, BLLCHA013, 26 August 2023
// Portions of code reused from Clubgoer.java, original by M. M. Kuttel 2023 mkuttel@gmail.com

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AndreTheBarman extends Thread {
	
	public static ClubGrid club; //shared club

	GridBlock currentBlock;
	private int movingSpeed;
	
	private PeopleLocation myLocation;

	public static AtomicBoolean pause; // for pause functionality
	public static CountDownLatch latch; // for latch start button functionality
	
	AndreTheBarman(PeopleLocation loc,  int speed) {
		movingSpeed=speed; //range of speeds for customers
		this.myLocation = loc; //for easy lookups
		currentBlock = club.whichBlock((int)(club.getMaxX()/2), club.getBar_y() + 1); //set to just under the middle of the bar
		myLocation.setLocation(currentBlock);
	}
	
	//getter
	public   int getX() { return currentBlock.getX();}	
	
	//getter
	public   int getY() {	return currentBlock.getY();	}
	
	//getter
	public   int getSpeed() { return movingSpeed; }

	//check to see if user pressed pause button
	private void checkPause() throws InterruptedException {
		// synchronized on pause boolean object
		synchronized(pause) {
			while(pause.get()) { // check if we should be paused
				pause.wait(); // we should be paused, wait
			}
		}
	}

	// start button latch functionality
	private void startSim() throws InterruptedException {
		latch.await(); // wait until latch has been counted down (start button pressed) before "releasing" the thread to run further
    }

	// synchronized method to serve a drink to a patron/customer
	// only one patron (thread) is served at a time, others will wait (block)
	public synchronized void giveDrink(PeopleLocation customerLocation) throws InterruptedException {
		while(!(myLocation.getX() == customerLocation.getX())) { // are we at the patron?
			int x_mv = Integer.signum(customerLocation.getX()-currentBlock.getX());//-1,0 or 1
			currentBlock=club.move(currentBlock,x_mv,0,myLocation); //head toward patron
			System.out.println("Andre The Barman moved toward Thread " + customerLocation.getID() + " to position: " + currentBlock.getX()  + " " +currentBlock.getY() );
			sleep(movingSpeed/2);  //wait a bit
		}
		sleep(movingSpeed); // time for pouring drink
		System.out.println("Andre The Barman served drink to Thread " + customerLocation.getID());
	}
	
	public void run() {
		try {
			startSim();
			while (true) {
				checkPause(); //check every step
				sleep(100); // small sleep to avoid spinning too much CPU usage
			}
		} catch (InterruptedException e1) {  //do nothing
		}
	}
}