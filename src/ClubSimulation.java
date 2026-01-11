//M. M. Kuttel 2023 mkuttel@gmail.com
// Modified by Channing Bellamy, BLLCHA013, 26 August 2023

// the main class, starts all threads
import javax.swing.*;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ClubSimulation {
	static int noClubgoers=20;
 	static int frameX=400;
	static int frameY=500;
	static int yLimit=400;
	static int gridX=10; //number of x grids in club - default value if not provided on command line
	static int gridY=10; //number of y grids in club - default value if not provided on command line
	static int max=5; //max number of customers - default value if not provided on command line
	
	static Clubgoer[] patrons; // array for customer threads
	static PeopleLocation [] peopleLocations;  //array to keep track of where customers are
	static PeopleLocation andreLocation; // location for Andre The Barman
	static AndreTheBarman andre; // shared Andre The Barman
	
	static PeopleCounter tallys; //counters for number of people inside and outside club

	static ClubView clubView; //threaded panel to display terrain
	static ClubGrid clubGrid; // club grid
	static CounterDisplay counterDisplay ; //threaded display of counters
	
	private static int maxWait=1200; //for the slowest customer
	private static int minWait=500; //for the fastest cutomer

	static AtomicBoolean pause = new AtomicBoolean(false); // for pause functionality
	static CountDownLatch latch = new CountDownLatch(1); // for start functionality

	public static void setupGUI(int frameX,int frameY,int [] exits) {
		// Frame initialize and dimensions
    	JFrame frame = new JFrame("club animation"); 
    	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	frame.setSize(frameX, frameY);
    	
      	JPanel g = new JPanel();
        g.setLayout(new BoxLayout(g, BoxLayout.PAGE_AXIS)); 
      	g.setSize(frameX,frameY);
 	    
		clubView = new ClubView(peopleLocations, andreLocation, clubGrid, exits);
		clubView.setSize(frameX,frameY);
	    g.add(clubView);
	    
	    //add all the counters to the panel
	    JPanel txt = new JPanel();
	    txt.setLayout(new BoxLayout(txt, BoxLayout.LINE_AXIS)); 
	    JLabel maxAllowed =new JLabel("Max: " + tallys.getMax() + "    ");
	    JLabel caught =new JLabel("Inside: " + tallys.getInside() + "    ");
	    JLabel missed =new JLabel("Waiting:" + tallys.getWaiting()+ "    ");
	    JLabel scr =new JLabel("Left club:" + tallys.getLeft()+ "    ");    
	    txt.add(maxAllowed);
	    txt.add(caught);
	    txt.add(missed);
	    txt.add(scr);
	    g.add(txt);
	    counterDisplay = new CounterDisplay(caught, missed,scr,tallys);      //thread to update score
       
	    //Add start, pause and exit buttons
	    JPanel b = new JPanel();
        b.setLayout(new BoxLayout(b, BoxLayout.LINE_AXIS)); 
        JButton startB = new JButton("Start");
        
		// add the listener to the jbutton to handle the "pressed" event
		startB.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e)  {
				latch.countDown(); // countdown latch to allow threads to start
		    }
		   });
			
			final JButton pauseB = new JButton("Pause ");;
			
			// add the listener to the jbutton to handle the "pressed" event
			pauseB.addActionListener(new ActionListener() {
		      public void actionPerformed(ActionEvent e) {
					pause.set(!pause.get()); // toggle/invert pause boolean
					// synchronize on pause object
					synchronized(pause) {
						pause.notifyAll(); // notify threads to resume if unpaused
					}
		      }
		    });
			
		JButton endB = new JButton("Quit");
				// add the listener to the jbutton to handle the "pressed" event
				endB.addActionListener(new ActionListener() {
			      public void actionPerformed(ActionEvent e) {
			    	  	System.exit(0);
			      }
			    });

		b.add(startB);
		b.add(pauseB);
		b.add(endB);
		
		g.add(b);
    	
      	frame.setLocationRelativeTo(null);  // Center window on screen.
      	frame.add(g); //add contents to window
        frame.setContentPane(g);     
        frame.setVisible(true);	
	}
	
	

	public static void main(String[] args) throws InterruptedException {
		
		//deal with command line arguments if provided
		if (args.length==4) {
			noClubgoers=Integer.parseInt(args[0]);  //total people to enter room
			gridX=Integer.parseInt(args[1]); // No. of X grid cells  
			gridY=Integer.parseInt(args[2]); // No. of Y grid cells  
			max=Integer.parseInt(args[3]); // max people allowed in club
		}
		
		//hardcoded exit doors
		int [] exit = {0,(int) gridY/2-1};  //once-cell wide door on left
				
	    tallys = new PeopleCounter(max); //counters for people inside and outside club
		clubGrid = new ClubGrid(gridX, gridY, exit,tallys); //setup club with size and exitsand maximum limit for people    
		Clubgoer.club = clubGrid; //grid shared with class
		AndreTheBarman.club = clubGrid; // andre the barman shared with class
		AndreTheBarman.pause = pause; // pause boolean flag shared with class
		AndreTheBarman.latch = latch; // latch shared with class
		Clubgoer.pause = pause; // pause boolean flag shared with class
		Clubgoer.latch = latch; // latch shared with class
	   
	    peopleLocations = new PeopleLocation[noClubgoers];
		patrons = new Clubgoer[noClubgoers];
		
		andreLocation = new PeopleLocation(-2); // Andre has special ID -2 to differentiate from patrons, avoid "-1" ID.
		andre = new AndreTheBarman(andreLocation, (int)(Math.random() * (maxWait-minWait)+minWait));
		Clubgoer.andre = andre; // share Andre The Barman with Clubgoer

        for (int i=0;i<noClubgoers;i++) {
        		peopleLocations[i]=new PeopleLocation(i);
        		int movingSpeed=(int)(Math.random() * (maxWait-minWait)+minWait); //range of speeds for customers
    			patrons[i] = new Clubgoer(i,peopleLocations[i],movingSpeed);
    		}
		
		setupGUI(frameX, frameY,exit);  //Start Panel thread - for drawing animation
        //start all the threads
		Thread t = new Thread(clubView); 
      	t.start();
      	//Start counter thread - for updating counters
      	Thread s = new Thread(counterDisplay);  
      	s.start();

		andre.start(); // start Andre The Barman thread
      	
      	for (int i=0;i<noClubgoers;i++) {
			patrons[i].start();
		}
 	}
}