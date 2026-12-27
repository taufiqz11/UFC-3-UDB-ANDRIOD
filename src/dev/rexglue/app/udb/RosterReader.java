// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Read installed disc/mod metadata; no game data is bundled. Individual slots are edited, not groups. */
final class RosterReader {
 static final String[] RATINGS={"Cardio","Speed","Strength","Footwork","Standing punches offense","Standing punches defense","Standing kicks offense","Standing kicks defense","Clinch striking offense","Clinch striking defense","Ground striking offense","Ground striking defense","Clinch grapple offense","Clinch grapple defense","Takedown offense","Takedown defense","Ground top offense","Ground top defense","Ground bottom offense","Ground bottom defense","Submission offense","Submission defense"};
 static final class Fighter{
  final int id; final String name; final int[] ratings; final int overall;
  Fighter(int id,String n,int[] r,int o){this.id=id;name=n;ratings=r;overall=o;}
  public String toString(){return name+"  •  "+id;}
 }
 static byte[] bytes(File f)throws IOException{if(!f.isFile()||f.length()>128*1024*1024)throw new IOException("Unreadable file: "+f.getName());return Files.readAllBytes(f.toPath());}
 static int u16(byte[] d,int p){return ((d[p]&255)<<8)|(d[p+1]&255);}
 static int i32(byte[] d,int p){return (u16(d,p)<<16)|u16(d,p+2);}
 static String name(byte[] d,int p,int n){int e=p;while(e<p+n&&d[e]!=0)e++;return new String(d,p,e-p,StandardCharsets.ISO_8859_1);}
 static byte[] leaf(byte[] d)throws IOException{
  int table=i32(d,8),base=i32(d,12),cur=0;
  for(String part:new String[]{"sys","plpm"}){
   int p=Math.addExact(table,Math.multiplyExact(40,cur)),n=i32(d,p),first=i32(d,p+36),found=-1;
   if(n<0||n>d.length/40||first<0)throw new IOException("Bad MPC table");
   for(int i=first;i<(long)first+n;i++){int pos=Math.addExact(table,Math.multiplyExact(40,i));if(name(d,pos+4,32).equals(part)){found=i;break;}}
   if(found<0)throw new IOException("Roster section not found");cur=found;
  }
  int p=Math.addExact(table,Math.multiplyExact(cur,40)),len=Math.multiplyExact(i32(d,p)&0xffffff,32),off=Math.addExact(base,i32(d,p+36));
  if(off<0||len<16||off>d.length-len)throw new IOException("Invalid roster length");
  return Arrays.copyOfRange(d,off,off+len);
 }
 static void names(File f,Map<Integer,String> out)throws IOException{
  if(!f.exists())return;byte[] d=bytes(f);int n=i32(d,0x20);
  if(n<0||n>d.length/12)throw new IOException("Bad name table");
  for(int g=0;g<n;g++){int p=0x28+12*g;if(i32(d,p)!=0x050C5D71)continue;int count=i32(d,p+4),off=i32(d,p+8);
   if(count<0||count>d.length/8||off<0)throw new IOException("Bad name group");
   for(int i=0;i<count;i++){int ep=Math.addExact(0x20+off,8*i),key=i32(d,ep),start=Math.addExact(0x20,i32(d,ep+4)),end=start;
    if(start<0||start>d.length-2)throw new IOException("Bad name offset");while(end+1<d.length&&(d[end]!=0||d[end+1]!=0))end+=2;
    out.put(key,new String(d,start,end-start,StandardCharsets.UTF_16BE));}
  }
 }
 static File pick(File root,String path,boolean mods){File m=new File(root,"mods/DAT/"+path);return mods&&m.isFile()?m:new File(root,"assets/DAT/"+path);}
 static List<Fighter> load(File root)throws IOException{
  try{
   boolean mods=!"false".equals(new ConfigStore(new File(root,"ufc3.toml")).get("mods_enabled"));
   byte[] plpm=leaf(bytes(pick(root,"static_x.mpc",mods)));Map<Integer,String> nm=new HashMap<>();
   names(pick(root,"ytx/EN/generic.ytx",mods),nm);names(pick(root,"ytx/EN/dlc.ytx",mods),nm);
   int count=i32(plpm,0);if(count<0||count>(plpm.length-16)/276)throw new IOException("Bad roster count");
   List<Fighter> res=new ArrayList<>();
   for(int i=0;i<count;i++){int o=16+i*276,id=u16(plpm,o);if(id==0||(u16(plpm,o+2)&0x8000)==0)continue;
    StringBuilder name=new StringBuilder();
    for(int k=0;k<3;k++){String a=nm.get(i32(plpm,o+8+4*k));if(a!=null&&!a.isEmpty()){if(name.length()>0)name.append(' ');name.append(a);}}
    if(name.length()==0)continue;
    int[] ratings=new int[22];for(int k=0;k<22;k++)ratings[k]=Math.min(100,plpm[o+0x30+k]&255);
    res.add(new Fighter(id,name.toString(),ratings,Math.min(100,plpm[o+0x109]&255)));
   }res.sort(Comparator.comparing(f->f.name.toLowerCase(Locale.ROOT)));return res;
  }catch(IndexOutOfBoundsException|ArithmeticException e){throw new IOException("Invalid roster metadata",e);}
 }
 static File edit(File root,Fighter f){return new File(root,"userdata/fighter_edits/"+f.id+".toml");}
 static int[] current(File root,Fighter f)throws IOException{
  String raw=ConfigStore.value(ConfigStore.read(edit(root,f)),"ratings");if(raw==null)return f.ratings.clone();
  if(!raw.startsWith("[")||!raw.endsWith("]"))throw new IOException("Existing edit is not supported");
  String[] parts=raw.substring(1,raw.length()-1).split(",");if(parts.length!=22)throw new IOException("Invalid rating list");
  int[] r=new int[22];try{for(int i=0;i<22;i++){r[i]=Integer.parseInt(parts[i].trim());if(r[i]<0||r[i]>100)throw new NumberFormatException();}}catch(NumberFormatException e){throw new IOException("Invalid existing rating",e);}return r;
 }
 static void save(File root,Fighter f,int[] ratings,int overall)throws IOException{
  if(ratings.length!=22||overall<0||overall>100)throw new IOException("Invalid ratings");
  for(int v:ratings)if(v<0||v>100)throw new IOException("Ratings must be 0–100");
  File dest=edit(root,f);String previous=ConfigStore.read(dest),ai=ConfigStore.value(previous,"ai_from");
  File bak=new File(dest.getParentFile(),dest.getName()+".udb-backup");
  if(dest.exists()&&!bak.exists())Files.copy(dest.toPath(),bak.toPath());
  String out="# Dream Battle fighter edit. Delete this file to restore stock.\nratings = "+Arrays.toString(ratings)+"\noverall = "+overall+"\n";
  if(ai!=null&&ai.matches("[0-9]+"))out+="ai_from = "+ai+"\n";
  ConfigStore.write(dest,out);
 }
}
