/* Only the user's own rank is shown; no player list is rendered. */
(() => {
 'use strict';
 function panel(league,{language='en'}={}){
  const rank=league.myRank.toLocaleString('en-US'),total=league.totalPlayers.toLocaleString('en-US');
  const standing=language==='ja'?`<small>${total}人中</small> ${rank}位`:`#${rank}<small> / ${total} players</small>`;
  return `<section class="league-panel" aria-labelledby="league-label"><div class="league-heading"><span class="league-eyebrow" id="league-label">MY RANK</span>${league.isDemo?'<span class="league-demo">DEMO</span>':''}</div><div class="league-standing"><strong>${standing}</strong></div>${league.isDemo?'<p class="league-disclaimer">Sample players, not real user rankings.</p>':''}</section>`;
 }
 window.GanpanLeaderboardView={panel};
})();
