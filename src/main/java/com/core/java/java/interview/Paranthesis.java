package com.core.java.java.interview;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class Paranthesis {
    public static void main(String[] args) {
        String par = "{{()}(){}}";
        Stack<Character> parStack  = new  Stack<>();
        Map<Character, Character> parMap  = new HashMap<>();
        parMap.put('}','{');
        parMap.put(']','[');
        parMap.put(')','(');

        for(Character c : par.toCharArray()){
            if(!parStack.isEmpty() && parStack.peek()==parMap.get(c)) parStack.pop();
            else parStack.push(c);
        }
        if(parStack.isEmpty()) {
            System.out.println("Valid Paranthesis");
            int start=0, end =0;
            int openCount=0;
            for(Character c : par.toCharArray() ){
                if(parMap.containsValue(c)) {
                    start++;
                    openCount++;
                }
                if(openCount==2){
                    for(Map.Entry<Character, Character> pMap : parMap.entrySet()){
                        if(pMap.getValue()==c)
                            end = par.indexOf(pMap.getKey());
                    }
                    break;
                }
            }

            System.out.println(start+"----"+end);
            System.out.println(par.substring(0,start-1)+par.substring(end+1));
        }
        else System.out.println("Invalid Paranthesis");

    }
}
