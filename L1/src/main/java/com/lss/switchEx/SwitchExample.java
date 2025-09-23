package com.lss.switchEx;

public class SwitchExample {

    public static void main(String[] args) {
        /*int a = switch (WEEK.OTHER) {
            case MONDAY -> 1;
            case TUESDAY -> 2;
            case WEDNESDAY -> 3;
            case THURSDAY -> 4;
            case FRIDAY -> 5;
            case SATURDAY -> 6;
            case SUNDAY -> 7;
            default -> throw new IllegalArgumentException(
                    "What day is today? I don`t know!");
        };

        System.out.println("Today is day number: " + a);*/

        System.out.println(getDayNumber(1));
    }

    public static WEEK getDayNumber(int day) {
        final WEEK week = switch (day) {
            case 1 -> WEEK.MONDAY;
            case 2 -> WEEK.THURSDAY;
            default -> throw new IllegalArgumentException(
                    "What day is today? I don`t know!");
        };
        return week;

    }

}


enum WEEK {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY,
    OTHER
};
