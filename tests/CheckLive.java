package xdsopl.robot36;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
public class CheckLive {
 static final Receiver rx=new Receiver(48000);
 static short[] samples=new short[960];
 static float[] block=new float[960];
 static int pos,frames;
 static double phase;
 static void tone(int hz,int n)throws Exception{
  for(int j=0;j<n;j++){
   samples[pos++]=(short)(16000*Math.sin(phase));
   phase+=2*Math.PI*hz/48000;
   if(pos==960){
    pos=0;
    if(rx.accept(samples,block)){
     PixelBuffer img=rx.image;
     if(img.width!=320||img.line!=240||!rx.mode().equals("Robot 36 Color"))throw new AssertionError();
     BufferedImage a=new BufferedImage(320,240,BufferedImage.TYPE_INT_RGB);
     a.setRGB(0,0,320,240,img.pixels,0,320);
     ImageIO.write(a,"png",new File("build/decoded.png"));
     rx.consumed();frames++;
    }
   }
  }
 }
 public static void main(String[] args)throws Exception{
  tone(0,48000);if(frames!=0)throw new AssertionError();
  for(int repeat=0;repeat<2;repeat++){
   tone(1900,14400);tone(1200,480);tone(1900,14400);tone(1200,1440);
   for(int j=0;j<8;j++)tone((136&(1<<j))!=0?1100:1300,1440);
   tone(1200,1440);
   int[][] rgb={{255,255,255},{255,220,10},{20,248,211},{55,194,88},{216,70,212},{249,62,70},{30,65,215},{10,22,44}};
   for(int i=0;i<240;i++){
    tone(1200,432);tone(1500,144);
    for(int k=0;k<8;k++){int[] a=rgb[k];tone(1500+(int)((16+.257*a[0]+.504*a[1]+.098*a[2])*800/255),528);}
    tone(i%2==0?1500:2300,216);tone(1900,72);
    for(int k=0;k<8;k++){int[] a=rgb[k];double chroma=i%2==0?.439*a[0]-.368*a[1]-.071*a[2]:-.148*a[0]-.291*a[1]+.439*a[2];tone(1500+(int)((128+chroma)*800/255),264);}
   }
   tone(1900,48000);System.out.println("complete "+frames);
  }
  if(frames!=2)throw new AssertionError();
 }
}
