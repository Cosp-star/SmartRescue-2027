public abstract class Identifier {
    private final int ID;
    private static int nextInt = 0;

    public Identifier(){
        this.ID = nextInt++;
    }

    public int getID(){
        return this.ID;
    }


}
