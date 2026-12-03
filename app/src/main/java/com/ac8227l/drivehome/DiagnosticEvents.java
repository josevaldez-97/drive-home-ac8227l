package com.ac8227l.drivehome;
import java.util.ArrayDeque;
/** Process-local bounded error codes. No metadata, throwable text, identifiers or disk writes. */
final class DiagnosticEvents {
 enum Code { MEDIA_ACCESS, MEDIA_COMMAND, GPS_ACCESS, GPS_TIMEOUT, REPORT_EXPORT }
 private static final ArrayDeque<Code> recent=new ArrayDeque<>();
 static synchronized void record(Code code){if(recent.peekLast()==code)return;if(recent.size()==8)recent.removeFirst();recent.addLast(code);}
 static synchronized String describe(){return recent.isEmpty()?"ninguno registrado en este proceso":recent.toString();}
}
