package com.ac8227l.drivehome;
/** Visible defaults and capacity shared by rendering and both customization entry points. */
final class HomeWidgetRules {
 static String[] defaults(int theme){switch(theme){case 8:return new String[]{"speed","today","fuel","average","maintenance"};case 9:case 13:return new String[]{"speed","odometer","fuel","maintenance","today","compass"};case 10:return new String[]{"odometer","fuel","maintenance"};case 11:return new String[]{"today","odometer","fuel","duration"};case 12:return new String[]{"today"};default:return new String[0];}}
 static int capacity(int theme){return theme<7?10:theme==7?2:theme==8?5:theme==9?6:theme==10?3:theme==11?4:theme==12?1:10;}
}
