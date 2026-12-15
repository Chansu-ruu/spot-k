/* Reviewed display pronunciation for the sign scenes currently used in learning. */
(function(root){
 'use strict';
 const romanization={
  pharmacy:'yak-guk',cafe:'ka-pe',laundry:'se-tak-so',bookstore:'seo-jeom',exit:'chul-gu',
  restaurant:'sik-dang','snack-shop':'bun-sik',gimbap:'gim-bap',barbecue:'go-git-jip',bakery:'ppang-jip',
  chicken:'chi-kin','cold-noodles':'naeng-myeon','rice-cakes':'tteok-jip',convenience:'pyeon-ui-jeom',
  mart:'ma-teu',market:'si-jang',clothes:'ot-ga-ge',shoes:'sin-bal',cosmetics:'hwa-jang-pum',
  flowers:'kkot-jip',souvenir:'gi-nyeom-pum',entrance:'ip-gu',subway:'ji-ha-cheol',parking:'ju-cha-jang',
  bicycle:'bo-gwan-so','hair-salon':'mi-yong-sil','post-office':'u-che-guk','real-estate':'bu-dong-san',
  hotel:'ho-tel',restroom:'hwa-jang-sil',library:'do-seo-gwan',park:'gong-won',museum:'bak-mul-gwan',
  'art-museum':'mi-sul-gwan',cinema:'yeong-hwa-gwan','tourist-info':'gwan-gwang an-nae-so',
  'no-entry':'chul-ip geum-ji','no-smoking':'geum-yeon','out-of-stock':'pum-jeol',takeaway:'po-jang',
  closed:'yeong-eop jong-ryo','rice-soup':'guk-bap',pizza:'pi-ja',noodles:'guk-su',dumplings:'man-du',
  'pork-cutlet':'don-ga-seu','raw-fish':'hoe-jip','korean-food':'han-sik','chinese-food':'jung-sik',
  'japanese-food':'il-sik',dessert:'di-jeo-teu','ice-cream':'a-i-seu-keu-rim',stationery:'mun-gu-jeom',
  'glasses-shop':'an-gyeong',butcher:'jeong-yuk-jeom',fruit:'gwa-il','fish-shop':'saeng-seon',
  checkout:'gye-san-dae','bus-stop':'beo-seu jeong-ryu-jang',taxi:'taek-si',tickets:'mae-pyo-so',
  transfer:'hwan-seung',platform:'seung-gang-jang',elevator:'el-li-be-i-teo',stairs:'gye-dan',
  escalator:'e-seu-keol-le-i-teo',crosswalk:'hoeng-dan-bo-do',airport:'gong-hang',
  terminal:'teo-mi-neol','rail-station':'gi-cha-yeok',boarding:'ta-neun got',
  alighting:'nae-ri-neun got','ticket-gate':'gae-chal-gu',laundromat:'ppal-lae-bang',
  barber:'i-bal-so',bank:'eun-haeng',parcel:'taek-bae',repair:'su-seon',
  'photo-studio':'sa-jin-gwan',printing:'in-swae',phone:'hyu-dae-pon',luggage:'jim bo-gwan',
  exchange:'hwan-jeon',hospital:'byeong-won',dentist:'chi-gwa',information:'an-nae-so',
  police:'gyeong-chal-seo','emergency-room':'eung-geup-sil','nursing-room':'su-yu-sil',
  'lost-property':'bun-sil-mul',open:'yeong-eop jung',break:'jun-bi jung',
  'regular-closed':'jeong-gi hyu-mu','temporary-closed':'im-si hyu-mu',
  'no-parking':'ju-cha geum-ji','emergency-exit':'bi-sang-gu',
  slippery:'mi-kkeu-reom ju-ui',construction:'gong-sa jung','sold-out':'mae-jin',
  reservation:'ye-yak jeon-yong'
 };
 const parts={
  gimbap:[['김','Seaweed'],['밥','Cooked rice']],
  laundry:[['세탁','Laundry'],['소','Place']],
  convenience:[['편의','Convenience'],['점','Store']],
  bookstore:[['서','Books'],['점','Store']],
  restaurant:[['식','Food'],['당','Place']],
  bakery:[['빵','Bread'],['집','Shop']],
  'rice-cakes':[['떡','Rice cakes'],['집','Shop']],
  flowers:[['꽃','Flowers'],['집','Shop']],
  parking:[['주차','Parking'],['장','Place']],
  'hair-salon':[['미용','Beauty'],['실','Room']],
  library:[['도서','Books'],['관','Facility']],
  'art-museum':[['미술','Art'],['관','Gallery']],
  cinema:[['영화','Movies'],['관','Theater']]
 };
 const api={romanization,parts};
 if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanPronunciation=api;
})(typeof window!=='undefined'?window:globalThis);
