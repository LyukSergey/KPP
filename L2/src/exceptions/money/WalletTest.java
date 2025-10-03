package exceptions.money;

import exceptions.money.exceptions.EmptyWalletException;
import exceptions.money.exceptions.NotEnoughMoneyException;
import exceptions.money.wallet.Wallet;

public class WalletTest {

    public static void main(String[] args) {
        Wallet wallet = new Wallet(100);
        System.out.println("Current balance: " + wallet.getMoney());
        wallet.putMoney(50);
        System.out.println("New balance: " + wallet.getMoney());
        try {
            wallet.takeMoney(300);
        } catch (NotEnoughMoneyException e) {
            System.out.println(e);
        } catch (EmptyWalletException e) {
            throw new RuntimeException(e);
        }
    }

}
