package turniket.exceptions;

public class RegularPassNotEnoughMoneyException extends Exception {

    public RegularPassNotEnoughMoneyException(String message) {
        super(message);
    }

    @Override
    public String getMessage() {
        return "RegularPassNotEnoughMoneyException: Недостатньо коштів на карті";
    }

}
