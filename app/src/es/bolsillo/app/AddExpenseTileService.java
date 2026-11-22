package es.bolsillo.app;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Opens the same quick-entry form on Xiaomi, Samsung and other Android devices. */
public final class AddExpenseTileService extends TileService {
 @Override public void onStartListening() {
  super.onStartListening();
  Tile tile=getQsTile();
  if(tile!=null){tile.setLabel("Añadir gasto");tile.setState(Tile.STATE_INACTIVE);tile.updateTile();}
 }
 @Override public void onClick() {
  super.onClick();
  if(isLocked()) unlockAndRun(this::openForm); else openForm();
 }
 private void openForm() {
  Intent intent=new Intent(this,MainActivity.class).setAction(Intent.ACTION_VIEW)
   .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  if(Build.VERSION.SDK_INT>=34){
   PendingIntent pending=PendingIntent.getActivity(this,0,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   startActivityAndCollapse(pending);
  }else startActivityAndCollapse(intent);
 }
}
