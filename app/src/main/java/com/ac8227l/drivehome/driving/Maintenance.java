package com.ac8227l.drivehome.driving;
public final class Maintenance {
 public long id,performedAt,dueAt;public double km,cost,dueKm=Double.NaN;public String name="",workshop="",notes="";
 public void validate(){if(name.trim().isEmpty()||name.length()>200||performedAt<0||dueAt<0||!Double.isFinite(km)||km<0||!Double.isFinite(cost)||cost<0||(!Double.isNaN(dueKm)&&(!Double.isFinite(dueKm)||dueKm<0))||workshop.length()>200||notes.length()>2000)throw new IllegalArgumentException("Mantenimiento inválido");}
 public String status(long now,double vehicleKm){if((dueAt>0&&now>=dueAt)||(Double.isFinite(dueKm)&&Double.isFinite(vehicleKm)&&vehicleKm>=dueKm))return "Vencido";if(dueAt==0&&!Double.isFinite(dueKm))return "Sin vencimiento";if(Double.isFinite(dueKm)&&!Double.isFinite(vehicleKm)&&dueAt==0)return "Kilometraje no disponible";return "Programado";}
}
