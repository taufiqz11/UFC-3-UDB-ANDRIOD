// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;
final class Options {
 static final class Row {
  final String key,name,description; final String[] labels,values;
  Row(String k,String n,String d,String labels,String values){key=k;name=n;description=d;this.labels=labels.split("\\|");this.values=values.split("\\|");if(this.labels.length!=this.values.length)throw new IllegalArgumentException(k);}
  String display(String raw){if(raw==null)return "Game / pack default";for(int i=0;i<values.length;i++){if(values[i].equals(raw)||values[i].equals(raw.replace("'","\"")))return labels[i];try{if(Double.parseDouble(values[i])==Double.parseDouble(raw))return labels[i];}catch(NumberFormatException e){}}return raw;}
 }
 static Row r(String k,String n,String d,String l,String v){return new Row(k,n,d,l,v);}
 static Row b(String k,String n,String d){return r(k,n,d,"Off|On","false|true");}
 static final Row[] GRAPHICS={
 r("ufc3_native_scale","Render resolution","Higher resolutions increase GPU load.","Game default|720p|900p|1080p|1440p","0.0|1.0|1.25|1.5|2.0"),
 r("ufc3_native_upscale","Upscaling","Native bilinear or AMD FSR 1.","Bilinear|FSR Auto|FSR","\"bilinear\"|\"auto\"|\"fsr\""),
 r("ufc3_native_sharpness","FSR sharpness","Only applies to FSR.","Soft|Low|Medium|High|Maximum","2.0|1.5|1.0|0.5|0.0"),
 r("bd_aspect_ratio","Aspect ratio","Match the game or display.","16:9|4:3|16:10|21:9|32:9|Match display|Stretch","0|1|2|3|4|5|6"),
 r("bd_msaa","MSAA","Device support limits available samples. Expensive at high resolution.","Off|2x|4x|8x","0|2|4|8"),
 r("bd_anisotropy","Texture filtering","Anisotropy level.","Off|2x|4x|8x|16x","0|2|4|8|16"),
 r("bd_supersampling","Supersampling","2x is expensive; leave unchanged for stability.","Off|2x","1|2"),
 r("bd_shadow_dimension","Shadow resolution","Shadow map dimensions.","512|1024|2048|4096|8192","512|1024|2048|4096|8192"),
 r("bd_shadow_distance","Shadow distance","Multiplier.","1x|2x|3x|4x","1.0|2.0|3.0|4.0"),
 r("bd_post_quality","Post-processing quality","Bloom / depth of field resolution.","Half|Full|High","0|1|2"),
 r("bd_reflection_quality","Reflections","Reflection scale.","Stock|Render scale|Supersampled","0|1|2"),
 r("bd_dof_strength","Depth of field strength","Blur intensity.","Off|25%|50%|75%|Stock","0.0|0.25|0.5|0.75|1.0"),
 b("ufc3_no_dof","Disable depth of field","Overrides blur."),
 b("ufc3_no_bloom","Disable bloom","May not affect fights."),
 b("ufc3_steady_skin_light","Steady skin lighting","Controls lighting in clinch and ground cameras."),
 b("ufc3_photo_mode","Photo mode","L3 + R3 in a fight.")};
 static final Row[] PERFORMANCE={
 b("bd_vsync","Vertical sync","Display synchronization."),
 r("ufc3_adaptive_step","Adaptive game speed","Maintains game speed when rendering falls behind. Auto is recommended.","Auto|On|Off","\"auto\"|\"on\"|\"off\""),
 r("ufc3_fps_limit","Host frame cap","Rendering cap, not a gameplay speed unlock.","30 FPS|60 FPS","30|60"),
 b("ufc3_cutscene_60","60 FPS cutscenes","Experimental: disable if entrances misbehave."),
 b("bd_pso_precache","Pipeline precache","Compile pipelines during loads."),
 r("ufc3_native_texture_pool_mb","Texture pool","Advanced memory budget. Preserve the stable value unless necessary.","32 MB|64 MB|128 MB|256 MB","32|64|128|256")};
 static final Row[] GAMEPLAY={
 r("ufc3_cut_rate","Gloved cuts","Dream pack combat modifier.","Stock|Slightly more|More|Lots","1.0|1.5|2.0|4.0"),
 r("ufc3_bleed_rate","Gloved bleeding","Dream pack combat modifier.","Stock|Slightly more|More|Lots","1.0|1.5|2.0|4.0"),
 r("ufc3_bk_cut_rate","Bare knuckle cuts","Dream pack combat modifier.","Stock|Some|More|Lots|Most","1.0|1.5|2.0|3.0|5.0"),
 r("ufc3_bk_bleed_rate","Bare knuckle bleeding","Dream pack combat modifier.","Stock|Some|More|Lots|Most","1.0|1.5|2.0|3.0|5.0"),
 r("ufc3_career_fights","Career length","Returning to 48 after exceeding 48 may retire your career at the next fight.","48 (stock)|96|144|192","48|96|144|192")};
 static final Row[] CHEATS={
 b("ufc3_unlock_all","Unlock everything","Does not directly edit your save."),
 b("ufc3_free_unlock_points","Free unlock shop items","Game unlocks."),
 b("ufc3_caf_max_points","Maximum created fighter stats","Does not apply to career mode."),
 b("ufc3_career_auto_training","Career auto training","Award top training grade.")};
 static final Row[] MODS={
 b("mods_enabled","Load mods folder","Off uses stock game data. Restart required."),
 r("ufc3_roster_cap","Roster capacity","Large rosters use more memory.","Stock 600|1024|2048|4096","0|1024|2048|4096"),
 b("ufc3_fighter_kits","Fighter kits","Dream pack customization."),
 b("ufc3_skin_material","Fighter skin material","Dream pack material overrides."),
 b("ufc3_fighter_lighting","Fighter lighting","Dream pack lighting."),
 b("ufc3_arena_lighting","Arena lighting","Dream pack venue lighting."),
 b("ufc3_pride_show","PRIDE presentation","Dream pack presentation."),
 b("ufc3_gp_opening","Grand Prix opening","Dream pack opening ceremony."),
 b("ufc3_gp_directed","Grand Prix directed cameras","Dream pack opening."),
 b("ufc3_gp_models","Grand Prix fighter models","Dream pack opening."),
 b("ufc3_gp_long","Grand Prix extended opening","Dream pack opening."),
 b("ufc3_event_options","Event mode options","Dream pack event options."),
 b("ufc3_exhibition_unified_dlc","Unified DLC fighters","Dream pack roster options.")};
 static final Row[] SOUND={b("ufc3_fighter_music","Custom walkout music","Uses files in mods/music."),b("ufc3_menu_jukebox","Custom menu playlist","Uses menu_playlist.toml.")};
}
