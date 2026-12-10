package gym_system;

/**
 * Model class representing a row in the MEMBERS table.
 */
public class Member {

    private int memberId;
    private String name;
    private String phone;
    private String gender;
    private int planId;
    private int trainerId;
    private String status;

    public Member(int memberId, String name, String phone, String gender, int planId, int trainerId, String status) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.gender = gender;
        this.planId = planId;
        this.trainerId = trainerId;
        this.status = status;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
