/* Prototype ranking. Rivals are examples, never real user data. */
(function(root){
 'use strict';
 const Atlas=typeof module!=='undefined'&&module.exports?require('./atlas.js'):root.GanpanAtlas;
 const demoRivals=Object.freeze([15,11,8,6,5,4,3,2,1,0,0]);

 // A live service can return these aggregates without sending a player list.
 function fromAggregate({myCount,totalPlayers,playersAhead,isDemo=false}){
  if(!Number.isSafeInteger(myCount)||myCount<0)throw new RangeError('Count must be a non-negative integer');
  if(!Number.isSafeInteger(totalPlayers)||totalPlayers<1)throw new RangeError('Total players must be a positive integer');
  if(!Number.isSafeInteger(playersAhead)||playersAhead<0||playersAhead>=totalPlayers)throw new RangeError('Players ahead must be within the player count');
  return {isDemo,totalPlayers,myRank:playersAhead+1,myCount,currentTier:Atlas.calculateTier(myCount).currentTier};
 }

 function calculate(myCount,rivals=demoRivals){
  if(!Array.isArray(rivals)||rivals.some(count=>!Number.isSafeInteger(count)||count<0))throw new TypeError('Invalid rival counts');
  return fromAggregate({myCount,totalPlayers:rivals.length+1,playersAhead:rivals.filter(count=>count>myCount).length,isDemo:true});
 }

 const api={demoRivals,calculate,fromAggregate};
 if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanLeaderboard=api;
})(typeof window!=='undefined'?window:globalThis);
