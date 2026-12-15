package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;

/** Dialogs over the C2 catalog. Only explicit commands write. */
final class CustomFaceGallery {
    interface Command { void run() throws JSONException, IOException; }
    interface NameCommand { void run(String name) throws JSONException, IOException; }

    private final NativeDriveActivity owner;
    private final CustomFaceStore store;
    private final Runnable previous;

    CustomFaceGallery(NativeDriveActivity owner) { this(owner,null); }

    CustomFaceGallery(NativeDriveActivity owner,Runnable previous) {
        this.owner=owner;
        this.previous=previous;
        store=new CustomFaceStore(owner);
    }

    void show() { attempt(this::showCatalog); }

    private void showCatalog() throws JSONException {
        List<CustomFaceStore.Face> faces=store.list();
        CustomFaceStore.Face active=store.active();
        List<String> names=new ArrayList<>();
        for(CustomFaceStore.Face face:faces)
            names.add(face.name+(active!=null&&active.id.equals(face.id)?" · Activa":""));
        names.add("Recuperar carátula eliminada");
        if(active!=null)names.add("Volver a la carátula anterior");
        AlertDialog catalog=NativeUi.dialog(owner).setTitle("Carátulas personalizadas")
                .setItems(names.toArray(new String[0]),(d,index)->attempt(()->{
                    if(index<faces.size()) options(store.open(faces.get(index).id));
                    else if(index==faces.size()) trash();
                    else {
                        owner.selectCustomFace(null);
                    }
                })).setNegativeButton(previous==null?"Cerrar":"Volver",(d,n)->{
                    if(previous!=null)previous.run();
                }).show();
        if(previous!=null)catalog.setOnCancelListener(d->previous.run());
        track(catalog);
    }

    private void options(CustomFaceStore.Face face) {
        if(face==null){error("La copia ya no está disponible");return;}
        AlertDialog panel=NativeUi.dialog(owner).setTitle(face.name)
                .setItems(new String[]{"Abrir en el editor","Activar","Duplicar","Renombrar","Eliminar copia"},(d,index)->attempt(()->{
                    switch(index) {
                        case 0: owner.openCustomFaceFromGallery(face,this::show); break;
                        case 1: owner.selectCustomFace(face.id); break;
                        case 2: name(owner,"Duplicar carátula",face.name+" · copia",value->{
                            store.duplicate(face.id,value); show();
                        }); break;
                        case 3: name(owner,"Renombrar carátula",face.name,value->{
                            store.rename(face.id,face.revision,value); show();
                        }); break;
                        case 4: track(NativeUi.dialog(owner).setTitle("Eliminar copia")
                                .setMessage("«"+face.name+"» pasará a Recuperar. Si está activa, volverá la carátula anterior.")
                                .setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(dialog,which)->attempt(()->{
                                    CustomFaceStore.Face current=store.active();
                                    store.delete(face.id,face.revision);
                                    if(current!=null&&current.id.equals(face.id))owner.home();
                                    show();
                                })).show()); break;
                        default: break;
                    }
                })).setNegativeButton("Volver",(d,i)->show()).show();
        panel.setOnCancelListener(d->show());
        track(panel);
    }

    private void trash() throws JSONException {
        List<CustomFaceStore.Face> deleted=store.deleted();
        String[] names=new String[deleted.size()];
        for(int i=0;i<names.length;i++)names[i]=deleted.get(i).name;
        AlertDialog.Builder dialog=NativeUi.dialog(owner).setTitle("Recuperar carátula")
                .setNegativeButton("Volver",(d,i)->show());
        if(names.length==0)dialog.setMessage("No hay copias eliminadas.");
        else dialog.setItems(names,(d,index)->track(NativeUi.dialog(owner)
                .setTitle("Recuperar «"+names[index]+"»")
                .setMessage("La carátula volverá a la lista sin cambiar el HOME activo.")
                .setNegativeButton("Cancelar",null).setPositiveButton("Recuperar",(confirmed,button)->attempt(()->{
                    store.recover(deleted.get(index).id);show();
                })).show()));
        AlertDialog panel=dialog.show();
        panel.setOnCancelListener(d->show());
        track(panel);
    }

    static AlertDialog name(NativeDriveActivity owner,String title,String initial,NameCommand action) {
        EditText input=new EditText(owner);
        input.setSingleLine(true);
        input.setHint("Nombre de la carátula");
        input.setText(initial);
        AlertDialog dialog=NativeUi.dialog(owner).setTitle(title).setView(input)
                .setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try {
                action.run(input.getText().toString());
                dialog.dismiss();
            } catch(JSONException|IOException invalid) {
                input.setError(invalid.getMessage());
            }
        });
        owner.trackCustomFaceDialog(dialog);
        return dialog;
    }

    private void track(AlertDialog dialog) { owner.trackCustomFaceDialog(dialog); }
    private void error(String detail) { Toast.makeText(owner,detail,Toast.LENGTH_LONG).show(); }
    private void attempt(Command command) {
        try { command.run(); }
        catch(JSONException|IOException invalid) { error("No se pudo completar la operación · "+invalid.getMessage()); }
    }
}
