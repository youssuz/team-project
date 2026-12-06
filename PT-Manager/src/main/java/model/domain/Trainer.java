package model.domain;

public class Trainer {
    private String trainerId;
    private String introduction;
    private int careerYear;
    
    public Trainer() {
        super();
        // TODO Auto-generated constructor stub
    }
    public Trainer(String trainerId, String introduction, int careerYear) {
        super();
        this.trainerId = trainerId;
        this.introduction = introduction;
        this.careerYear = careerYear;
    }
    
    public String getTrainerId() {
        return trainerId;
    }
    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }
    public String getIntroduction() {
        return introduction;
    }
    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }
    public int getCareerYear() {
        return careerYear;
    }
    public void setCareerYear(int careerYear) {
        this.careerYear = careerYear;
    }
    @Override
    public String toString() {
        return "Trainer [trainerId=" + trainerId + ", introduction=" + introduction + ", careerYear=" + careerYear
                + "]";
    }
}
