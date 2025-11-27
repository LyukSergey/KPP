package turniket.passes;

public class RegularPass extends MetroPass {
    private int amountOfMoney;


    public RegularPass(int amountOfMoney, int uuid, int idHolder) {
//        super(uuid, idHolder);
        this.amountOfMoney = amountOfMoney;
    }

    public int getAmountOfMoney() {
        return amountOfMoney;
    }

    public void setAmountOfMoney(int amountOfMoney) {
        this.amountOfMoney = amountOfMoney;
    }
}
