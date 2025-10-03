package exceptions.money.wallet;

import exceptions.money.exceptions.EmptyWalletException;
import exceptions.money.exceptions.NotEnoughMoneyException;

public class Wallet {

    private int money;

    public Wallet() {
        System.out.println("Wallet created");
    }

    public Wallet(int countOfMoney) {
        this.money = countOfMoney;
    }

    public int getMoney() {
        return money;
    }

    public int putMoney(int countOfMoney) {
        return this.money += countOfMoney;
    }

    public int takeMoney(int countOfMoney) throws NotEnoughMoneyException, EmptyWalletException {
        if (isEmpty()) {
            throw new EmptyWalletException();
        }
        if ((this.money - countOfMoney) < 0) {
            throw new NotEnoughMoneyException(this);
        }
        return this.money -= countOfMoney;
    }

    public boolean isEmpty() {
        return this.money == 0;
    }

}
