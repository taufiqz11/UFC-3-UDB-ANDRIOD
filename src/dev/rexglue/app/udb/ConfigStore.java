// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Conservative scalar editor. Never overwrites unrelated settings, tables or the initial backup. */
final class ConfigStore {
    private final File file;
    ConfigStore(File file){this.file=file;}
    static String read(File f) throws IOException {
        if(!f.exists())return "";
        if(!f.isFile()||f.length()>8*1024*1024)throw new IOException("Unsupported settings file");
        return new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8);
    }
    static void write(File f,String v) throws IOException {
        File parent=f.getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Cannot create "+parent);
        Path t=Files.createTempFile(parent.toPath(),".udb-",".tmp");
        try{
            Files.write(t,v.getBytes(StandardCharsets.UTF_8));
            try{Files.move(t,f.toPath(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(t,f.toPath(),StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(t);}
    }
    private static final Pattern ASSIGN=Pattern.compile("^([ \\t]*)([A-Za-z0-9_-]+)([ \\t]*=[ \\t]*)(.*)$");
    private static final Pattern SAFE=Pattern.compile("(?:true|false|[-+]?[0-9]+(?:\\.[0-9]+)?|\"[A-Za-z0-9_-]+\")");
    static int comment(String s) throws IOException{
        char quote=0;boolean esc=false;
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(esc){esc=false;continue;}
            if(quote=='"'&&c=='\\'){esc=true;continue;}
            if(quote!=0){if(c==quote)quote=0;continue;}
            if(c=='"'||c=='\'')quote=c;
            else if(c=='#')return i;
        }
        if(quote!=0)throw new IOException("Multiline or malformed setting; not changed");
        return s.length();
    }
    static String value(String doc,String key)throws IOException{
        String[] lines=doc.replaceFirst("^\uFEFF","").split("\\r?\\n",-1);String found=null;
        for(String l:lines){
            if(l.trim().startsWith("["))break;
            Matcher m=ASSIGN.matcher(l);if(m.matches()&&m.group(2).equals(key)){
                if(found!=null)throw new IOException("Duplicate setting: "+key);
                found=m.group(4).substring(0,comment(m.group(4))).trim();
            }
        }return found;
    }
    static String change(String doc,String key,String raw)throws IOException{
        if(!key.matches("[A-Za-z0-9_-]+")||!SAFE.matcher(raw).matches())throw new IOException("Invalid setting");
        String bom=doc.startsWith("\uFEFF")?"\uFEFF":"";
        String s=doc.substring(bom.length());String eol=s.contains("\r\n")?"\r\n":"\n";
        String[] lines=s.split("\\r?\\n",-1);
        ArrayList<String> out=new ArrayList<>();boolean table=false,seen=false;
        for(String l:lines){
            String trim=l.trim();
            if(!table&&trim.startsWith("[")){if(!seen){out.add(key+" = "+raw);seen=true;}table=true;}
            if(!table&&!trim.isEmpty()&&!trim.startsWith("#")){
                Matcher m=ASSIGN.matcher(l);
                if(!m.matches())throw new IOException("Complex TOML syntax; kept original");
                String val=m.group(4);int hash=comment(val);String old=val.substring(0,hash).trim();
                // Reject multiline arrays, inline tables and multiline strings; don't create keys inside them.
                if(old.startsWith("'''")||old.startsWith("\"\"\"")||old.startsWith("[")&&!old.endsWith("]")||old.startsWith("{")&&!old.endsWith("}"))
                    throw new IOException("Complex TOML value; kept original");
                if(m.group(2).equals(key)){
                    if(seen)throw new IOException("Duplicate setting: "+key);
                    if(!SAFE.matcher(old).matches()&&!old.matches("'[A-Za-z0-9_-]+'"))throw new IOException("Unrecognized existing setting; kept original");
                    l=m.group(1)+key+m.group(3)+raw+(hash<val.length()?" "+val.substring(hash):"");seen=true;
                }
            }out.add(l);
        }
        if(!seen){if(out.size()>0&&out.get(out.size()-1).isEmpty())out.remove(out.size()-1);out.add(key+" = "+raw);out.add("");}
        return bom+String.join(eol,out);
    }
    String get(String key)throws IOException{return value(read(file),key);}
    File backup(){return new File(file.getParentFile(),file.getName()+".udb-stable");}
    void set(String key,String raw)throws IOException{
        String old=read(file);String next=change(old,key,raw);
        if(next.equals(old))return;
        if(file.exists()&&!backup().exists())Files.copy(file.toPath(),backup().toPath());
        write(file,next);
    }
    void restore()throws IOException{
        if(!backup().isFile())throw new IOException("No backup yet");
        write(file,read(backup()));
    }
    static String quoted(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\"";}
}
