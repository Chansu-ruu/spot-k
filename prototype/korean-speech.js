(function(root){
 'use strict';
 // Use the engine's Korean pronunciation rules, never romanized or syllable-split text.
 function selectVoice(voices){
  const korean=voices.filter(v=>/^ko(?:[-_]|$)/i.test(v.lang));
  const rank=v=>{
   const n=v.name.toLowerCase();
   if(/injoon|bongjin|gookmin|hyunsu|male\b/.test(n)&&! /female\b/.test(n))return -1;
   if(/sunhi/.test(n))return 100;
   if(/heami/.test(n))return 90;
   if(/yuna|sora/.test(n))return 85;
   if(/female|여성/.test(n))return 80;
   if(/google.*한국|google.*korean/.test(n))return 70;
   return 0;
  };
  return korean.filter(v=>rank(v)>=0).sort((a,b)=>rank(b)-rank(a)||a.name.localeCompare(b.name))[0]||null;
 }
 function createPlayer(synth=root.speechSynthesis,Utterance=root.SpeechSynthesisUtterance,AudioCtor=root.Audio){
  let generation=0,current=null,pending=null,watchdog=null,audio=null;
  function cancel(){generation++;if(pending){pending();pending=null;}clearTimeout(watchdog);if(audio){audio.onended=null;audio.onerror=null;audio.pause();audio.removeAttribute?.('src');audio.load?.();audio=null;}if(current){current.onend=null;current.onerror=null;}current=null;synth?.cancel();}
  function voicesReady(){
   if(synth.getVoices().some(v=>/^ko(?:[-_]|$)/i.test(v.lang)))return Promise.resolve();
   return new Promise(resolve=>{
    const done=()=>{clearTimeout(timer);synth.removeEventListener?.('voiceschanged',changed);pending=null;resolve();};
    const changed=()=>{if(synth.getVoices().some(v=>/^ko(?:[-_]|$)/i.test(v.lang)))done();};
    const timer=setTimeout(done,1500);pending=done;synth.addEventListener?.('voiceschanged',changed);changed();
   });
  }
  async function speak(text,{slow=true,onEnd=()=>{},onError=()=>{}}={}){
   cancel();const request=generation;
   const phrase=String(text||'').normalize('NFC').replace(/\s+/g,' ').trim();
   if(!phrase){onError('empty');return;}
   const card=root.GanpanCatalog?.cards.find(c=>c.ko.normalize('NFC').replace(/\s+/g,' ').trim()===phrase);
   if(card&&AudioCtor){
    const clip=new AudioCtor('assets/audio/soyi/'+encodeURIComponent(card.id)+'.mp3');audio=clip;
    clip.preload='auto';clip.preservesPitch=true;
    // Files are synthesized at the approved 0.85 tempo. Normal mode restores 1x.
    clip.playbackRate=slow?1:1/0.85;
    const finish=error=>{if(request!==generation)return;clearTimeout(watchdog);clip.onended=null;clip.onerror=null;audio=null;if(error){clip.pause();onError(error);}else onEnd();};
    clip.onended=()=>finish();clip.onerror=()=>finish('audio-file');
    watchdog=setTimeout(()=>finish('timeout'),20000);
    try{await clip.play();}catch{finish('playback');}
    return;
   }
   if(!synth||!Utterance){onError('unavailable');return;}
   await voicesReady();if(request!==generation)return;
   const voice=selectVoice(synth.getVoices());
   if(!voice){onError('no-korean-voice');return;}
   const utterance=new Utterance(phrase);current=utterance;
   utterance.lang='ko-KR';utterance.voice=voice;
   utterance.rate=slow?0.75:0.95;utterance.pitch=1;utterance.volume=1;
   const finish=error=>{if(request!==generation)return;clearTimeout(watchdog);current=null;if(error)onError(error);else onEnd();};
   utterance.onend=()=>finish();utterance.onerror=e=>finish(e.error||'playback');
   try{synth.resume?.();synth.speak(utterance);watchdog=setTimeout(()=>{if(request!==generation)return;cancel();onError('timeout');},Math.max(15000,phrase.length*1500));}
   catch{finish('playback');}
  }
  return {speak,cancel};
 }
 const api={selectVoice,createPlayer};
 if(typeof module!=='undefined'&&module.exports)module.exports=api;
 else {root.SpotKSpeech={...api,player:createPlayer()};root.addEventListener('pagehide',()=>root.SpotKSpeech.player.cancel());}
})(typeof window!=='undefined'?window:globalThis);
