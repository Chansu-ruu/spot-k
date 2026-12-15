/* Shared, authored learning content. Photo provenance is maintained separately. */
(function(root){
 'use strict';
 const groups={
 food:[
 ['cafe','카페','Café','A place to sit down and order coffee or other drinks.','Think of a latte and a table to sit at.'],
 ['restaurant','식당','Restaurant','A business that serves meals to customers.','You go here when you want a meal prepared for you.'],
 ['snack-shop','분식','Korean snack food','Simple Korean dishes such as tteokbokki and gimbap.','Rice cakes in spicy sauce are a common choice.'],
 ['gimbap','김밥','Gimbap','Rice and fillings rolled in seaweed, usually sliced into pieces.','Look for a seaweed roll rather than a bowl.'],
 ['rice-soup','국밥','Rice soup','A filling meal of soup served with rice.','The name combines soup with rice.'],
 ['barbecue','고깃집','Meat restaurant','A restaurant specializing in meat, often grilled at the table.','You may see a grill in the middle of the table.'],
 ['bakery','빵집','Bakery','A shop that makes or sells bread.','A loaf or a fresh bun would be sold here.'],
 ['chicken','치킨','Korean fried chicken','Chicken dishes, commonly fried and served with sauces.','Crispy wings and drumsticks are typical.'],
 ['pizza','피자','Pizza','A baked dough base topped with sauce, cheese and other ingredients.','Usually round and cut into triangular slices.'],
 ['noodles','국수','Noodles','A noodle dish served in broth or mixed with sauce.','Think of long strands you eat with chopsticks.'],
 ['dumplings','만두','Dumplings','Small dough parcels containing a savory filling.','They may be steamed, boiled or pan-fried.'],
 ['pork-cutlet','돈가스','Pork cutlet','A breaded pork cutlet, usually fried and served with sauce.','Crispy breadcrumbs cover a flat piece of meat.'],
 ['cold-noodles','냉면','Cold noodles','A Korean noodle dish served cold, with chilled broth or spicy sauce.','A refreshing noodle meal on a hot day.'],
 ['raw-fish','횟집','Raw fish restaurant','A restaurant specializing in sliced raw fish.','The main dish is seafood served without cooking.'],
 ['korean-food','한식','Korean cuisine','Food prepared in Korean culinary traditions.','Rice, soup and side dishes are common parts of the meal.'],
 ['chinese-food','중식','Chinese-style cuisine','Chinese-style food, including Korean-Chinese restaurant dishes.','Jajangmyeon and jjamppong are common menu choices in Korea.'],
 ['japanese-food','일식','Japanese cuisine','Food prepared in Japanese culinary traditions.','Sushi and Japanese-style dishes may appear on the menu.'],
 ['dessert','디저트','Dessert','Sweet food usually enjoyed after a meal or with a drink.','Think cakes, pastries and other sweet treats.'],
 ['ice-cream','아이스크림','Ice cream','A frozen sweet treat often served in a cup or cone.','It melts if you leave it in the sun.'],
 ['rice-cakes','떡집','Rice cake shop','A shop selling Korean rice cakes.','Chewy rice-based sweets are the specialty.']
 ],
 shopping:[
 ['bookstore','서점','Bookstore','A shop where you can browse and buy books.','Look for shelves full of novels and textbooks.'],
 ['convenience','편의점','Convenience store','A small shop for snacks, drinks and daily essentials.','A quick stop for bottled water or instant noodles.'],
 ['mart','마트','Supermarket','A store selling groceries and household goods.','You can fill a basket with food and cleaning supplies.'],
 ['market','시장','Market','An area with stalls or shops selling a variety of goods.','Several sellers may offer produce, food and household items.'],
 ['stationery','문구점','Stationery shop','A shop for pens, notebooks and school supplies.','Go here when you need a pencil or an eraser.'],
 ['clothes','옷가게','Clothing shop','A shop selling clothes.','You might try on a shirt or a jacket here.'],
 ['shoes','신발','Shoes','Footwear for sale, such as trainers or dress shoes.','These are worn on your feet outside.'],
 ['cosmetics','화장품','Cosmetics','Beauty and skincare products.','Think of lipstick, face cream and makeup.'],
 ['flowers','꽃집','Flower shop','A shop selling flowers and bouquets.','A place to buy a bouquet for someone special.'],
 ['glasses-shop','안경','Eyeglasses','Glasses used to help you see clearly.','Frames and lenses sit on your nose.'],
 ['butcher','정육점','Butcher shop','A shop selling cuts of meat to cook at home.','Buy raw meat here rather than a cooked meal.'],
 ['fruit','과일','Fruit','Edible produce such as apples, oranges and grapes.','These grow on plants and are often eaten sweet and fresh.'],
 ['fish-shop','생선','Fish','Fish sold as food, often to cook at home.','Look for seafood with fins rather than shellfish.'],
 ['souvenir','기념품','Souvenirs','Items bought to remember a trip or a place.','A small gift to take home from your travels.'],
 ['checkout','계산대','Checkout','The counter where you pay for your purchases.','Take your shopping here before leaving.']
 ],
 'getting-around':[
 ['exit','출구','Exit','The way out of a building, passageway or station.','Follow this when you want to leave.'],
 ['entrance','입구','Entrance','The way into a building or area.','Use this when you are arriving, not leaving.'],
 ['subway','지하철','Subway','An urban rail system, often running underground.','Use a transport card and follow the line map.'],
 ['bus-stop','버스 정류장','Bus stop','A designated place where buses pick up and drop off passengers.','Wait beside the road for your route number.'],
 ['taxi','택시','Taxi','A hired car service for individual trips.','You tell the driver your destination.'],
 ['parking','주차장','Parking lot','An area where vehicles may park, subject to posted rules.','Leave your car here while you visit nearby places.'],
 ['tickets','매표소','Ticket office','A counter where you buy tickets.','Visit before boarding or entering a ticketed attraction.'],
 ['transfer','환승','Transfer','Changing from one route or vehicle to another during a trip.','You are switching lines rather than ending the journey.'],
 ['platform','승강장','Platform','The area where passengers wait to board a train or other vehicle.','Stand behind the safety line while waiting.'],
 ['elevator','승강기','Elevator','A lift that carries people between floors.','You enter a cabin and press a floor button.'],
 ['stairs','계단','Stairs','Steps connecting different levels of a building or path.','You go up or down using your feet, one step at a time.'],
 ['escalator','에스컬레이터','Escalator','A moving staircase between levels.','Hold the handrail while the steps carry you.'],
 ['crosswalk','횡단보도','Pedestrian crossing','A marked place for people to cross a road.','Check traffic and signals before crossing.'],
 ['bicycle','보관소','Storage area','A designated place to leave items. On this sign, 자전거 보관소 is a bicycle storage area.','The word before it tells you what can be kept there.'],
 ['airport','공항','Airport','A place where aircraft arrive and depart.','Check in here before a flight.'],
 ['terminal','터미널','Terminal','A transport hub where routes begin or end, often for buses.','Many departures may share this building.'],
 ['rail-station','기차역','Train station','A place where passengers board and leave trains.','Check your train number and platform here.'],
 ['boarding','타는 곳','Boarding area','The place where you get onto a vehicle.','Head here before the journey starts.'],
 ['alighting','내리는 곳','Alighting area','The place where passengers get off a vehicle.','This is for leaving the vehicle at your stop.'],
 ['ticket-gate','개찰구','Ticket gate','A gate where tickets or transport cards are checked.','Tap or scan your ticket to pass through.']
 ],
 services:[
 ['laundry','세탁소','Laundry & dry cleaning','A shop that cleans clothes for customers.','Bring your dirty shirts and collect them later.'],
 ['laundromat','빨래방','Laundromat','A place with washing machines customers can use.','You usually load the machine yourself.'],
 ['hair-salon','미용실','Hair salon','A business offering haircuts and hair styling.','Ask for a trim, a perm or a new hairstyle.'],
 ['barber','이발소','Barber shop','A shop focused on hair cutting and barbering services.','A traditional barber pole may mark this business.'],
 ['bank','은행','Bank','A financial institution offering banking services.','Visit for help with an account or a money transfer.'],
 ['post-office','우체국','Post office','A place to send letters and parcels.','Buy stamps or post a letter here.'],
 ['parcel','택배','Parcel delivery','A service that transports packages to an address.','Think of a box delivered to your door.'],
 ['repair','수선','Alterations and repairs','A service that mends or adjusts items such as clothing.','You might ask to shorten trousers or fix a seam.'],
 ['real-estate','부동산','Real estate agency','A business helping people rent, buy or sell property.','Ask here when looking for a room or an apartment.'],
 ['photo-studio','사진관','Photo studio','A business where a photographer takes portraits and other photos.','You may get an ID portrait taken here.'],
 ['printing','인쇄','Printing','A service producing printed copies of documents or designs.','Bring a file to turn it into pages on paper.'],
 ['phone','휴대폰','Mobile phones','Portable phones and related products or services.','Think of the device you carry for calls and messages.'],
 ['hotel','호텔','Hotel','A business offering overnight accommodation to guests.','You check in and receive a room key.'],
 ['luggage','짐 보관','Luggage storage','A service or area for leaving bags temporarily.','Leave a suitcase here while exploring nearby.'],
 ['exchange','환전','Currency exchange','Exchanging one currency for another.','You may exchange foreign cash for Korean won.']
 ],
 facilities:[
 ['pharmacy','약국','Pharmacy','A place to buy medicine and ask a pharmacist for help.','You might visit when you have a cold.'],
 ['hospital','병원','Hospital or clinic','A facility where medical professionals examine and treat patients.','Visit a doctor here when you need medical care.'],
 ['dentist','치과','Dental clinic','A clinic specializing in teeth and oral health.','A toothache is a reason to visit.'],
 ['restroom','화장실','Restroom','A room containing toilets and handwashing facilities.','Follow this when you need the toilet.'],
 ['information','안내소','Information desk','A place to ask for directions and visitor information.','Staff may help you find the place you need.'],
 ['police','경찰서','Police station','A station where police officers work and assist the public.','You can report a crime or ask police for help here.'],
 ['library','도서관','Library','A place to read and borrow books rather than buy them.','Bring a borrowed book back by its due date.'],
 ['park','공원','Park','An outdoor public area for walking and recreation.','You may find trees, paths and benches.'],
 ['museum','박물관','Museum','A place displaying collections about history, culture or other subjects.','Visit to see exhibits and learn about their stories.'],
 ['art-museum','미술관','Art museum','A place exhibiting works of art.','Paintings and sculptures may be on display.'],
 ['cinema','영화관','Cinema','A venue where films are shown to an audience.','Choose a screening time and take your seat.'],
 ['tourist-info','관광안내소','Tourist information center','A visitor service offering travel information about the area.','Ask about local attractions or a sightseeing map.'],
 ['emergency-room','응급실','Emergency department','A hospital department providing urgent medical assessment and treatment.','This department deals with medical emergencies.'],
 ['nursing-room','수유실','Nursing room','A room intended for feeding and caring for babies.','Parents may use this space while caring for an infant.'],
 ['lost-property','분실물','Lost property','Items that have been lost, or information about recovering them.','Look for this if you left something behind.']
 ],
 notices:[
 ['closed','영업 종료','Closed for the day','The business has finished serving customers for today.','You will need to come back another day.'],
 ['open','영업 중','Open for business','The business is currently serving customers.','You can usually enter and use its service now.'],
 ['break','준비 중','Preparing or on a break','Service is temporarily paused while the business gets ready.','Check when service will resume.'],
 ['regular-closed','정기 휴무','Regular closing day','The business closes on a recurring schedule.','Look for a weekday listed nearby.'],
 ['temporary-closed','임시 휴무','Temporarily closed','The business is closed for a temporary reason.','A separate notice may give a reopening date.'],
 ['no-entry','출입 금지','Do not enter','People are not permitted to enter the marked area.','Stay on this side of the boundary.'],
 ['no-parking','주차 금지','No parking','Parking vehicles is not permitted here.','Find another place to leave your car.'],
 ['no-smoking','금연','No smoking','Smoking is not permitted in this area.','Put away cigarettes and follow the posted rules.'],
 ['emergency-exit','비상구','Emergency exit','An exit intended for use during an emergency.','Know this route before an evacuation is needed.'],
 ['slippery','미끄럼 주의','Caution: slippery','The surface may be slippery.','Take care with your footing, especially when wet.'],
 ['construction','공사 중','Construction in progress','Building or repair work is taking place.','Follow barriers and any alternative route provided.'],
 ['sold-out','매진','Sold out','All tickets or available units of the advertised offering have been sold.','There may be no seats left for this performance.'],
 ['out-of-stock','품절','Out of stock','The advertised product is currently unavailable in stock.','You may need to wait for the shop to restock.'],
 ['takeaway','포장','Takeaway','Food can be packed for you to take away.','You do not have to eat your order at a table here.'],
 ['reservation','예약 전용','Reservation only','The service or space is available only with a booking.','Arrange your visit ahead of time.']
 ]};
 const legacy=['pharmacy','cafe','laundry','bookstore','exit','closed'];
 const cards=Object.entries(groups).flatMap(([category,rows])=>rows.map(([id,ko,meaning,context,hint])=>({id,ko,meaning,context,hint,category,alt:`Korean sign; outlined target: ${ko}`,image:null,mediaKind:'pending'})));
 cards.sort((a,b)=>(legacy.includes(a.id)?legacy.indexOf(a.id):100)-(legacy.includes(b.id)?legacy.indexOf(b.id):100));
 const photos=(typeof module!=='undefined'&&module.exports?require('./photo-sources.js'):root.GanpanPhotos).photos;
 for(const card of cards)if(photos[card.id]){card.image=photos[card.id].image;card.mediaKind='photo';}
 const api={cards};if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanCatalog=api;
})(typeof window!=='undefined'?window:globalThis);
