package com.ac8227l.drivehome.lab.radio;
public interface RadioPort {
    enum Operation { PRESET_PREVIOUS, PRESET_NEXT, STEP_DOWN, STEP_UP, SEEK_DOWN, SEEK_UP }
    boolean available();
    boolean execute(Operation operation);
    RadioPort DISABLED=new RadioPort(){public boolean available(){return false;}public boolean execute(Operation o){return false;}};
}
