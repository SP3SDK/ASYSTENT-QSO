package pl.qso;
import android.content.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.database.*;
import java.io.*;
public final class Photo extends ContentProvider {
 static final Uri URI=Uri.parse("content://pl.qso.asystent.capture/capture.jpg");
 public boolean onCreate(){return true;}
 public String getType(Uri u){return "image/jpeg";}
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
  if(!URI.equals(u))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(new File(getContext().getCacheDir(),"capture.jpg"),ParcelFileDescriptor.parseMode(mode));
 }
 public Cursor query(Uri u,String[] p,String w,String[] a,String o){
  MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
  c.addRow(new Object[]{"capture.jpg",new File(getContext().getCacheDir(),"capture.jpg").length()});return c;
 }
 public Uri insert(Uri u,ContentValues v){return null;}
 public int delete(Uri u,String w,String[] a){return 0;}
 public int update(Uri u,ContentValues v,String w,String[] a){return 0;}
}
