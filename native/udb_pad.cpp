// SPDX-License-Identifier: GPL-3.0-or-later
// Separate SDL virtual pad adapter. Never accesses game state, rendering or guest memory.
#include <jni.h>
#include <SDL3/SDL.h>
#include <algorithm>
#include <cmath>
#include <mutex>
#include <atomic>
#include <cstdint>

namespace {
struct State { unsigned buttons=0; float lx=0,ly=0,rx=0,ry=0,lt=0,rt=0; };
std::mutex state_lock;
State pending;
std::atomic<SDL_Joystick*> joystick{nullptr};
SDL_JoystickID device=0; // attach/stop on Android UI thread only
float finite(float x,float low,float high){return std::isfinite(x)?std::clamp(x,low,high):0.f;}
Sint16 stick(float x){return static_cast<Sint16>(finite(x,-1,1)*32767.f);}
Sint16 trigger(float x){return static_cast<Sint16>(std::lround(finite(x,0,1)*65535.f-32768.f));}
void set_state(State s){std::lock_guard<std::mutex> lock(state_lock);pending=s;}
static_assert(SDL_GAMEPAD_BUTTON_SOUTH==0 && SDL_GAMEPAD_BUTTON_EAST==1 &&
 SDL_GAMEPAD_BUTTON_WEST==2 && SDL_GAMEPAD_BUTTON_NORTH==3 &&
 SDL_GAMEPAD_BUTTON_BACK==4 && SDL_GAMEPAD_BUTTON_START==6 &&
 SDL_GAMEPAD_BUTTON_LEFT_STICK==7 && SDL_GAMEPAD_BUTTON_RIGHT_STICK==8 &&
 SDL_GAMEPAD_BUTTON_LEFT_SHOULDER==9 && SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER==10 &&
 SDL_GAMEPAD_BUTTON_DPAD_UP==11 && SDL_GAMEPAD_BUTTON_DPAD_DOWN==12 &&
 SDL_GAMEPAD_BUTTON_DPAD_LEFT==13 && SDL_GAMEPAD_BUTTON_DPAD_RIGHT==14,
 "V4.1 button ordering must match packaged SDL");
void SDLCALL update(void*) {
  SDL_Joystick* joy=joystick.load(std::memory_order_acquire);
  if(!joy) return;
  State p; { std::lock_guard<std::mutex> lock(state_lock);p=pending; }
  // SDL invokes this from its joystick update; no JNI or game calls from here.
  for(int i=0;i<=SDL_GAMEPAD_BUTTON_DPAD_RIGHT;++i)
    SDL_SetJoystickVirtualButton(joy,i,(p.buttons&(1u<<i))!=0);
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_LEFTX,stick(p.lx));
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_LEFTY,stick(p.ly));
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_RIGHTX,stick(p.rx));
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_RIGHTY,stick(p.ry));
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_LEFT_TRIGGER,trigger(p.lt));
  SDL_SetJoystickVirtualAxis(joy,SDL_GAMEPAD_AXIS_RIGHT_TRIGGER,trigger(p.rt));
}
}
extern "C" JNIEXPORT jint JNICALL
Java_dev_rexglue_app_udb_OverlayBridge_start(JNIEnv*,jclass) {
  if(!(SDL_WasInit(SDL_INIT_GAMEPAD)&SDL_INIT_GAMEPAD)) return 0;
  if(joystick.load()) return 1;
  if(SDL_GetVersion()!=SDL_VERSION) {
    SDL_Log("Dream V4.1 input adapter: SDL runtime %d vs headers %d",SDL_GetVersion(),SDL_VERSION);
    return -2; // header/runtime mismatch: fail closed
  }
  set_state({});
  SDL_VirtualJoystickDesc desc; SDL_INIT_INTERFACE(&desc);
  desc.type=SDL_JOYSTICK_TYPE_GAMEPAD;
  desc.naxes=SDL_GAMEPAD_AXIS_COUNT;
  desc.nbuttons=SDL_GAMEPAD_BUTTON_DPAD_RIGHT+1;
  desc.name="Dream Battle V4.1 touch pad";
  desc.Update=update;
  device=SDL_AttachVirtualJoystick(&desc);
  if(!device) return -1;
  SDL_Joystick* joy=SDL_OpenJoystick(device);
  if(!joy || !SDL_IsGamepad(device)) {
    if(joy) SDL_CloseJoystick(joy);
    SDL_DetachVirtualJoystick(device);device=0;
    return -1;
  }
  joystick.store(joy,std::memory_order_release);
  return 1;
}
extern "C" JNIEXPORT void JNICALL
Java_dev_rexglue_app_udb_OverlayBridge_submit(JNIEnv*,jclass,jint buttons,jfloat lx,jfloat ly,jfloat rx,jfloat ry,jfloat lt,jfloat rt) {
  // UI thread only writes a small snapshot. SDL consumes it on its own update thread.
  set_state({static_cast<unsigned>(buttons)&0x7fffu,lx,ly,rx,ry,lt,rt});
}
extern "C" JNIEXPORT void JNICALL
Java_dev_rexglue_app_udb_OverlayBridge_stop(JNIEnv*,jclass) {
  set_state({});
  if(SDL_WasInit(SDL_INIT_GAMEPAD)&SDL_INIT_GAMEPAD){
    SDL_LockJoysticks();
    auto* joy=joystick.exchange(nullptr);
    if(joy)SDL_CloseJoystick(joy);
    if(device)SDL_DetachVirtualJoystick(device);
    SDL_UnlockJoysticks();
  }else joystick.store(nullptr);
  device=0;
}

// Request the ordinary window-close event on the SDL main thread. Never force-kill
// the process or invoke engine-private functions. The existing engine owns shutdown.
namespace {
std::atomic<int> close_status{0};
void SDLCALL close_window(void*) {
  int count=0;
  SDL_Window** windows=SDL_GetWindows(&count);
  SDL_Window* target=nullptr;
  if(windows&&count==1)target=windows[0];
  else if(windows&&count>1) {
    SDL_Window* focused=SDL_GetKeyboardFocus();
    for(int i=0;i<count;++i) if(windows[i]==focused)target=focused;
  }
  SDL_WindowID id=target?SDL_GetWindowID(target):0;
  SDL_free(windows);
  if(!id){close_status.store(-1);return;}
  SDL_Event event{};
  event.type=SDL_EVENT_WINDOW_CLOSE_REQUESTED;
  event.window.windowID=id;
  close_status.store(SDL_PushEvent(&event)?1:-1);
}
}
extern "C" JNIEXPORT jboolean JNICALL
Java_dev_rexglue_app_udb_OverlayBridge_requestWindowClose(JNIEnv*,jclass) {
  if(!(SDL_WasInit(SDL_INIT_VIDEO)&SDL_INIT_VIDEO)||SDL_GetVersion()!=SDL_VERSION) {
    close_status.store(-1);return JNI_FALSE;
  }
  close_status.store(0);
  if(!SDL_RunOnMainThread(close_window,nullptr,false)){close_status.store(-1);return JNI_FALSE;}
  return JNI_TRUE;
}
extern "C" JNIEXPORT jint JNICALL
Java_dev_rexglue_app_udb_OverlayBridge_windowCloseStatus(JNIEnv*,jclass) {
  return close_status.load();
}
