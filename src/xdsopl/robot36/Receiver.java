package xdsopl.robot36;
public final class Receiver {
 public final PixelBuffer image=new PixelBuffer(800,616);
 private final Decoder decoder;
 public Receiver(int rate){decoder=new Decoder(new PixelBuffer(640,128),image,"Raw",rate);}
 public String mode(){return decoder.currentMode.getName();}
 public boolean accept(short[] pcm,float[] block){
  for(int i=0;i<block.length;i++) block[i]=pcm[i]/32768f;
  decoder.process(block,0);
  return image.line>=image.height;
 }
 public void consumed(){image.line=-1;}
}
