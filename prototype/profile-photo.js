(function(root){
 'use strict';
 const SIDE=224,MAX_FILE=15_000_000,MAX_DATA=250_000;
 function squareCrop(width,height){
  if(!Number.isFinite(width)||!Number.isFinite(height)||width<=0||height<=0)throw Error('INVALID_IMAGE_DIMENSIONS');
  const side=Math.min(width,height);
  return {sx:(width-side)/2,sy:(height-side)/2,side};
 }
 async function preparePhoto(file,env={}){
  if(!file||!/^image\/(jpeg|png|webp|heic|heif)$/i.test(file.type)||!Number.isFinite(file.size)||file.size>MAX_FILE||file.size<=0)throw Error('INVALID_IMAGE_FILE');
  const urls=env.urls||URL,createImage=env.createImage||(()=>new Image()),createCanvas=env.createCanvas||(()=>document.createElement('canvas'));
  const objectUrl=urls.createObjectURL(file);
  try{
   const image=createImage();
   await new Promise((resolve,reject)=>{image.onload=resolve;image.onerror=()=>reject(Error('PHOTO_DECODE_FAILED'));image.src=objectUrl;});
   const {sx,sy,side}=squareCrop(image.naturalWidth,image.naturalHeight);
   const canvas=createCanvas();canvas.width=SIDE;canvas.height=SIDE;
   const context=canvas.getContext('2d');if(!context)throw Error('PHOTO_PROCESSING_FAILED');
   context.fillStyle='#fff';context.fillRect(0,0,SIDE,SIDE);
   context.drawImage(image,sx,sy,side,side,0,0,SIDE,SIDE);
   let dataUrl=canvas.toDataURL('image/jpeg',.78);
   if(dataUrl.length>MAX_DATA)dataUrl=canvas.toDataURL('image/jpeg',.55);
   if(dataUrl.length>MAX_DATA||!/^data:image\/jpeg;base64,[A-Za-z0-9+/]+={0,2}$/.test(dataUrl))throw Error('PHOTO_PROCESSING_FAILED');
   return dataUrl;
  }finally{urls.revokeObjectURL(objectUrl);}
 }
 const api={squareCrop,preparePhoto};
 if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanProfilePhoto=api;
})(typeof window!=='undefined'?window:globalThis);
