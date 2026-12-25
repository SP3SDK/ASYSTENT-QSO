package xdsopl.robot36;
public class CheckPD {
 static int rate=48000,pos; static double phase,exact;
 static float[] pcm=new float[960];
 static Receiver rx=new Receiver(rate); static PixelBuffer img=rx.image;static short[] shorts=new short[960];
 
 static void tone(int hz,double ms){
 int count=(int)(Math.round(exact+=ms*48)-pos);
 for(int j=0;j<count;j++){
 pcm[pos%960]=(float)(.45*Math.sin(phase));
 phase+=2*Math.PI*hz/rate;
 if(++pos%960==0){for(int k=0;k<960;k++)shorts[k]=(short)(32767*pcm[k]);rx.accept(shorts,pcm);}
 }}
 public static void main(String[] args){
 tone(1900,300);tone(1200,10);tone(1900,300);tone(1200,30);
 for(int j=0;j<8;j++)tone((95&(1<<j))!=0?1100:1300,30);
 tone(1200,30);
 for(int i=0;i<248;i++){tone(1200,20);tone(1500,2.08);
 int y=i<124?1600:2200;tone(y,121.6);tone(1900,121.6);tone(1900,121.6);tone(y,121.6);}
 tone(1900,800);
 int a=img.pixels[100*640+300]&255,b=img.pixels[400*640+300]&255;
 System.out.println(rx.mode()+" "+img.width+"x"+img.height+" lines "+img.line+" samples "+a+" "+b);
 if(!rx.mode().equals("PD 120")||img.line!=496||img.width!=640||b-a<100)throw new AssertionError();
 }}
