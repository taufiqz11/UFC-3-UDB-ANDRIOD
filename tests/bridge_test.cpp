#include "../native/udb_pad.cpp"
#include <cassert>
#include <iostream>
int main(){
    assert(Java_dev_rexglue_app_udb_OverlayBridge_start(nullptr,nullptr)==0);
    flags=SDL_INIT_GAMEPAD;
    version=0;assert(Java_dev_rexglue_app_udb_OverlayBridge_start(nullptr,nullptr)==-2);assert(attaches==0);version=SDL_VERSION;
    can_open=false;assert(Java_dev_rexglue_app_udb_OverlayBridge_start(nullptr,nullptr)==-1);assert(detaches==1);
    can_open=true;assert(Java_dev_rexglue_app_udb_OverlayBridge_start(nullptr,nullptr)==1);
    assert(desc.naxes==6&&desc.nbuttons==15&&desc.type==SDL_JOYSTICK_TYPE_GAMEPAD);
    assert(Java_dev_rexglue_app_udb_OverlayBridge_start(nullptr,nullptr)==1&&attaches==2);
    desc.Update(nullptr);assert(axes[4]==-32768&&axes[5]==-32768);
    // Direction, simultaneous button + trigger, diagonal analog sticks.
    Java_dev_rexglue_app_udb_OverlayBridge_submit(nullptr,nullptr,(1<<0)|(1<<10),.5f,-.5f,-1.f,1.f,1,0);
    desc.Update(nullptr);
    assert(buttons[0]&&buttons[10]&&!buttons[1]);
    assert(axes[0]==16383&&axes[1]==-16383&&axes[2]==-32767&&axes[3]==32767&&axes[4]==32767&&axes[5]==-32768);
    Java_dev_rexglue_app_udb_OverlayBridge_submit(nullptr,nullptr,0,0,0,1,0,0,1);
    desc.Update(nullptr);assert(!buttons[0]&&!buttons[10]&&axes[2]==32767&&axes[4]==-32768&&axes[5]==32767);
    Java_dev_rexglue_app_udb_OverlayBridge_submit(nullptr,nullptr,0,0,0,0,0,0,0);
    desc.Update(nullptr);for(bool b:buttons)assert(!b);for(int i=0;i<4;i++)assert(axes[i]==0);
    Java_dev_rexglue_app_udb_OverlayBridge_stop(nullptr,nullptr);assert(detaches==2);
    auto request=[](){return Java_dev_rexglue_app_udb_OverlayBridge_requestWindowClose(nullptr,nullptr);};
    auto status=[](){return Java_dev_rexglue_app_udb_OverlayBridge_windowCloseStatus(nullptr,nullptr);};
    assert(!request()&&status()==-1);
    flags|=SDL_INIT_VIDEO;
    version=0;assert(!request()&&status()==-1);version=SDL_VERSION;
    assert(request()&&status()==1&&queued.type==SDL_EVENT_WINDOW_CLOSE_REQUESTED&&queued.window.windowID==5);
    num_windows=2;focus=&other_window;assert(request()&&status()==1&&queued.window.windowID==6);
    focus=nullptr;assert(request()&&status()==-1);num_windows=0;assert(request()&&status()==-1);
    num_windows=1;can_queue=false;assert(request()&&status()==-1);
    can_queue=true;can_dispatch=false;assert(!request()&&status()==-1);
    std::cout<<"PASS: SDL close event, focus selection, and failure handling.\n";
    std::cout<<"PASS: SDL bridge init, version guard, controller registration, axes, triggers, simultaneous inputs and release.\n";
}
