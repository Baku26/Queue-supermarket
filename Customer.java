import java.util.Random;

public class Customer {
    int arrivalTime;
    int items;
    int serviceStartTime;
    int waitTime;
   
    
    
    public Customer(int arrivalTime , int maxItems) {
        this.arrivalTime = arrivalTime;
        this.items = (int) (Math.random() * maxItems) + 1;
        this.serviceStartTime = items * 5;
    
       
        
 }

 
}