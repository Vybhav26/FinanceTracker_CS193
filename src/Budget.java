import java.util.ArrayList;

public class Budget{

    private double monthlyLimit;
    private ArrayList<String> categoryNames;
    private ArrayList<Double> categoryLimits;

    public Budget(double monthlyLimit){
        setMonthlyLimit(monthlyLimit);
        categoryNames = new ArrayList<>();
        categoryLimits = new ArrayList<>();
    }

    public double getMonthlyLimit(){
        return monthlyLimit;
    }

    public void setMonthlyLimit(double monthlyLimit){
        if(Double.isNaN(monthlyLimit) || Double.isInfinite(monthlyLimit) || monthlyLimit <= 0){
            throw new IllegalArgumentException("Budget must be a positive number.");
        }
        this.monthlyLimit = monthlyLimit;
    }

    public void setCategoryLimit(String category, double limit){
        if(category == null || category.trim().isEmpty()){
            throw new IllegalArgumentException("Category is required.");
        }
        if(Double.isNaN(limit) || limit <= 0){
            throw new IllegalArgumentException("Category limit must be a positive number.");
        }

        int index = findCategory(category);

        if(index >= 0){
            categoryLimits.set(index, limit);
        }else{
            categoryNames.add(category.trim().toLowerCase());
            categoryLimits.add(limit);
        }
    }

    public int getCategoryCount(){
        return categoryNames.size();
    }

    public String getCategoryName(int index){
        return categoryNames.get(index);
    }

    // Returns 0 if the category has no limit
    public double getCategoryLimit(String category){
        int index = findCategory(category);

        if(index == -1){
            return 0;
        }
        return categoryLimits.get(index);
    }

    // Position of the category in the lists, or -1 if it isn't there
    private int findCategory(String category){
        String name = category.trim().toLowerCase();

        for(int i = 0; i < categoryNames.size(); i++){
            if(categoryNames.get(i).equals(name)){
                return i;
            }
        }
        return -1;
    }

    // Returns "On Track", "Near Limit", "At Limit", or "Over Budget"
    public String getStatus(double spent, double limit){
        // Round to whole cents so 0.1 + 0.2 still equals 0.3
        double spentCents = Math.round(spent * 100.0);
        double limitCents = Math.round(limit * 100.0);

        if(spentCents > limitCents){
            return "Over Budget";
        }
        if(spentCents == limitCents){
            return "At Limit";
        }
        if(spentCents >= limitCents * 0.75){
            return "Near Limit";
        }
        return "On Track";
    }
}