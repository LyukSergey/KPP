package abstClasses;

import java.util.ArrayList;

public class BankSystem {

    public static void main(String[] args) {
        final Card[] db = DB();
//        double totalDebt = new SuperCart(){}.getЗагальнаЗаборгованість(db);
//        System.out.println("Загальна заборгованість: " + totalDebt)

//        for (Card card : db) {
//            if(card instanceof PlainCard){
//                System.out.println(((PlainCard)card).getName());
//            }
//        }

        final Літуни flyableBirds = getFlyableBirds();
        flyableBirds.canFly();
        final ArrayList<String> objects = new ArrayList<String>();
        objects.add("String");
        objects.add("String2");
        System.out.println(objects);

        for (String s : objects) {
            System.out.println(s);
        }

    }






    private static Літуни getFlyableBirds() {
        return new Bird();
    }

    private static Card[] DB() {
        Card[] cards = new Card[3];
        cards[0] = new StCard();
        cards[1] = new PlainCard();
        cards[2] = new PrCard();
        return cards;
    }

}
