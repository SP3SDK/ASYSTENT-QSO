#include "ggmorse/ggmorse.h"
#include <cstring>
static GGMorse* g;
static short buffer[1536];
static GGMorse::TxRx text;
extern "C" {
short* begin(int tone){
 delete g;
 auto p=GGMorse::getDefaultParameters();
 p.sampleRateInp=48000;p.sampleFormatInp=GGMORSE_SAMPLE_FORMAT_I16;
 g=new GGMorse(p);
 auto d=g->getDefaultParametersDecode();
 if(tone>=200&&tone<=1200)d.frequency_hz=tone;
 g->setParametersDecode(d);return buffer;
}
int pitch(){return int(g->getStatistics().estimatedPitch_Hz);}
int speed(){return int(g->getStatistics().estimatedSpeed_wpm);}
const unsigned char* processCW(){
 bool done=false;
 g->decode([&](void *a,uint32_t k)->uint32_t{
 if(done||k!=sizeof(buffer))return 0;
 memcpy(a,buffer,k);done=true;return k;});
 text.clear();g->takeRxData(text);text.push_back(0);return text.data();
}
}
