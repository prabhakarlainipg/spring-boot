package com.core.java.java.interview;

import java.util.*;

public class Trip {
    public static void main(String[] args) {
        List<String> tripTickets = Arrays.asList("KOL-BOM", "BOM-DEL", "HYD-KOL");
        List<String> seq  = findSequence(tripTickets);

        System.out.println(seq);

    }

    private static List<String> findSequence(List<String> tripTickets) {

        String origin="" ;

        List<String> seq = new ArrayList<>();
        Map<String, String > routes = new HashMap<>();

        Set<String> destinations = new HashSet<>();
        for(String trip : tripTickets){
            String[] sd = trip.split("-");
            destinations.add(sd[1]);
            routes.put(sd[0], sd[1]);
        }
        for(Map.Entry<String, String> route : routes.entrySet()){
            if(!destinations.contains(route.getKey())){
               origin= route.getKey();
               System.out.println("Origin Found "+origin);
               break;
            }
        }
        while(routes.containsKey(origin)){
            seq.add(origin+"-"+routes.get(origin));
            origin = routes.get(origin);
        }

        return seq;

    }
}
