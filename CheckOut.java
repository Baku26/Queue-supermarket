import java.util.Queue;
import java.util.LinkedList;

public class CheckOut {
 
    String type;
    Queue<Customer> queue = new LinkedList<>(); 
    int busyTil = 0;
    int totalWaitTime = 0;
    int customerServed = 0;
    int itemProcessed = 0;
    int maxQueueLength = 0;
    int totalFreeTime = 0;
    
    public CheckOut(String type) {
        this.type = type;
        
    }
    public void updateMaxQueue() {
        if(queue.size() > maxQueueLength) maxQueueLength = queue.size();
        
    }
}