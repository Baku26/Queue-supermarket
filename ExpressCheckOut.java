public class ExpressCheckOut extends CheckOut {
    private int itemLimit;
    
    public ExpressCheckOut(int limit) {
        super();
        this.itemLimit = limit;
    }
        public boolean useExpress(int customerItems) {
            return customerItems <= itemLimit;
        }
    }
