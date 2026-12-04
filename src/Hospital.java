public class Hospital extends Identifier{
    private String name;
    private int availableBeds;
    private int emergencyCapacity;
    private String medicalSpecialty;

    public Hospital(String name,
     int availableBeds,
     int emergencyCapacity,
     String medicalSpecialty){
        super();
        this.name = name;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.medicalSpecialty = medicalSpecialty;
     }

    public String getName(){
        return name;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }

    public String getMedicalSpecialty() {
        return medicalSpecialty;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAvailableBeds(int availableBeds) {
        this.availableBeds = availableBeds;
    }

    public void setEmergencyCapacity(int emergencyCapacity) {
        this.emergencyCapacity = emergencyCapacity;
    }

    public void setMedicalSpecialty(String medicalSpecialty) {
        this.medicalSpecialty = medicalSpecialty;
    }

    @Override
    public String toString() {
        return "Hospital [name=" + name + ", availableBeds=" + availableBeds + ", emergencyCapacity="
                + emergencyCapacity + ", medicalSpecialty=" + medicalSpecialty + "]";
    }
     
    
}
