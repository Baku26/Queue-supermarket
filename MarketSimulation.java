
import java.util.List;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;


public class MarketSimulation {
   

public static void main(String[]  args) {
    Scanner s = new Scanner(System.in);
    
    System.out.print("numSuper:"); int numSuper = s.nextInt(); 
    System.out.print("numExp:"); int numExp = s.nextInt();
    System.out.print("numStandLine:"); int numStandLine = s.nextInt();
    System.out.print("arrivalRate: per hour"); double arrivalRate = s.nextInt();
    System.out.print("maxItems:"); int maxItems = s.nextInt();
    System.out.print("maxSimTime (seconds):"); int maxSimTime = s.nextInt();
    
   
        CheckOut superExpress = new CheckOut("SuperExpress");
        CheckOut[] express = {new CheckOut("Express 1"), new CheckOut("Express 2")};
        CheckOut[] standard = new CheckOut[numStandLine];
        for (int i = 0; i < numStandLine; i++)standard[i] = new CheckOut("Standard " + (i + 1));

        double arrivalProbPerSec = arrivalRate / 3600.0;

    
        for (int currentTime = 0; currentTime < maxSimTime; currentTime++) {
            
            
            processFinished(superExpress, currentTime);
            for (CheckOut c : express) processFinished(c, currentTime);
            for (CheckOut c : standard) processFinished(c, currentTime);

        
            if (Math.random() < arrivalProbPerSec) {
                Customer cust = new Customer(currentTime, maxItems);
                assignCustomer(cust, superExpress, express, standard, numSuper, numExp, currentTime);
            }

            
            trackIdle(superExpress, currentTime);
            for (CheckOut c : express) trackIdle(c, currentTime);
            for (CheckOut c : standard) trackIdle(c, currentTime);
        }

        printStatistics(superExpress, express, standard, maxSimTime);
    }

    private static void assignCustomer(Customer cust, CheckOut se, CheckOut[] ex, CheckOut[] st, int numSuper, int numExp, int time) {
        CheckOut target = null;

        if (cust.items <= numSuper) {
            
            if (target == null) target = findFree(st);
            if (target == null) target = se; 
        } else if (cust.items <= numExp) {
            
            target = findFree(st);
            if (target == null) target = findShortest(ex);
        } else {
            target = findShortest(st);
        }

        if (target != null) {
            target.queue.add(cust);
            target.updateMaxQueue();
        }
    }

    private static CheckOut findFree(CheckOut[] counter) {
        for (CheckOut c : counter) if (c.queue.isEmpty() && c.busyTil <= 0) return c;
        return null;
    }

    private static CheckOut findShortest(CheckOut[] counter) {
        return Arrays.stream(counter).min(Comparator.comparingInt(c -> c.queue.size())).orElse(null);
    }

    private static void processFinished(CheckOut c, int time) {
        if (!c.queue.isEmpty() && time >= c.busyTil) {
            Customer cust = c.queue.peek();
            
            if (c.busyTil<= time) {
                cust.waitTime = time - cust.arrivalTime;
                c.totalWaitTime += cust.waitTime;
                c.customerServed++;
                c.itemProcessed += cust.items;
                c.busyTil = time + cust.serviceStartTime;
                c.queue.poll();
            }
        }
    }

    private static void trackIdle(CheckOut c, int time) {
        if (c.queue.isEmpty() && time >= c.busyTil) c.totalFreeTime++;
    }

    private static void printStatistics(CheckOut se, CheckOut[] ex, CheckOut[] st, int totalTime) {
        List<CheckOut> all = new ArrayList<>();
        all.add(se);
       

        double overallWait = 0;
        int totalServed = 0;
        int totalItems = 0;
        double totalFree = 0;

        System.out.println("\n--- Simulation Results ---");
        for (CheckOut c : all) {
            double avgWait = c.customerServed == 0 ? 0 : (double) c.totalWaitTime / c.customerServed;
            double custPerHour = (double) c.customerServed / (totalTime / 3600.0);
            double itemsPerHour = (double) c.itemProcessed / (totalTime / 3600.0);
            
            System.out.printf("%s | Avg Wait: %.2fs | Max Line: %d | Cust/hr: %.2f | Items/hr: %.2f | Free Time: %ds\n",
                    c.type, avgWait, c.maxQueueLength, custPerHour, itemsPerHour, c.totalFreeTime);

            overallWait += c.totalWaitTime;
            totalServed += c.customerServed;
            totalItems += c.itemProcessed;
            totalFree += c.totalFreeTime;
        }

        System.out.println("\n--- Overall Totals ---");
        System.out.printf("Avg Wait Time: %.2fs\n", totalServed == 0 ? 0 : overallWait / totalServed);
        System.out.printf("Overall Cust/hr: %.2f\n", totalServed / (totalTime / 3600.0));
        System.out.printf("Overall Items/hr: %.2f\n", totalItems / (totalTime / 3600.0));
        System.out.printf("Avg Free Time per Counter: %.2fs\n", totalFree / all.size());
    }
}

    
    
    
    