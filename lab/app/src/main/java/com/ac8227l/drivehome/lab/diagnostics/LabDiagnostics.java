package com.ac8227l.drivehome.lab.diagnostics;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
/** Bounded in-memory log. Does not persist titles, device identifiers or credentials. */
public final class LabDiagnostics {
    private final ArrayDeque<String> events=new ArrayDeque<>();
    public void record(String event){if(events.size()==40)events.removeFirst();events.addLast(event);}
    public List<String> events(){return new ArrayList<>(events);}
    public String summary(){Runtime r=Runtime.getRuntime();return "Heap JVM/proceso: "+((r.totalMemory()-r.freeMemory())/1024)+" KiB\nNo equivale a PSS en la autoradio.\n"+String.join("\n",events);}
}
