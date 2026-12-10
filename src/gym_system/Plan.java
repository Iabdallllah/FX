package gym_system;

/**
 * Model class representing a row in the PLANS table.
 */
public class Plan {

    private int planId;
    private String planName;
    private int durationMonths;
    private double price;

    public Plan(int planId, String planName, int durationMonths, double price) {
        this.planId = planId;
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return planId + " - " + planName + " (" + String.format("%.0f", price) + " EGP)";
    }
}
