/* Quiz rounds do not modify the spaced-review schedule. */
(() => {
 'use strict';
 const esc=value=>String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
 const shuffled=items=>{const result=[...items];for(let i=result.length-1;i>0;i--){const j=Math.floor(Math.random()*(i+1));[result[i],result[j]]=[result[j],result[i]];}return result;};
 const choiceSet=(card,cards,mode)=>shuffled([card,...shuffled(cards.filter(c=>c.id!==card.id&&c.category===card.category)).slice(0,mode==='mcq'?2:3)]);

 function mount(root,cards,{onAnswer=null,onCorrect=()=>true,getGame=()=>({xp:0,hearts:5,combo:0}),getLearned=()=>[],getSpeechOptions=()=>({slow:true})}={}){
  const localizationObserver=typeof MutationObserver==='function'?new MutationObserver(()=>window.GanpanI18n?.localize(root)):null;
  localizationObserver?.observe(root,{childList:true,subtree:true});
  const ready=c=>mode==='drag'||c.mediaKind==='photo';
  let roundResult=null,pendingResults=[],mode='mcq',activityError=false,questions=[],cursor=0,selected=null,missed=[],answered=false,correct=false,score=0,started=false,review=false,original=null,hint=0,hinted=0,drag=null,ignoreClickUntil=0,disposed=false,imageFailed=false,roundId='',reward=null,audioError='';
  const btn=(label,action,cls='primary',attrs='')=>`<button type="button" data-quiz="${action}" class="${cls}" ${attrs}>${label}</button>`;
  function start(retry=false){
   const pool=retry?[...missed]:cards.filter(c=>ready(c));if(!pool.length)return;
   if(!retry){activityError=pendingResults.length>0;original=null;}
   review=retry;roundId=typeof crypto!=='undefined'&&crypto.randomUUID?crypto.randomUUID():`${Date.now()}-${Math.random()}`;questions=shuffled(pool).slice(0,retry?pool.length:10).map(card=>({card,options:choiceSet(card,cards,mode)}));
   cursor=0;score=0;hinted=0;missed=[];started=true;nextQuestion();
  }
  function nextQuestion(){roundResult=null;selected=null;answered=false;correct=false;imageFailed=false;hint=0;reward=null;audioError='';ignoreClickUntil=0;render();const h=root.querySelector('h3');if(h){h.tabIndex=-1;h.focus({preventScroll:true});}}
  const saveError=()=>activityError?`<div class="quiz-save-error" role="alert">Today’s activity could not be saved. ${btn('Retry saving activity','retry-save','text-button')}</div>`:'';
  function render(){
   if(disposed)return;clearDrag();
   if(!started){root.innerHTML=`<div class="quiz-intro"><div class="quiz-art" aria-hidden="true"><div class="quiz-art-back"></div><div class="quiz-art-photo"><img src="assets/sign-laundry.jpg" alt=""><span>세탁소</span></div><div class="quiz-art-answer"><span lang="ko">세탁소</span><b>✓</b></div><i>✦</i></div><h3>Ready to practice?</h3><p>${mode==='drag'?'Match an English clue to a Korean sign.':'Read a real sign and choose its meaning.'}</p><div class="quiz-modes" aria-label="Quiz mode"><button type="button" data-quiz="mode-drag" aria-pressed="${mode==='drag'}">Match signs</button><button type="button" data-quiz="mode-mcq" aria-pressed="${mode==='mcq'}">Photo quiz</button></div>${btn('Start quiz','start')}</div>`;return;}
   if(cursor===questions.length){
    if(!review)original={score,total:questions.length};
    root.innerHTML=`<div class="quiz-finish"><span class="quiz-kicker">${review?'RETRY RESULTS':'QUIZ RESULTS'}</span><div class="quiz-celebration" aria-hidden="true">${missed.length?'✧':'✦'}</div><h3>${missed.length?'Keep practicing':'All clear!'}</h3><strong class="quiz-score">${score} / ${questions.length}</strong><p>correct${hinted?` · ${hinted} questions used hints`:''}</p>${review?`<p class="quiz-original">Original score: ${original.score} / ${original.total}</p>`:''}<div class="quiz-recap"><h4>${missed.length?`${missed.length} to try again`:'Every question complete'}</h4>${missed.map(card=>`<div class="quiz-review-item"><span lang="ko">${esc(card.ko)}</span><strong>${esc(card.meaning)}</strong></div>`).join('')}</div>${saveError()}${missed.length?btn('Retry missed questions','retry-missed'):''}${btn('Play again','start',missed.length?'secondary':'primary')}</div>`;return;
   }
   const {card,options}=questions[cursor],dragMode=mode==='drag',clue=[card.context,card.hint],game=getGame();
   const eliminated=hint>=2?options.filter(c=>c.id!==card.id).slice(0,dragMode?2:1).map(c=>c.id):[];
   root.innerHTML=`<div class="quiz-round ${dragMode?'quiz-description':'quiz-mcq'}" data-card-id="${card.id}"><div class="quiz-progress"><span>${review?'RETRY · ':''}${cursor+1} / ${questions.length}</span></div><div class="quiz-track"><span style="width:${cursor/questions.length*100}%"></span></div><h3>${dragMode?'Which Korean sign fits?':'What does the outlined word mean?'}</h3>
    ${dragMode?`<div class="quiz-clue"><span>ENGLISH DESCRIPTION</span><p>${esc(clue[0])}</p></div>`:'<p class="quiz-instruction">Tap the red box to enlarge.</p>'}
    ${!dragMode?`<div class="quiz-photo-meta"><span>STREET ESSENTIAL</span>${btn('🔊','speak','quiz-speak','aria-label="Listen to Korean pronunciation"')}</div>`:''}
    <${dragMode?'button type="button"':'div'} class="quiz-target ${answered?(correct?'is-correct':'is-wrong'):''}" ${dragMode?`data-quiz="drop" aria-label="Place selected Korean answer" ${answered?'disabled':''}`:''}>
     ${!dragMode?`<span class="quiz-photo">${GanpanPhotos.frame(card)}</span>`:''}
     ${dragMode||answered?`<span class="quiz-drop-label">${answered?`${correct?'✓':'↺'} <span lang="ko">${esc(card.ko)}</span>`:selected?`Place “${esc(options.find(c=>c.id===selected).ko)}” here`:'Drop the Korean sign here'}</span>`:''}
    </${dragMode?'button':'div'}>${!dragMode?GanpanPhotos.credit(card):''}
    ${imageFailed?`<div role="alert" class="quiz-image-error">The photo could not load. ${btn('Try loading photo again','reload','text-button')}</div>`:''}
    <div class="quiz-options" aria-label="${dragMode?'Korean signs':'English answers'}">${options.map((option,index)=>`<button type="button" class="quiz-option ${selected===option.id?'selected':''} ${answered&&option.id===card.id?'is-answer':''} ${eliminated.includes(option.id)?'eliminated':''}" data-option="${option.id}" aria-pressed="${selected===option.id}" ${dragMode?'lang="ko"':''} ${answered||eliminated.includes(option.id)||imageFailed?'disabled':''}>${dragMode?'':`<span class="option-index">${index+1}</span>`}<span>${esc(dragMode?option.ko:option.meaning)}</span>${answered&&option.id===card.id?'<span class="option-check" aria-hidden="true">✓</span>':''}</button>`).join('')}</div>
    ${!answered?`<div class="quiz-tools">${btn(hint===0?'Hint':hint===1?'One more hint':'Hints shown','hint','quiz-hint-button',hint>=2?'disabled':'')}${btn('I don’t know','skip','text-button')}</div>`:''}
    ${hint?`<div class="quiz-hint" role="status"><strong>Hint <span>${hint}/2</span></strong><p>${esc(clue[1])}</p>${hint>=2?`<p class="quiz-hint-extra">${dragMode?'Two choices removed.':'One choice removed.'}</p>`:''}</div>`:''}
    ${audioError?`<div class="quiz-audio-error" role="alert">${esc(audioError)}</div>`:''}
    <div class="quiz-feedback ${answered?(correct?'success':'incorrect'):''}" role="status" aria-live="polite">${answered?correct?`<strong>Awesome!</strong><p><span lang="ko">${esc(card.ko)}</span> · ${esc(card.meaning)}</p>`:`<strong>Saved for retry</strong><p>${selected?`Your answer: <span>${esc(dragMode?options.find(c=>c.id===selected).ko:options.find(c=>c.id===selected).meaning)}</span><br>`:''}Answer: <span lang="ko">${esc(card.ko)}</span> · ${esc(card.meaning)}</p>`:''}</div>
    ${saveError()}${answered?btn(cursor===questions.length-1?'See results':'Next sign','next','primary quiz-next',activityError?'disabled':''):''}</div>`;
   window.GanpanI18n?.localize(root);
   const img=root.querySelector('.quiz-photo img');
   img?.addEventListener('error',()=>{if(!disposed&&!imageFailed&&root.querySelector('.quiz-photo img')===img){imageFailed=true;render();}},{once:true});
  }
  function answer(id){
   if(disposed||answered||imageFailed||!questions[cursor])return;
   const {card,options}=questions[cursor];if(id!==null&&!options.some(c=>c.id===id))return;
   answered=true;correct=id===card.id;selected=id;
   roundResult={attemptId:`${roundId}:${cursor}`,id:card.id,correct,hinted:hint>0,retry:review};
   if(correct)score++;else missed.push(card);
   if(onAnswer){reward=onAnswer(roundResult);if(!reward?.saved)pendingResults.push(roundResult);activityError=pendingResults.length>0;}
   else if(correct){if(!onCorrect(roundResult))pendingResults.push(roundResult);activityError=pendingResults.length>0;}
   render();root.querySelector('.quiz-next')?.focus({preventScroll:true});
  }
  function click(event){
   if(event.detail>0&&Date.now()<ignoreClickUntil&&event.target.closest('[data-option],[data-quiz="drop"]')){event.preventDefault();return;}
   const option=event.target.closest('[data-option]');if(option&&!option.disabled){if(mode==='mcq'){answer(option.dataset.option);return;}selected=option.dataset.option;render();root.querySelector(`[data-option="${selected}"]`)?.focus({preventScroll:true});return;}
   const action=event.target.closest('[data-quiz]')?.dataset.quiz;
   if(action==='start')start();
   if(action==='retry-missed')start(true);
   if(action==='mode-drag'||action==='mode-mcq'){mode=action==='mode-mcq'?'mcq':'drag';render();root.querySelector(`[data-quiz="${action}"]`)?.focus({preventScroll:true});}
   if(action==='retry-save'&&pendingResults.length){const attempt=pendingResults[0],result=onAnswer?onAnswer(attempt):{saved:onCorrect(attempt)};if(result?.saved){pendingResults.shift();if(roundResult?.attemptId===attempt.attemptId)reward=result;}activityError=pendingResults.length>0;render();}
   if(action==='drop'&&selected)answer(selected);
   if(action==='skip')answer(null);
   if(action==='hint'&&!answered&&hint<2){if(hint===0)hinted++;hint++;render();root.querySelector('[data-quiz="hint"]:not(:disabled)')?.focus({preventScroll:true});if(hint===2)root.querySelector('.quiz-option:not(:disabled)')?.focus({preventScroll:true});root.querySelector('.quiz-hint')?.scrollIntoView({block:'nearest',behavior:'instant'});}
   if(action==='next'&&answered&&!activityError){cursor++;nextQuestion();root.querySelector('h3')?.scrollIntoView({block:'nearest',behavior:'instant'});}
   if(action==='reload'){imageFailed=false;render();}
   if(action==='speak'){
    const text=questions[cursor]?.card.ko;if(!text)return;audioError='';
    window.SpotKSpeech.player.speak(text,{slow:getSpeechOptions().slow,onError:()=>{if(disposed)return;audioError='Enable a Korean voice in your device settings, then try again.';render();}});
   }
  }
  function clearDrag(){if(!drag)return;const old=drag;drag=null;old.ghost?.remove();old.tile.classList.remove('is-dragging');root.querySelector('.quiz-target')?.classList.remove('is-over');if(old.tile.hasPointerCapture(old.id))old.tile.releasePointerCapture(old.id);}
  function down(event){
   const tile=event.target.closest('[data-option]');if(mode==='mcq'||!tile||tile.disabled||event.button!==0||!event.isPrimary)return;
   drag={id:event.pointerId,tile,option:tile.dataset.option,x:event.clientX,y:event.clientY,moved:false,ghost:null};tile.setPointerCapture(event.pointerId);
  }
  const contains=(box,x,y)=>x>=box.left&&x<=box.right&&y>=box.top&&y<=box.bottom;
  function move(event){
   if(!drag||event.pointerId!==drag.id)return;
   if(!drag.moved&&Math.hypot(event.clientX-drag.x,event.clientY-drag.y)<8)return;
   if(!drag.moved){drag.moved=true;drag.tile.classList.add('is-dragging');const ghost=document.createElement('div');ghost.className='quiz-drag-ghost';ghost.textContent=drag.tile.textContent;ghost.setAttribute('aria-hidden','true');root.append(ghost);drag.ghost=ghost;}
   const area=root.getBoundingClientRect(),ghost=drag.ghost,half=ghost.offsetWidth/2;
   ghost.style.left=`${Math.max(area.left+half,Math.min(area.right-half,event.clientX))}px`;ghost.style.top=`${Math.max(24,Math.min(innerHeight-24,event.clientY))}px`;
   const target=root.querySelector('.quiz-target');target.classList.toggle('is-over',contains(target.getBoundingClientRect(),event.clientX,event.clientY));event.preventDefault();
  }
  function up(event){if(!drag||event.pointerId!==drag.id)return;const old=drag,box=root.querySelector('.quiz-target').getBoundingClientRect();clearDrag();if(old.moved){ignoreClickUntil=Date.now()+350;if(event.type==='pointerup'&&contains(box,event.clientX,event.clientY))answer(old.option);}}

  function hidden(){if(document.hidden)clearDrag();}
  const handlers={click,pointerdown:down,pointermove:move,pointerup:up,pointercancel:up,lostpointercapture:up};
  Object.entries(handlers).forEach(([type,handler])=>root.addEventListener(type,handler));window.addEventListener('blur',clearDrag);document.addEventListener('visibilitychange',hidden);render();
  return ()=>{disposed=true;localizationObserver?.disconnect();clearDrag();window.SpotKSpeech.player.cancel();Object.entries(handlers).forEach(([type,handler])=>root.removeEventListener(type,handler));window.removeEventListener('blur',clearDrag);document.removeEventListener('visibilitychange',hidden);};
 }
 window.GanpanQuiz={mount,choiceSet};
})();
