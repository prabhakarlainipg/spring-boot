package com.core.java.problems.arrays;

public class NumberRupeeConversion {

    static String[] ones = {
            "", "One", "Two", "Three", "Four", "Five",
            "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen",
            "Fifteen", "Sixteen", "Seventeen",
            "Eighteen", "Nineteen"
    };

    static String[] tens = {
            "", "", "Twenty", "Thirty", "Forty",
            "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };

    public static void main(String[] args) {
        Integer input = 12345;
        String output = convertToRepuee(input);
        System.out.println(output);
    }

    private static String convertToRepuee(Integer input) {

        if(input<20){
            return ones[input];
        }
        else if(input<100){
            return tens[input/10]+" "+ones[input%10];
        }else if(input<1000){
            return ones[input/100]+" Hundred "+convertToRepuee(input%100);
        }else if(input<100000){
            return convertToRepuee(input/1000)+" Thousand "+convertToRepuee(input%1000);
        }else if(input<10000000){
            return convertToRepuee(input/100000)+" Lakh "+convertToRepuee(input%100000);
        }
        return (convertToRepuee(input / 10000000) + " Crore "
                + convertToRepuee(input % 10000000)).trim();
    }
}
