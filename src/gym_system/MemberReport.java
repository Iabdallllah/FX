package gym_system;

/**
 * Model class representing a joined row from MEMBERS, PLANS, and TRAINERS
 * for the Revenue & Summary Report screen.
 */
public class MemberReport {

    private int memberId;
    private String memberName;
    private String status;
    private String planName;
    private int durationMonths;
    private double price;
    private String trainerName;
    private String specialty;

    public MemberReport(int memberId, String memberName, String status, String planName,
                        int durationMonths, double price, String trainerName, String specialty) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.status = status;
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
        this.trainerName = trainerName;
        this.specialty = specialty;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
}
