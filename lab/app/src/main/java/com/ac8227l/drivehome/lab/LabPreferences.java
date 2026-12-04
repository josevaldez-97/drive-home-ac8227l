package com.ac8227l.drivehome.lab;
import android.content.Context;
import android.content.SharedPreferences;
public final class LabPreferences {
    private final SharedPreferences preferences;
    public LabPreferences(Context c){preferences=c.getSharedPreferences("jancar_lab_private",Context.MODE_PRIVATE);}
    public String skin(){String s=preferences.getString("skin","reference");return "split".equals(s)?s:"reference";}
    public void skin(String value){if(!"reference".equals(value)&&!"split".equals(value))throw new IllegalArgumentException("skin");preferences.edit().putString("skin",value).apply();}
    public boolean night(){return preferences.getBoolean("night",false);}
    public void night(boolean value){preferences.edit().putBoolean("night",value).apply();}
}
