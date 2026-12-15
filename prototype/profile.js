/* Local-only personalization. Calendar days follow the device's local timezone. */
(function(root){
 'use strict';
 const choices={gender:['male','female'],hair:['short','bob','curly','bun','waves','pixie'],outfit:['tee','hoodie','jacket'],skin:['light','warm','tan','deep'],color:['purple','mint','peach','blue'],face:['oval','round','defined'],eyes:['almond','round','soft'],hairColor:['espresso','chestnut','honey','silver'],accessory:['none','round-glasses','square-glasses','earrings']};
 const defaults={gender:'male',genderChosen:false,hair:'short',outfit:'tee',skin:'warm',color:'purple',face:'oval',eyes:'almond',hairColor:'espresso',accessory:'none',created:false};
 const ids=(typeof module!=='undefined'&&module.exports?require('./catalog.js'):root.GanpanCatalog).cards.map(c=>c.id);
 const clone=s=>JSON.parse(JSON.stringify(s));
 const dayKey=(date=new Date())=>{const d=new Date(date);return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;};
 function dayNumber(key){if(typeof key!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(key))return NaN;const [y,m,d]=key.split('-').map(Number),stamp=Date.UTC(y,m-1,d),date=new Date(stamp);return date.getUTCFullYear()===y&&date.getUTCMonth()===m-1&&date.getUTCDate()===d?stamp/86400000:NaN;}
 const validPhoto=value=>typeof value==='string'&&value.length<=250000&&/^data:image\/jpeg;base64,[A-Za-z0-9+/]+={0,2}$/.test(value);
 function normalize(state){
  const next=clone(state),a=state.avatar||{},g=state.game||{},identity=state.identity||{};
  next.avatar={...defaults};
  for(const key of Object.keys(choices))if(choices[key].includes(a[key]))next.avatar[key]=a[key];
  next.avatar.created=a.created===true;
  next.avatar.genderChosen=a.genderChosen===true&&choices.gender.includes(a.gender);
  next.favorites=[...new Set((Array.isArray(state.favorites)?state.favorites:[]).filter(id=>ids.includes(id)))];
  next.quizDays=[...new Set((Array.isArray(state.quizDays)?state.quizDays:[]).filter(key=>Number.isFinite(dayNumber(key))))].sort();
  next.game={xp:Number.isSafeInteger(g.xp)&&g.xp>=0?g.xp:0,hearts:Number.isInteger(g.hearts)?Math.max(0,Math.min(5,g.hearts)):5,heartsDay:Number.isFinite(dayNumber(g.heartsDay))?g.heartsDay:dayKey(),combo:Number.isInteger(g.combo)&&g.combo>=0?g.combo:0,attemptIds:[...new Set((Array.isArray(g.attemptIds)?g.attemptIds:[]).filter(id=>typeof id==='string'&&id.length>0))].slice(-500)};
  const nickname=typeof identity.nickname==='string'?identity.nickname.trim():'';
  next.identity={nickname:Array.from(nickname).length<=20&&!/[\u0000-\u001f\u007f]/.test(nickname)?nickname:'',photoDataUrl:validPhoto(identity.photoDataUrl)?identity.photoDataUrl:null};
  return next;
 }
 function saveIdentity(state,{nickname,photoDataUrl}){
  if(typeof nickname!=='string'||Array.from(nickname.trim()).length>20||/[\u0000-\u001f\u007f]/.test(nickname))throw Error('INVALID_NICKNAME');
  if(photoDataUrl!==null&&!validPhoto(photoDataUrl))throw Error('INVALID_PROFILE_PHOTO');
  const next=normalize(state);next.identity={nickname:nickname.trim(),photoDataUrl};return next;
 }
 function saveAvatar(state,avatar){if(!avatar)throw Error('INVALID_AVATAR');for(const key of Object.keys(choices))if((['hair','outfit','skin','color'].includes(key)||avatar[key]!==undefined)&&!choices[key].includes(avatar[key]))throw Error('INVALID_AVATAR');const next=normalize(state);next.avatar={...normalize({avatar}).avatar,created:true};return next;}
 function toggleFavorite(state,id){if(!ids.includes(id))throw Error('INVALID_CARD');const next=normalize(state);next.favorites=next.favorites.includes(id)?next.favorites.filter(item=>item!==id):[...next.favorites,id];return next;}
 function recordQuiz(state,now=new Date()){const next=normalize(state),key=dayKey(now);if(!Number.isFinite(dayNumber(key)))throw Error('INVALID_DATE');next.quizDays=[...new Set([...next.quizDays,key])].sort();return next;}
 function gameState(state,now=new Date()){
  const g=normalize(state).game,today=dayKey(now);
  return g.heartsDay===today?g:{...g,hearts:5,heartsDay:today,combo:0};
 }
 function recordQuizAnswer(state,attempt,now=new Date()){
  if(!attempt||typeof attempt.attemptId!=='string'||!attempt.attemptId||typeof attempt.correct!=='boolean')throw Error('INVALID_QUIZ_ATTEMPT');
  const next=normalize(state),g=gameState(next,now);
  if(g.attemptIds.includes(attempt.attemptId))return next;
  g.attemptIds=[...g.attemptIds,attempt.attemptId].slice(-500);
  if(attempt.correct){if(g.hearts>0)g.xp+=10;g.combo+=1;next.quizDays=[...new Set([...next.quizDays,dayKey(now)])].sort();}
  else{g.hearts=Math.max(0,g.hearts-1);g.combo=0;}
  next.game=g;
  return next;
 }
 function streak(state,now=new Date()){
  const today=dayNumber(dayKey(now)),keys=[...(state.quizDays||[]),...(state.events||[]).filter(e=>!e.voided&&Number.isFinite(e.createdAt)).map(e=>dayKey(e.createdAt))];
  const days=[...new Set(keys.map(dayNumber).filter(n=>Number.isFinite(n)&&n<=today))].sort((a,b)=>a-b);
  let best=0,run=0,previous=-Infinity;for(const day of days){run=day===previous+1?run+1:1;best=Math.max(best,run);previous=day;}
  const last=days.at(-1),gap=last===undefined?null:today-last,current=gap!==null&&gap<=1?run:0;
  return {current,best,today:gap===0,gap,mood:gap!==null&&gap>=3?'angry':current>=3?'delighted':gap===0?'happy':'neutral',days:days.length};
 }
 let portraitId=0;
 function avatarSVG(avatar=defaults,mood='neutral'){
  const a=normalize({avatar}).avatar;
  mood=['neutral','happy','delighted','angry'].includes(mood)?mood:'neutral';
  // Each preview gets unique paint IDs, including portraits inside choice buttons.
  const id='portrait-'+(++portraitId),paint=name=>'url(#'+id+'-'+name+')';
  const skins={light:['#ffe7d2','#e6b79d'],warm:['#edc09b','#c68b68'],tan:['#cb926a','#995e40'],deep:['#976449','#633c30']};
  const [skin,shadow]=skins[a.skin],color={purple:'#9873de',mint:'#66ad9d',peach:'#e6a18c',blue:'#79a8cf'}[a.color];
  const hair={espresso:['#44343e','#241e2b'],chestnut:['#91654d','#51382f'],honey:['#d2ac71','#9a7244'],silver:['#c2bfd0','#777686']}[a.hairColor];
  const face={oval:'M60 88C60 56 140 56 140 88L137 117Q131 145 100 152Q69 145 63 117Z',round:'M56 89C56 55 144 55 144 89L143 115Q139 149 100 151Q61 149 57 115Z',defined:'M59 86C59 56 141 56 141 86L138 120 124 142 100 151 76 142 62 120Z'}[a.face];
  const back={
   short:'M54 103Q43 48 72 38Q93 21 126 40Q153 49 146 107L132 105 66 105Z',
   bob:'M50 167Q43 138 46 92Q42 32 98 32Q155 29 156 92L158 167Q137 178 124 165L75 168Z',
   curly:'M48 125Q29 111 41 94Q23 78 40 61Q33 41 58 39Q66 20 88 30Q110 16 128 34Q154 29 158 52Q180 66 161 85Q172 107 151 123L131 127 69 128Z',
   bun:'M75 37Q66 7 97 8Q128 5 131 29L121 46ZM51 111Q42 38 98 34Q158 28 149 109L132 118 67 118Z',
   waves:'M41 185Q24 166 42 143Q29 125 43 103Q38 33 98 31Q158 28 160 97Q172 119 159 143Q178 162 158 185L126 179 74 181Z',
   pixie:'M52 110Q37 71 55 51Q70 29 108 33Q155 26 148 92L140 111 130 87 69 84 63 116Z'
  }[a.hair];
  const front={
   short:'M54 94Q39 50 74 38Q110 21 139 49L147 85 135 103 132 71Q108 89 81 68Q72 84 61 90L61 109Z',
   bob:'M49 104Q41 35 99 32Q149 26 153 92L143 130 135 100 132 62Q104 84 64 74L60 134 49 153Z',
   curly:'M52 93Q36 82 44 64Q35 49 61 44Q60 30 81 38Q96 22 111 37Q133 29 138 48Q162 44 155 67Q169 79 147 97L136 85Q125 88 119 72Q103 83 93 69Q77 83 65 76L62 99Z',
   bun:'M51 99Q43 37 99 34Q155 29 149 100L137 112 132 70Q105 72 88 52Q77 75 64 80L62 113Z',
   waves:'M45 115Q37 38 98 31Q151 27 158 90Q155 115 144 129L138 106Q152 78 124 57Q107 81 67 80Q54 103 67 123L58 148Q42 137 45 115Z',
   pixie:'M51 98Q37 49 78 35Q116 22 144 43Q154 56 143 75Q116 97 83 79Q107 72 111 55Q77 79 64 83L62 109Z'
  }[a.hair];
  const happy=mood==='happy'||mood==='delighted';
  const eyeShape=a.eyes==='round'?'M73 103Q81 92 89 103Q81 114 73 103Z':a.eyes==='soft'?'M72 103Q81 98 90 104Q80 110 72 103Z':'M72 103Q81 94 90 103Q81 110 72 103Z';
  const eye=(mirror=false)=>`<g ${mirror?'transform="translate(200 0) scale(-1 1)"':''}>${mood==='delighted'?'<path d="M73 103Q81 93 90 103" fill="none" stroke="#4b3440" stroke-width="2.8" stroke-linecap="round"/>':`<path d="${eyeShape}" fill="#fff9ee"/><ellipse cx="81" cy="103" rx="3.6" ry="4.6" fill="#665448"/><circle cx="81" cy="103" r="2.4" fill="#332933"/><circle cx="82" cy="101" r="1.2" fill="white"/><path d="M72 103Q81 ${a.eyes==='soft'?98:94} 90 103" fill="none" stroke="#4b3440" stroke-width="1.8" stroke-linecap="round"/>`}<path d="${mood==='angry'?'M72 89 90 96':happy?'M72 92Q81 86 90 91':'M72 92Q81 88 90 93'}" fill="none" stroke="${hair[1]}" stroke-width="3" stroke-linecap="round"/></g>`;
  const mouth=mood==='delighted'?'<path d="M85 125Q100 132 115 125Q112 141 100 140Q88 140 85 125Z" fill="#693c43"/><path d="M88 127Q100 131 112 127L110 131Q100 134 90 131Z" fill="#fff9ed"/>':mood==='angry'?'<path d="M88 134Q100 126 112 134" fill="none" stroke="#874f4c" stroke-width="2.5" stroke-linecap="round"/>':happy?'<path d="M87 128Q100 140 113 128" fill="#aa655e" stroke="#8b4e4d" stroke-width="1.5"/><path d="M90 129Q100 134 110 129" fill="none" stroke="#ffede0" stroke-width="2"/>':'<path d="M89 130Q100 134 111 130" fill="none" stroke="#975951" stroke-width="2.4" stroke-linecap="round"/><path d="M95 136h10" stroke="#fff2df" stroke-opacity=".25" stroke-width="2" stroke-linecap="round"/>';
  const clothing=a.outfit==='hoodie'?`<path d="M69 168 79 155Q100 164 121 155L134 168 119 187 99 177 81 187Z" fill="${color}" stroke="#332449" stroke-opacity=".16" stroke-width="2"/><path d="M84 183v28m31-28v28" stroke="#faf5ff" stroke-width="3" stroke-linecap="round"/><path d="M78 235 83 219h32l9 16" fill="none" stroke="#332449" stroke-opacity=".18" stroke-width="2"/>`:a.outfit==='jacket'?'<path d="M83 164h34l8 76H75Z" fill="#f6f0ee"/><path d="m71 164 24 76H66l6-43-9-6Zm58 0-24 76h29l-6-43 9-6Z" fill="#ffffff" fill-opacity=".22"/><path d="m74 174 14 28-13 8m51-36-14 28 13 8" fill="none" stroke="#332449" stroke-opacity=".25" stroke-width="2"/><path d="M142 204h21" stroke="#332449" stroke-opacity=".25" stroke-width="3"/>':'<path d="M79 164Q100 188 121 164" fill="none" stroke="#fff6ed" stroke-width="8"/><path d="M78 168Q100 191 122 168" fill="none" stroke="#332449" stroke-opacity=".14" stroke-width="2"/><path d="M53 191 50 233m97-42 3 42" stroke="#332449" stroke-opacity=".13" stroke-width="2"/>';
  const accessory=a.accessory.includes('glasses')?`<g fill="#f4ecff" fill-opacity=".12" stroke="${a.accessory==='round-glasses'?'#8e694b':'#493e53'}" stroke-width="2.3">${a.accessory==='round-glasses'?'<circle cx="80" cy="104" r="15"/><circle cx="120" cy="104" r="15"/>':'<rect x="64" y="92" width="32" height="25" rx="6"/><rect x="104" y="92" width="32" height="25" rx="6"/>'}<path d="M95 101q5-4 10 0m-40-3-8-4m78 4 8-4" fill="none"/></g>`:a.accessory==='earrings'?'<g fill="none" stroke="#e7bf72" stroke-width="3"><ellipse cx="58" cy="123" rx="5" ry="8"/><ellipse cx="142" cy="123" rx="5" ry="8"/></g>':'';
  return `<svg class="personal-avatar" data-mood="${mood}" data-avatar="${encodeURIComponent(JSON.stringify(a))}" viewBox="0 0 200 240" role="img" aria-label="Your avatar: ${mood}"><defs><linearGradient id="${id}-skin" x2=".8" y2="1"><stop stop-color="${skin}"/><stop offset="1" stop-color="${shadow}"/></linearGradient><linearGradient id="${id}-hair" x2=".7" y2="1"><stop stop-color="${hair[0]}"/><stop offset="1" stop-color="${hair[1]}"/></linearGradient><linearGradient id="${id}-shirt" x2=".8" y2="1"><stop stop-color="${color}"/><stop offset="1" stop-color="${{purple:'#7553b6',mint:'#458c7c',peach:'#c77e69',blue:'#537fa5'}[a.color]}"/></linearGradient><clipPath id="${id}-frame"><rect width="200" height="240" rx="36"/></clipPath></defs><g clip-path="${paint('frame')}"><circle cx="100" cy="123" r="92" fill="#e9def6"/><circle cx="151" cy="50" r="15" fill="#f5edfc"/><path d="${back}" fill="${paint('hair')}"/><path d="M22 240v-31Q22 178 75 163h50q53 15 53 46v31" fill="${paint('shirt')}"/><path d="M84 138h32l4 28q-20 23-40 0Z" fill="${paint('skin')}"/><path d="M84 143q16 17 32 0v11q-16 12-32 0Z" fill="${shadow}" opacity=".5"/>${clothing}<g fill="${shadow}"><ellipse cx="59" cy="106" rx="8" ry="14"/><ellipse cx="141" cy="106" rx="8" ry="14"/></g><path d="${face}" fill="${paint('skin')}"/><path d="M97 105 93 120q7 5 14 0" fill="none" stroke="${shadow}" stroke-width="2" stroke-linecap="round"/><path d="M100 104v11" stroke="#fff7e6" stroke-opacity=".24" stroke-width="3" stroke-linecap="round"/><ellipse cx="72" cy="120" rx="10" ry="5" fill="#de8f89" opacity=".24"/><ellipse cx="128" cy="120" rx="10" ry="5" fill="#de8f89" opacity=".24"/>${eye()}${eye(true)}${mouth}<path d="${front}" fill="${paint('hair')}"/><path d="M62 59Q78 38 103 41M66 64Q80 47 98 46" fill="none" stroke="${hair[0]}" stroke-width="2.5" stroke-linecap="round" opacity=".55"/>${accessory}</g></svg>`;
 }
 const api={choices,defaults,normalize,saveIdentity,saveAvatar,toggleFavorite,recordQuiz,gameState,recordQuizAnswer,streak,dayKey,avatarSVG};if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanProfile=api;
})(typeof window!=='undefined'?window:globalThis);
