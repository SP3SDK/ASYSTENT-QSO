import xdsopl.robot36.Receiver;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.Base64;
public class Radio{
 public static void main(String[] args)throws Exception{
  Receiver rx=new Receiver(48000);
  short[] samples=new short[960];float[] block=new float[960];byte[] raw=new byte[1920];
  long last=0;
  while(System.in.readNBytes(raw,0,raw.length)==raw.length){
   for(int i=0;i<960;i++)samples[i]=(short)((raw[2*i]&255)|(raw[2*i+1]<<8));
   boolean done=rx.accept(samples,block);
   int line=rx.image.line,h=rx.image.height,w=rx.image.width;
   long now=System.currentTimeMillis();
   if(line<=0||(!done&&now-last<600))continue;
   last=now;BufferedImage image=new BufferedImage(w,Math.min(line,h),BufferedImage.TYPE_INT_RGB);
   image.setRGB(0,0,w,image.getHeight(),rx.image.pixels,0,w);
   ByteArrayOutputStream buf=new ByteArrayOutputStream();ImageIO.write(image,done?"png":"jpg",buf);
   System.out.println((done?"D":"P")+"|"+rx.mode()+"|"+line+"|"+h+"|"+Base64.getEncoder().encodeToString(buf.toByteArray()));
   if(done)rx.consumed();
  }
 }
}
