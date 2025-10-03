package exceptions.money.exceptions;

import exceptions.money.wallet.Wallet;

public class NotEnoughMoneyException extends Exception {

    private Wallet wallet;

    public NotEnoughMoneyException(Wallet wallet) {
        this.wallet = wallet;
    }

    @Override
    public String getMessage() {
        return "Not enough money in the wallet. Current balance: " + wallet.getMoney();
    }

}
