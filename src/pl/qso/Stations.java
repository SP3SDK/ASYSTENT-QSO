package pl.qso;
import java.util.*;
import org.json.JSONObject;
import java.io.IOException;
final class Stations{
 static void parse(byte[] bytes,JSONObject dest,int min)throws Exception{
  String s=new String(bytes,"UTF-8");
  if(s.contains("\uFFFD"))s=new String(bytes,"windows-1250");
  boolean quote=false;int sign=-1,town=-1,count=0,cols=0;
  List<String> row=new ArrayList<>();StringBuilder cell=new StringBuilder();
  for(int i=0;i<=s.length();i++){
   char ch=i==s.length()?'\n':s.charAt(i);
   if(ch=='"'){if(quote&&i+1<s.length()&&s.charAt(i+1)=='"'){cell.append(ch);i++;}else quote=!quote;}
   else if(!quote&&(ch==';'||ch=='\n')){
    row.add(cell.toString().trim());cell.setLength(0);
    if(row.size()>80)throw new IOException();
    if(ch!='\n')continue;
    if(cols==0){
     cols=row.size();sign=row.indexOf("call_sign");town=Math.max(row.indexOf("station_location"),row.indexOf("station_city"));
     if(sign<0||town<0)throw new IOException();
    }else if(row.size()==cols){
     String key=row.get(sign).toUpperCase(Locale.ROOT),city=row.get(town);
     if(key.matches("[A-Z0-9/]{3,20}")&&city.length()<160){dest.put(key,city);count++;}
    }else if(row.size()>1||!row.get(0).isEmpty())throw new IOException();
    row.clear();
   }else cell.append(ch);
  }
  if(quote||count<min)throw new IOException();
 }
}
