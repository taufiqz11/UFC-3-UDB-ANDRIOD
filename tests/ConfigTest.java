package dev.rexglue.app.udb;
import java.nio.file.*;
import java.io.*;
public class ConfigTest{
 static void require(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  String s="\uFEFF# config\r\nufc3_native_scale = 1.0 # stable\r\nunknown = \"#value\"\r\n[other]\r\nufc3_native_scale = 5.0\r\n";
  String n=ConfigStore.change(s,"ufc3_native_scale","1.25");
  require(n.contains("1.25 # stable")&&n.contains("[other]\r\nufc3_native_scale = 5.0")&&n.startsWith("\uFEFF"));
  require(ConfigStore.value(n,"ufc3_native_scale").equals("1.25"));
  n=ConfigStore.change(n,"bd_vsync","true");require(n.indexOf("bd_vsync")<n.indexOf("[other]"));
  try{ConfigStore.change("foo = [\n1,\n2]\n","bd_vsync","true");throw new AssertionError();}catch(IOException expected){}
  try{ConfigStore.change("bd_vsync=true\nbd_vsync=false\n","bd_vsync","true");throw new AssertionError();}catch(IOException expected){}
  File f=Files.createTempDirectory("udbtest").resolve("ufc3.toml").toFile();ConfigStore.write(f,s);ConfigStore cfg=new ConfigStore(f);cfg.set("bd_vsync","true");require(ConfigStore.read(cfg.backup()).equals(s));cfg.set("bd_vsync","false");cfg.restore();require(ConfigStore.read(f).equals(s));
  for(Options.Row[] section:new Options.Row[][]{Options.GRAPHICS,Options.PERFORMANCE,Options.GAMEPLAY,Options.CHEATS,Options.MODS,Options.SOUND})for(Options.Row row:section)for(String v:row.values){require(ConfigStore.value(ConfigStore.change("",row.key,v),row.key).equals(v));}
  System.out.println("Config tests passed.");
 }
}
