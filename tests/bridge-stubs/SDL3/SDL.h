#pragma once
#include <cstdint>
#include <array>
#define SDLCALL
#define SDL_INIT_INTERFACE(d) (*(d)={})
#define SDL_INIT_GAMEPAD 0x2000u
#define SDL_VERSION 3004000
using Sint16=int16_t;using SDL_JoystickID=uint32_t;
struct SDL_Joystick{};
enum{SDL_JOYSTICK_TYPE_GAMEPAD=1};
enum{SDL_GAMEPAD_BUTTON_SOUTH,SDL_GAMEPAD_BUTTON_EAST,SDL_GAMEPAD_BUTTON_WEST,SDL_GAMEPAD_BUTTON_NORTH,
SDL_GAMEPAD_BUTTON_BACK,SDL_GAMEPAD_BUTTON_GUIDE,SDL_GAMEPAD_BUTTON_START,SDL_GAMEPAD_BUTTON_LEFT_STICK,SDL_GAMEPAD_BUTTON_RIGHT_STICK,
SDL_GAMEPAD_BUTTON_LEFT_SHOULDER,SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER,SDL_GAMEPAD_BUTTON_DPAD_UP,SDL_GAMEPAD_BUTTON_DPAD_DOWN,
SDL_GAMEPAD_BUTTON_DPAD_LEFT,SDL_GAMEPAD_BUTTON_DPAD_RIGHT};
enum{SDL_GAMEPAD_AXIS_LEFTX,SDL_GAMEPAD_AXIS_LEFTY,SDL_GAMEPAD_AXIS_RIGHTX,SDL_GAMEPAD_AXIS_RIGHTY,SDL_GAMEPAD_AXIS_LEFT_TRIGGER,SDL_GAMEPAD_AXIS_RIGHT_TRIGGER,SDL_GAMEPAD_AXIS_COUNT};
struct SDL_VirtualJoystickDesc{int type,naxes,nbuttons;const char* name;void (*Update)(void*);};
inline unsigned flags=0;inline int version=SDL_VERSION;inline SDL_Joystick fake_joy;inline int attaches=0,detaches=0;
inline bool can_open=true;inline std::array<bool,15> buttons{};inline std::array<Sint16,6> axes{};
inline SDL_VirtualJoystickDesc desc{};
inline unsigned SDL_WasInit(unsigned f){return flags&f;}
inline int SDL_GetVersion(){return version;}
inline SDL_JoystickID SDL_AttachVirtualJoystick(SDL_VirtualJoystickDesc* d){desc=*d;++attaches;return 42;}
inline SDL_Joystick* SDL_OpenJoystick(SDL_JoystickID id){return id==42&&can_open?&fake_joy:nullptr;}
inline bool SDL_IsGamepad(SDL_JoystickID id){return id==42;}
inline void SDL_CloseJoystick(SDL_Joystick*){}
inline bool SDL_DetachVirtualJoystick(SDL_JoystickID){++detaches;return true;}
inline bool SDL_SetJoystickVirtualButton(SDL_Joystick*,int i,bool b){buttons.at(i)=b;return true;}
inline bool SDL_SetJoystickVirtualAxis(SDL_Joystick*,int i,Sint16 x){axes.at(i)=x;return true;}
inline void SDL_LockJoysticks(){}
inline void SDL_UnlockJoysticks(){}
inline void SDL_Log(const char*,...){}
#define SDL_INIT_VIDEO 0x20u
#define SDL_EVENT_WINDOW_CLOSE_REQUESTED 0x210u
using SDL_WindowID=uint32_t;
struct SDL_Window{SDL_WindowID id;};
struct SDL_Event{uint32_t type;struct{SDL_WindowID windowID;}window;};
inline SDL_Window fake_window{5},other_window{6};
inline SDL_Window* fake_windows[]{&fake_window,&other_window};
inline SDL_Window* focus=&fake_window;
inline int num_windows=1;inline bool can_queue=true,can_dispatch=true;
inline SDL_Event queued{};
inline SDL_Window** SDL_GetWindows(int* n){*n=num_windows;return num_windows?fake_windows:nullptr;}
inline SDL_Window* SDL_GetKeyboardFocus(){return focus;}
inline SDL_WindowID SDL_GetWindowID(SDL_Window* w){return w->id;}
inline void SDL_free(void*){}
inline bool SDL_PushEvent(SDL_Event* e){if(!can_queue)return false;queued=*e;return true;}
inline bool SDL_RunOnMainThread(void(*cb)(void*),void* u,bool){if(!can_dispatch)return false;cb(u);return true;}
