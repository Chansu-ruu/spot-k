/* Real photographs with manually verified target-word coordinates. */
(function(root){
const photos={
  "pharmacy": {
    "image": "assets/sign-pharmacy.jpg",
    "title": "COVID19 South Korea pharmacy long line.jpg",
    "author": "Rickinasia",
    "license": "CC BY-SA 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:COVID19_South_Korea_pharmacy_long_line.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      227,
      246,
      66,
      57
    ],
    "view": [
      0,
      140,
      450,
      420
    ]
  },
  "out-of-stock": {
    "image": "assets/sign-out-of-stock.jpg",
    "title": "COVID19 South Korea pharmacy with sold out sign.jpg",
    "author": "Rickinasia",
    "license": "CC BY-SA 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:COVID19_South_Korea_pharmacy_with_sold_out_sign.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      229,
      316,
      116,
      58
    ],
    "view": [
      120,
      155,
      330,
      400
    ]
  },
  "laundry": {
    "image": "assets/sign-laundry.jpg",
    "title": "20200806 164454 things places in south korea IMG 9607.jpg",
    "author": "Choi Kwang-mo",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:20200806_164454_things_places_in_south_korea_IMG_9607.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      393,
      132,
      265,
      104
    ],
    "view": [
      265,
      80,
      470,
      470
    ]
  },
  "market": {
    "image": "assets/sign-market.jpg",
    "title": "Sokcho Central Market 01.jpg",
    "author": "Bernard Gagnon",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:Sokcho_Central_Market_01.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 655,
    "box": [
      591,
      333,
      128,
      85
    ],
    "view": [
      270,
      235,
      490,
      350
    ]
  },
  "parking": {
    "image": "assets/sign-parking.jpg",
    "title": "-83wiki.jpg",
    "author": "Park taeho",
    "license": "CC BY-SA 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:-83wiki.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 1207,
    "box": [
      618,
      372,
      145,
      87
    ],
    "view": [
      418,
      220,
      440,
      410
    ]
  },
  "post-office": {
    "image": "assets/sign-post-office.jpg",
    "title": "인천학익동 우체국 간판 2024.jpg",
    "author": "Narubaru7",
    "license": "CC BY-SA 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:%EC%9D%B8%EC%B2%9C%ED%95%99%EC%9D%B5%EB%8F%99_%EC%9A%B0%EC%B2%B4%EA%B5%AD_%EA%B0%84%ED%8C%90_2024.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      653,
      367,
      66,
      142
    ],
    "view": [
      550,
      230,
      270,
      390
    ]
  },
  "library": {
    "image": "assets/sign-library.jpg",
    "title": "춘천시립도서관 간판.jpg",
    "author": "Sadopaul",
    "license": "CC BY 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:%EC%B6%98%EC%B2%9C%EC%8B%9C%EB%A6%BD%EB%8F%84%EC%84%9C%EA%B4%80_%EA%B0%84%ED%8C%90.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      502,
      227,
      187,
      70
    ],
    "view": [
      170,
      150,
      640,
      390
    ]
  },
  "museum": {
    "image": "assets/sign-museum.jpg",
    "title": "국립춘천박물관 간판.jpg",
    "author": "Sadopaul",
    "license": "CC BY 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:%EA%B5%AD%EB%A6%BD%EC%B6%98%EC%B2%9C%EB%B0%95%EB%AC%BC%EA%B4%80_%EA%B0%84%ED%8C%90.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 1280,
    "box": [
      426,
      669,
      122,
      374
    ],
    "view": [
      345,
      415,
      280,
      680
    ]
  },
  "bicycle": {
    "image": "assets/sign-bicycle.jpg",
    "title": "보성체육공원 자전거 보관소.jpg",
    "author": "Hwan",
    "license": "CC BY-SA 2.0 kr",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/2.0/kr/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:%EB%B3%B4%EC%84%B1%EC%B2%B4%EC%9C%A1%EA%B3%B5%EC%9B%90_%EC%9E%90%EC%A0%84%EA%B1%B0_%EB%B3%B4%EA%B4%80%EC%86%8C.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 1707,
    "box": [
      660,
      793,
      173,
      66
    ],
    "view": [
      350,
      700,
      510,
      420
    ]
  },
  "mart": {
    "image": "assets/sign-mart.jpg",
    "title": "Korea-Jejudo-Citrus-01.jpg",
    "author": "karendotcom127",
    "license": "CC BY 2.0",
    "licenseUrl": "https://creativecommons.org/licenses/by/2.0",
    "source": "https://commons.wikimedia.org/wiki/File:Korea-Jejudo-Citrus-01.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      702,
      62,
      130,
      66
    ],
    "view": [
      445,
      15,
      460,
      400
    ]
  },
  "park": {
    "image": "assets/sign-park.jpg",
    "title": "Haneul-Park(sign).jpg",
    "author": "Vanessaliam",
    "license": "CC BY-SA 3.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/3.0",
    "source": "https://commons.wikimedia.org/wiki/File:Haneul-Park(sign).jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 1280,
    "box": [
      393,
      652,
      181,
      379
    ],
    "view": [
      260,
      400,
      430,
      720
    ]
  },
  "takeaway": {
    "image": "assets/sign-takeaway.jpg",
    "title": "20200806 170238 things places in south korea IMG 9650.jpg",
    "author": "Choi Kwang-mo",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:20200806_170238_things_places_in_south_korea_IMG_9650.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      482,
      338,
      76,
      57
    ],
    "view": [
      375,
      250,
      300,
      380
    ]
  },
  "cold-noodles": {
    "image": "assets/sign-cold-noodles.jpg",
    "title": "20200806 170716 things places in south korea IMG 9671.jpg",
    "author": "Choi Kwang-mo",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:20200806_170716_things_places_in_south_korea_IMG_9671.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      106,
      340,
      54,
      42
    ],
    "view": [
      60,
      260,
      435,
      330
    ]
  },
  "real-estate": {
    "image": "assets/sign-real-estate.jpg",
    "title": "20200806 171530 things places in south korea IMG 9690.jpg",
    "author": "Choi Kwang-mo",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:20200806_171530_things_places_in_south_korea_IMG_9690.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      402,
      526,
      165,
      88
    ],
    "view": [
      250,
      450,
      400,
      270
    ]
  },
  "entrance": {
    "image": "assets/sign-entrance.jpg",
    "title": "Expo 2012 International pavilion Romania.JPG",
    "author": "hyolee2",
    "license": "CC BY-SA 3.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/3.0",
    "source": "https://commons.wikimedia.org/wiki/File:Expo_2012_International_pavilion_Romania.JPG",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      721,
      368,
      25,
      17
    ],
    "view": [
      640,
      320,
      190,
      240
    ]
  },
  "restroom": {
    "image": "assets/sign-restroom.jpg",
    "title": "화장실.jpg",
    "author": "sarang 사탕",
    "license": "Public domain",
    "licenseUrl": "",
    "source": "https://commons.wikimedia.org/wiki/File:%ED%99%94%EC%9E%A5%EC%8B%A4.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 337,
    "box": [
      7,
      24,
      650,
      310
    ],
    "view": [
      0,
      0,
      960,
      337
    ]
  },
  "restaurant": {
    "image": "assets/sign-restaurant.jpg",
    "title": "223 교대 식당.jpg",
    "author": "ko:User:Pectus Solentis (前 ko:User:바리반디)",
    "license": "CC BY-SA 2.0 kr",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/2.0/kr/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:223_%EA%B5%90%EB%8C%80_%EC%8B%9D%EB%8B%B9.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      133,
      74,
      101,
      57
    ],
    "view": [
      80,
      22,
      300,
      310
    ]
  },
  "no-entry": {
    "image": "assets/sign-no-entry.jpg",
    "title": "202403 Wall and Warning Sign of Yongsan Park.jpg",
    "author": "MNXANL",
    "license": "CC BY-SA 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
    "source": "https://commons.wikimedia.org/wiki/File:202403_Wall_and_Warning_Sign_of_Yongsan_Park.jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 720,
    "box": [
      709,
      282,
      69,
      29
    ],
    "view": [
      570,
      160,
      310,
      300
    ]
  },
  "exit": {
    "image": "assets/sign-exit.jpg",
    "title": "20260609 삼성역 출구 안내판.jpg",
    "author": "Striker9498",
    "license": "CC0",
    "licenseUrl": "http://creativecommons.org/publicdomain/zero/1.0/deed.en",
    "source": "https://commons.wikimedia.org/wiki/File:20260609_%EC%82%BC%EC%84%B1%EC%97%AD_%EC%B6%9C%EA%B5%AC_%EC%95%88%EB%82%B4%ED%8C%90.jpg",
    "width": 960,
    "height": 720,
    "box": [
      347,
      88,
      86,
      58
    ],
    "view": [
      135,
      15,
      720,
      590
    ],
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline."
  },
  "no-smoking": {
    "image": "assets/sign-no-smoking.jpg",
    "title": "No smoking signs (9636101300).jpg",
    "author": "socialwalker",
    "license": "CC BY 2.0",
    "licenseUrl": "https://creativecommons.org/licenses/by/2.0",
    "source": "https://commons.wikimedia.org/wiki/File:No_smoking_signs_(9636101300).jpg",
    "changes": "Original photo unchanged. Interface crops the view and adds a red target outline.",
    "width": 960,
    "height": 1441,
    "box": [
      325,
      851,
      47,
      32
    ],
    "view": [
      240,
      780,
      280,
      310
    ]
  }
};
const generated=(id,title,box,view=[0,0,1024,1300])=>({
  image:`assets/generated-${id}.png`,kind:'generated',title,author:'OpenAI image generation',
  license:'Project-generated prototype asset',source:'Generated for this local Korean sign study prototype with the built-in image generation tool.',
  changes:'Generated street-scene illustration; the interface adds a red target outline.',width:1024,height:1536,box,view
});
Object.assign(photos,{
  cafe:generated('cafe','Seoul café street scene',[530,255,230,135]),
  gimbap:generated('gimbap','Seoul gimbap restaurant street scene',[475,185,385,250]),
  'snack-shop':generated('snack-shop','Seoul snack restaurant street scene',[345,155,460,285]),
  bakery:generated('bakery','Seoul bakery street scene',[490,140,345,230]),
  chicken:generated('chicken','Seoul chicken restaurant street scene',[355,250,335,255]),
  convenience:generated('convenience','Seoul convenience-store street scene',[330,345,355,240]),
  clothes:generated('clothes','Seoul clothing-boutique street scene',[385,325,310,175]),
  shoes:generated('shoes','Seoul shoe-shop street scene',[470,155,360,250]),
  cosmetics:generated('cosmetics','Seoul cosmetics-shop street scene',[440,270,380,190]),
  flowers:generated('flowers','Seoul flower-shop street scene',[415,125,270,200]),
  souvenir:generated('souvenir','Seoul souvenir-shop street scene',[300,280,355,240]),
  bookstore:generated('bookstore','Seoul bookstore street scene',[680,185,180,195]),
  'hair-salon':generated('hair-salon','Seoul hair-salon street scene',[330,175,420,250]),
  hotel:generated('hotel','Seoul hotel entrance street scene',[420,235,260,200]),
  subway:generated('subway','Seoul subway entrance street scene',[295,480,390,125]),
  'art-museum':generated('art-museum','Seoul art-museum street scene',[470,425,285,195]),
  'rice-cakes':generated('rice-cakes','Seoul rice-cake market street scene',[390,250,400,210]),
  barbecue:generated('barbecue','Seoul barbecue-restaurant street scene',[430,285,430,190]),
  cinema:generated('cinema','Seoul cinema street scene',[315,350,460,225]),
  'tourist-info':generated('tourist-info','Seoul tourist-information-center scene',[410,385,520,220])
});
// Each panel is a photographed street or facility scene. The card view crops to
// one panel; the red outline uses coordinates within the original contact sheet.
const sheetScenes=[
  ['food',3,3,[
    ['pizza',160,38,155,83],['noodles',145,50,145,84],['dumplings',180,50,150,85],
    ['pork-cutlet',120,45,195,88],['raw-fish',168,49,150,90],['dessert',135,45,205,88],
    ['ice-cream',75,25,275,92],['stationery',125,40,180,80],['glasses-shop',145,54,190,90]
  ]],
  ['market-transit',3,3,[
    ['butcher',110,25,270,110],['fruit',150,25,200,110],['fish-shop',150,25,200,110],
    ['bus-stop',72,96,128,65],['tickets',112,111,230,100],['transfer',100,43,200,100],
    ['platform',90,45,270,80],['elevator',136,25,230,110],['stairs',175,20,165,100]
  ]],
  ['transit',3,3,[
    ['escalator',120,45,290,90],['crosswalk',260,155,150,75],['airport',55,130,215,125],
    ['terminal',125,65,200,110],['rail-station',110,70,210,100],['boarding',120,35,210,100],
    ['alighting',160,60,210,95],['ticket-gate',160,35,220,105],['laundromat',160,45,210,110]
  ]],
  ['services',3,3,[
    ['barber',132,30,230,110],['bank',165,40,150,95],['parcel',160,35,220,105],
    ['repair',90,28,230,120],['photo-studio',80,50,250,100],['printing',100,30,220,120],
    ['phone',30,45,200,90],['luggage',100,55,180,95],['exchange',116,45,240,100]
  ]],
  ['facilities',3,3,[
    ['hospital',170,85,140,85],['dentist',120,65,175,105],['information',165,130,145,80],
    ['police',130,58,265,105],['emergency-room',65,45,250,95],['nursing-room',215,80,145,90],
    ['lost-property',135,45,200,90],['open',145,145,145,80],['break',185,90,165,90]
  ]],
  ['food-notices',3,3,[
    ['rice-soup',170,28,180,100],['korean-food',145,55,190,100],['chinese-food',110,38,225,95],
    ['japanese-food',150,45,180,110],['checkout',150,40,220,95],['taxi',200,95,150,90],
    ['closed',135,145,200,85],['regular-closed',125,90,230,90],['temporary-closed',145,100,210,100]
  ]],
  ['notices',3,2,[
    ['no-parking',180,245,235,110],['emergency-exit',190,120,225,95],['slippery',160,275,260,85],
    ['construction',125,325,235,95],['sold-out',140,210,240,110],['reservation',110,170,270,90]
  ]]
];
for(const [sheet,columns,rows,scenes] of sheetScenes){
 const cell=columns===3&&rows===2?512:418;
 const gutter=columns===3&&rows===2?4:0;
 const width=columns===3&&rows===2?1536:1254;
 const height=columns===3&&rows===2?1024:1254;
 scenes.forEach(([id,bx,by,bw,bh],i)=>{
  const col=i%columns,row=Math.floor(i/columns);
  const left=col*cell+gutter,top=row*cell+gutter;
  const view=[left,top,cell-gutter*2,cell-gutter*2];
  photos[id]={
   image:`assets/sign-sheet-${sheet}.png`,kind:'generated',
   title:`Korean street scene: ${id}`,author:'OpenAI image generation',
   license:'Project-generated prototype asset',
   source:'Generated for the K-Spot prototype; this is a simulated street photograph.',
   changes:'One scene cropped from a generated contact sheet; the interface adds a red target outline.',
   width,height,box:[left+bx,top+by,bw,bh],view,fullView:view
  };
 });
}
photos.laundromat={
 image:'assets/sign-laundromat.jpg',
 title:'20200806 171606 things places in south korea IMG 9693.jpg',
 author:'Choi Kwang-mo',license:'CC0',
 licenseUrl:'http://creativecommons.org/publicdomain/zero/1.0/deed.en',
 source:'https://commons.wikimedia.org/wiki/File:20200806_171606_things_places_in_south_korea_IMG_9693.jpg',
 changes:'Original photo unchanged. Interface crops the view and adds a red target outline.',
 width:960,height:720,box:[597,186,170,100],view:[140,75,670,470]
};
// Text-only bounds reviewed against all 100 scene previews, in source coordinates.
const reviewedBoxes={
  "cafe": [
    520,
    247,
    253,
    158
  ],
  "gimbap": [
    470,
    181,
    372,
    265
  ],
  "snack-shop": [
    330,
    144,
    447,
    311
  ],
  "bakery": [
    486,
    169,
    335,
    220
  ],
  "chicken": [
    346,
    260,
    335,
    253
  ],
  "convenience": [
    321,
    350,
    364,
    253
  ],
  "clothes": [
    371,
    330,
    335,
    203
  ],
  "shoes": [
    449,
    140,
    360,
    294
  ],
  "cosmetics": [
    416,
    297,
    397,
    187
  ],
  "flowers": [
    416,
    160,
    244,
    178
  ],
  "souvenir": [
    288,
    305,
    356,
    228
  ],
  "bookstore": [
    664,
    284,
    191,
    125
  ],
  "hair-salon": [
    317,
    218,
    410,
    232
  ],
  "hotel": [
    400,
    264,
    261,
    174
  ],
  "subway": [
    284,
    474,
    410,
    154
  ],
  "art-museum": [
    462,
    449,
    273,
    166
  ],
  "rice-cakes": [
    392,
    260,
    393,
    211
  ],
  "barbecue": [
    420,
    305,
    405,
    187
  ],
  "cinema": [
    305,
    371,
    467,
    211
  ],
  "tourist-info": [
    466,
    396,
    443,
    191
  ],
  "pizza": [
    158,
    42,
    155,
    80
  ],
  "noodles": [
    563,
    42,
    142,
    80
  ],
  "dumplings": [
    1006,
    40,
    155,
    83
  ],
  "pork-cutlet": [
    119,
    467,
    186,
    78
  ],
  "raw-fish": [
    588,
    464,
    142,
    80
  ],
  "dessert": [
    974,
    470,
    192,
    67
  ],
  "ice-cream": [
    80,
    873,
    277,
    80
  ],
  "stationery": [
    540,
    876,
    179,
    78
  ],
  "glasses-shop": [
    994,
    893,
    139,
    75
  ],
  "butcher": [
    114,
    29,
    241,
    98
  ],
  "fruit": [
    569,
    33,
    165,
    96
  ],
  "fish-shop": [
    993,
    27,
    165,
    97
  ],
  "bus-stop": [
    68,
    523,
    117,
    45
  ],
  "tickets": [
    535,
    562,
    168,
    77
  ],
  "transfer": [
    940,
    491,
    123,
    83
  ],
  "platform": [
    104,
    882,
    173,
    74
  ],
  "elevator": [
    565,
    883,
    224,
    68
  ],
  "stairs": [
    1038,
    891,
    88,
    62
  ],
  "escalator": [
    137,
    63,
    238,
    64
  ],
  "crosswalk": [
    680,
    197,
    135,
    45
  ],
  "airport": [
    893,
    178,
    132,
    83
  ],
  "terminal": [
    132,
    481,
    191,
    101
  ],
  "rail-station": [
    543,
    497,
    188,
    70
  ],
  "boarding": [
    953,
    464,
    146,
    68
  ],
  "alighting": [
    151,
    891,
    155,
    67
  ],
  "ticket-gate": [
    579,
    885,
    152,
    64
  ],
  "barber": [
    131,
    33,
    228,
    98
  ],
  "bank": [
    578,
    44,
    143,
    80
  ],
  "parcel": [
    990,
    37,
    163,
    96
  ],
  "repair": [
    73,
    447,
    194,
    101
  ],
  "photo-studio": [
    497,
    460,
    214,
    81
  ],
  "printing": [
    935,
    445,
    185,
    101
  ],
  "phone": [
    31,
    878,
    172,
    74
  ],
  "luggage": [
    530,
    885,
    171,
    68
  ],
  "exchange": [
    922,
    875,
    186,
    87
  ],
  "hospital": [
    173,
    88,
    130,
    74
  ],
  "dentist": [
    550,
    43,
    132,
    84
  ],
  "information": [
    1026,
    155,
    87,
    55
  ],
  "police": [
    164,
    470,
    214,
    94
  ],
  "emergency-room": [
    509,
    445,
    209,
    94
  ],
  "nursing-room": [
    1048,
    501,
    109,
    64
  ],
  "lost-property": [
    151,
    880,
    135,
    68
  ],
  "open": [
    556,
    987,
    136,
    74
  ],
  "break": [
    1019,
    942,
    136,
    61
  ],
  "rice-soup": [
    161,
    36,
    179,
    104
  ],
  "korean-food": [
    565,
    56,
    156,
    84
  ],
  "chinese-food": [
    965,
    39,
    179,
    111
  ],
  "japanese-food": [
    142,
    457,
    150,
    109
  ],
  "checkout": [
    604,
    462,
    147,
    80
  ],
  "taxi": [
    1078,
    510,
    110,
    71
  ],
  "closed": [
    137,
    1012,
    176,
    67
  ],
  "regular-closed": [
    546,
    942,
    163,
    61
  ],
  "temporary-closed": [
    1027,
    953,
    158,
    64
  ],
  "no-parking": [
    197,
    268,
    223,
    103
  ],
  "emergency-exit": [
    709,
    131,
    179,
    87
  ],
  "slippery": [
    1224,
    291,
    176,
    73
  ],
  "construction": [
    129,
    860,
    223,
    87
  ],
  "sold-out": [
    652,
    721,
    207,
    115
  ],
  "reservation": [
    1139,
    721,
    235,
    78
  ]
};
for(const [id,box] of Object.entries(reviewedBoxes))photos[id].box=box;
const esc=s=>String(s||'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
function ready(card){return !!photos[typeof card==='string'?card:card?.id]?.box;}
function targetView(p){const [x,y,w,h]=p.box,pad=Math.max(8,Math.min(w,h)*.2),left=Math.max(0,x-pad),top=Math.max(0,y-pad);return [left,top,Math.min(p.width,x+w+pad)-left,Math.min(p.height,y+h+pad)-top];}
function frame(card,{full=false,target=false,interactive=true,attrs=''}={}){
 const p=photos[card.id];if(!p)return '<span class="photo-pending">Real photo being prepared</span>';
 const [x,y,w,h]=p.box,v=target?targetView(p):full?(p.fullView||[0,0,p.width,p.height]):p.view;
 const clipId=`photo-clip-${card.id}-${v.join('-')}`;
 return `<span class="target-photo" data-photo-id="${esc(card.id)}" style="--photo-ratio:${v[2]}/${v[3]}"><img class="photo-source" src="${esc(p.image)}" alt="${esc(card.alt)}" draggable="false" ${attrs}><svg class="photo-overlay" viewBox="${v.join(' ')}" preserveAspectRatio="xMidYMid meet" role="group" aria-label="Sign photo"><defs><clipPath id="${esc(clipId)}" clipPathUnits="userSpaceOnUse"><rect x="${v[0]}" y="${v[1]}" width="${v[2]}" height="${v[3]}"/></clipPath></defs><image aria-hidden="true" href="${esc(p.image)}" width="${p.width}" height="${p.height}" clip-path="url(#${esc(clipId)})"/><rect aria-hidden="true" class="target-halo" x="${x}" y="${y}" width="${w}" height="${h}" rx="2" vector-effect="non-scaling-stroke"/><rect aria-hidden="true" class="target-outline" x="${x}" y="${y}" width="${w}" height="${h}" rx="2" vector-effect="non-scaling-stroke"/>${interactive?`<rect class="target-hit" x="${x}" y="${y}" width="${w}" height="${h}" rx="2" role="button" tabindex="0" aria-label="Enlarge outlined word" data-action="zoom-target" data-id="${esc(card.id)}"/>`:''}</svg></span>`;
}
function credit(card){const p=photos[card.id];if(!p)return '';const title=p.kind==='generated'?esc(p.title):`<a href="${esc(p.source)}" target="_blank" rel="noopener noreferrer">${esc(p.title)}</a>`;const label=p.kind==='generated'?'Generated image · Details':'Real photo · Credits';return `<details class="media-credit"><summary>${label}</summary><p>${title} — ${esc(p.author)} · ${p.licenseUrl?`<a href="${esc(p.licenseUrl)}" target="_blank" rel="noopener noreferrer">${esc(p.license)}</a>`:esc(p.license)}. ${p.kind==='generated'?esc(p.source)+' ':''}${esc(p.changes)}</p></details>`;}
const api={photos,ready,frame,credit,targetView};if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanPhotos=api;
})(typeof window!=='undefined'?window:globalThis);
