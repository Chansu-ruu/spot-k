/* Pure learning rules shared by the prototype and its automated tests. */
(function (root) {
  'use strict';
  const DAY = 86400000;
  const CARDS = (typeof module!=='undefined'&&module.exports?require('./catalog.js'):root.GanpanCatalog).cards;
  const CATEGORIES = [
    {id:'all',label:'All signs',icon:'grid'}, {id:'food',label:'Food & cafés',icon:'cup'},
    {id:'shopping',label:'Shopping',icon:'bag'}, {id:'getting-around',label:'Getting around',icon:'arrow'},
    {id:'services',label:'Services',icon:'hanger'}, {id:'facilities',label:'Facilities',icon:'building'},
    {id:'notices',label:'Opening & notices',icon:'clock'}
  ];
  const clone = value => JSON.parse(JSON.stringify(value));
  const uid = () => typeof crypto !== 'undefined' && crypto.randomUUID ? crypto.randomUUID() : `${Date.now()}-${Math.random().toString(36).slice(2)}`;
  function initial() { return {version:1,pronunciation:true,category:'all',progress:{},events:[],session:null}; }
  const photoReady=card=>card.mediaKind==='photo';
  function reconcilePhotos(state){
    if(!state.session)return state;const next=clone(state),s=next.session;
    s.queue=[...s.queue.slice(0,s.cursor),...s.queue.slice(s.cursor).filter(e=>CARDS.some(c=>c.id===e.cardId&&photoReady(c)))];
    const answered=new Set(next.events.filter(e=>e.sessionId===s.id&&!e.voided).map(e=>e.cardId));
    s.baseIds=s.baseIds.filter(id=>answered.has(id)||CARDS.some(c=>c.id===id&&photoReady(c)));
    if(s.status==='active'&&s.cursor>=s.queue.length)s.status='completed';
    return next;
  }
  function eligible(state,category='all',now=Date.now()) {
    const cards=CARDS.filter(c=>photoReady(c)&&(category==='all'||c.category===category));
    const due=cards.filter(c=>state.progress[c.id]&&state.progress[c.id].dueAt<=now)
      .sort((a,b)=>state.progress[a.id].dueAt-state.progress[b.id].dueAt||a.id.localeCompare(b.id));
    return {due,fresh:cards.filter(c=>!state.progress[c.id])};
  }
  function start(state,category,now=Date.now(),random=Math.random,allowEarlyPractice=false) {
    const next=clone(state), pool=eligible(state,category,now);
    const fresh=[...pool.fresh];
    for(let i=fresh.length-1;i>0;i--){const j=Math.floor(random()*(i+1));[fresh[i],fresh[j]]=[fresh[j],fresh[i]];}
    let cards=[...pool.due,...fresh].slice(0,10);
    const earlyPractice=allowEarlyPractice&&!cards.length;
    if(earlyPractice)cards=CARDS.filter(c=>photoReady(c)&&(category==='all'||c.category===category)).slice(0,10);
    if(!cards.length) throw new Error('NO_CARDS');
    next.category=category;
    next.session={id:uid(),category,baseIds:cards.map(c=>c.id),queue:cards.map(c=>({cardId:c.id,exposureId:uid(),repeat:false})),cursor:0,repeatIds:[],skippedIds:[],status:'active',startedAt:now,completedAt:null};
    if(earlyPractice)next.session.mode='practice';
    return next;
  }
  function current(state) {return state.session?.queue[state.session.cursor]||null;}
  function savedCards(state) {
    return CARDS.filter(c=>state.progress[c.id]?.state==='learning')
      .sort((a,b)=>state.progress[b.id].lastReviewedAt-state.progress[a.id].lastReviewedAt);
  }
  function startSaved(state,now=Date.now()) {
    const cards=savedCards(state).filter(photoReady);
    if(!cards.length)throw new Error('NO_CARDS');
    const next=clone(state);
    next.session={id:uid(),category:'all',mode:'saved',baseIds:cards.map(c=>c.id),queue:cards.map(c=>({cardId:c.id,exposureId:uid(),repeat:false})),cursor:0,repeatIds:[],skippedIds:[],status:'active',startedAt:now,completedAt:null};
    return next;
  }
  function commit(state,exposureId,choice,now=Date.now()) {
    if(!['learn','know'].includes(choice))throw new Error('INVALID_CHOICE');
    if(state.events.some(e=>e.id===exposureId&&!e.voided))return clone(state);
    const exposure=current(state);
    if(!exposure||state.session.status!=='active'||exposure.exposureId!==exposureId)throw new Error('STALE_EXPOSURE');
    const next=clone(state),session=next.session,old=next.progress[exposure.cardId];
    session.pendingMeaning=choice==='learn'?exposure.cardId:null;
    const earlyPractice=session.mode==='practice'&&old?.dueAt>now;
    const streak=choice==='learn'?0:exposure.repeat||earlyPractice?(old?.knowStreak||0):(old?.knowStreak||0)+1;
    const days=choice==='learn'||exposure.repeat?1:[1,3,7,14][Math.min(Math.max(streak-1,0),3)];
    const dueAt=earlyPractice&&choice==='know'?old.dueAt:now+days*DAY;
    next.progress[exposure.cardId]={state:choice==='learn'?'learning':'review',knowStreak:streak,dueAt,lastReviewedAt:now,lastSessionId:session.id};
    next.events.push({id:exposureId,cardId:exposure.cardId,sessionId:session.id,choice,createdAt:now,voided:false});
    if(choice==='learn'&&session.mode!=='saved'&&!session.repeatIds.includes(exposure.cardId)) {
      session.repeatIds.push(exposure.cardId);
      session.queue.splice(Math.min(session.cursor+4,session.queue.length),0,{cardId:exposure.cardId,exposureId:uid(),repeat:true});
    }
    session.cursor++;
    if(session.cursor>=session.queue.length){session.status='completed';session.completedAt=now;}
    return next;
  }
  function undo(state,snapshot) {
    if(!snapshot||snapshot.session?.id!==state.session?.id)throw new Error('UNDO_NOT_AVAILABLE');
    const next=clone(snapshot);
    // Undo a learning answer, not independently edited personalization.
    for(const key of ['favorites','quizDays','game','identity'])if(state[key]!==undefined)next[key]=clone(state[key]);
    // Keep an audit record without counting the revoked event or colliding on recommit.
    const removed=state.events.filter(e=>!snapshot.events.some(old=>old.id===e.id));
    next.events.push(...removed.map(e=>({...e,id:`${e.id}:void:${uid()}`,voided:true})));
    return next;
  }
  function skip(state,now=Date.now()) {
    const next=clone(state), s=next.session,exp=current(next);
    if(!exp)throw new Error('NO_CARD');
    s.skippedIds=[...new Set([...s.skippedIds,exp.cardId])];
    s.queue=s.queue.filter((e,i)=>i<s.cursor||e.cardId!==exp.cardId);
    const reviewed=next.events.some(e=>e.sessionId===s.id&&e.cardId===exp.cardId&&!e.voided);
    if(!reviewed)s.baseIds=s.baseIds.filter(id=>id!==exp.cardId);
    const selected=new Set([...s.baseIds,...s.skippedIds]);
    const pool=eligible(next,s.category,now), replacement=s.mode==='saved'?null:[...pool.due,...pool.fresh].find(c=>!selected.has(c.id));
    if(replacement){s.baseIds.push(replacement.id);s.queue.push({cardId:replacement.id,exposureId:uid(),repeat:false});}
    if(s.cursor>=s.queue.length){s.status='completed';s.completedAt=now;}
    return next;
  }
  function stats(state,sessionId=state.session?.id) {
    const valid=state.events.filter(e=>!e.voided),events=valid.filter(e=>e.sessionId===sessionId),latest=new Map();
    events.forEach(e=>latest.set(e.cardId,e.choice));
    return {total:new Set(valid.map(e=>e.cardId)).size,unique:latest.size,learn:[...latest.values()].filter(c=>c==='learn').length};
  }
  function validate(value) {
    if(!value||value.version!==1||typeof value.pronunciation!=='boolean'||!CATEGORIES.some(c=>c.id===value.category)||!value.progress||typeof value.progress!=='object'||Array.isArray(value.progress)||!Array.isArray(value.events))return false;
    const validId=id=>CARDS.some(c=>c.id===id);
    if(!Object.entries(value.progress).every(([id,p])=>validId(id)&&p&&['learning','review'].includes(p.state)&&Number.isFinite(p.dueAt)&&Number.isInteger(p.knowStreak)&&p.knowStreak>=0))return false;
    if(!value.events.every(e=>e&&typeof e.id==='string'&&typeof e.sessionId==='string'&&validId(e.cardId)&&['learn','know'].includes(e.choice)&&typeof e.voided==='boolean'&&Number.isFinite(e.createdAt)))return false;
    const s=value.session;
    if(s!==null){
      if(!s)return false;
      if(s.pendingMeaning!=null&&!validId(s.pendingMeaning))return false;
      if(s.mode!==undefined&&!['saved','normal','practice'].includes(s.mode))return false;
      if(!s||typeof s.id!=='string'||!['active','completed','abandoned'].includes(s.status)||!CATEGORIES.some(c=>c.id===s.category)||!Array.isArray(s.baseIds)||!s.baseIds.every(validId)||!Array.isArray(s.repeatIds)||!s.repeatIds.every(validId)||!Array.isArray(s.skippedIds)||!s.skippedIds.every(validId)||!Array.isArray(s.queue)||!Number.isInteger(s.cursor)||s.cursor<0||s.cursor>s.queue.length)return false;
      if(!s.queue.every(e=>e&&validId(e.cardId)&&typeof e.exposureId==='string'&&typeof e.repeat==='boolean'))return false;
      if(s.status==='active'&&s.cursor>=s.queue.length)return false;
    }
    return true;
  }
  const api={DAY,CARDS,photoReady,reconcilePhotos,CATEGORIES,clone,uid,initial,eligible,start,startSaved,savedCards,current,commit,undo,skip,stats,validate};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;
  else root.GanpanCore=api;
})(typeof window!=='undefined'?window:globalThis);
