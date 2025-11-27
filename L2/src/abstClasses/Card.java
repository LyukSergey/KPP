package abstClasses;

public abstract class Card {

    public abstract double getЗаборгованість();

    public double getЗагальнаЗаборгованість(Card[] animals) {
        double count = 0;
        for (Card card : animals) {
            count = count + card.getЗаборгованість();
        }
        return count;
    }


}
