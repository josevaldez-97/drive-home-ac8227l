package com.ac8227l.drivehome;
/** Keep legacy numeric IDs unchanged until a user explicitly selects another style. */
final class SpeedStyleCatalog {
 static final int[] ACTIVE={1,4,7,3};
 private static final String[] LEGACY={"Digital anterior","Jancar inspirado","Circular anterior","Digital Minimalista","Sport Digital","Sport Racing anterior","Semi Digital anterior","Classic Premium"};
 static String label(int id){return "GPS: "+(id>=0&&id<LEGACY.length?LEGACY[id]:"Jancar inspirado");}
 static int next(int id){for(int i=0;i<ACTIVE.length;i++)if(ACTIVE[i]==id)return ACTIVE[(i+1)%ACTIVE.length];return ACTIVE[0];}
 private SpeedStyleCatalog(){}
}
