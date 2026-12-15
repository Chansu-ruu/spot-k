package com.spotk.platform

import com.barabara.core.application.Clock
import com.barabara.core.application.IdentifierGenerator
import com.barabara.core.application.LearningRepository
import com.barabara.core.application.LearningTransaction
import com.barabara.core.application.RandomSource
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.model.CardProgress
import com.barabara.core.model.Difficulty
import com.barabara.core.model.EventId
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewEvent
import com.barabara.core.model.SessionId
import com.barabara.core.model.Sign
import com.barabara.core.model.SignCardContent
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SignId
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class AndroidClock : Clock {
    override fun now(): Instant = Instant.now()
    override fun localDate(): LocalDate = LocalDate.now()
}

class KotlinRandomSource : RandomSource {
    override fun <T> shuffle(values: List<T>): List<T> = values.shuffled()
}

class UuidIdentifierGenerator : IdentifierGenerator {
    override fun newSessionId(): SessionId = SessionId(UUID.randomUUID().toString())
    override fun newExposureId(prefix: String): ExposureId = ExposureId("$prefix-${UUID.randomUUID()}")
    override fun newEventId(): EventId = EventId("event-${UUID.randomUUID()}")
}

/** The first-release authored 100-card bundle. */
class BundledSignContentAdapter : SignCatalogPort {
    private val cardContents = listOf(
        SignCardContent(Sign(SignId("pharmacy"), 2, SignCategory.FACILITIES, Difficulty.EASY, "약국", null), null, "yak-guk", "Pharmacy", "薬局", "A place to buy medicine and ask a pharmacist for help.", "薬を買ったり、薬剤師に相談したりできるお店。", "You might visit when you have a cold.", "風邪をひいたときに立ち寄る場所です。"),
        SignCardContent(Sign(SignId("cafe"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "카페", null), null, "ka-pe", "Café", "カフェ", "A place to sit down and order coffee or other drinks.", "コーヒーなどの飲み物を注文して、ひと休みできるお店。", "Think of a latte and a table to sit at.", "ラテを飲みながら座って休めます。"),
        SignCardContent(Sign(SignId("laundry"), 2, SignCategory.SERVICES, Difficulty.EASY, "세탁소", null), null, "se-tak-so", "Laundry & dry cleaning", "クリーニング店", "A shop that cleans clothes for customers.", "服を預けて洗濯やドライクリーニングを頼むお店。", "Bring your dirty shirts and collect them later.", "服を預けて、仕上がったら受け取ります。"),
        SignCardContent(Sign(SignId("bookstore"), 2, SignCategory.SHOPPING, Difficulty.EASY, "서점", null), null, "seo-jeom", "Bookstore", "書店", "A shop where you can browse and buy books.", "本を選んで買えるお店。", "Look for shelves full of novels and textbooks.", "小説や参考書が並ぶ棚を探してみましょう。"),
        SignCardContent(Sign(SignId("exit"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "출구", null), null, "chul-gu", "Exit", "出口", "The way out of a building, passageway or station.", "建物や駅の外へ出るための通路。", "Follow this when you want to leave.", "外に出たいときは、この表示をたどります。"),
        SignCardContent(Sign(SignId("closed"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "영업 종료", null), null, "yeong-eop jong-ryo", "Closed for the day", "本日の営業終了", "The business has finished serving customers for today.", "今日はもう営業していないというお知らせ。", "You will need to come back another day.", "また別の日に来てください、という意味です。"),
        SignCardContent(Sign(SignId("restaurant"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "식당", null), null, "sik-dang", "Restaurant", "飲食店", "A business that serves meals to customers.", "料理を注文して食べられるお店。", "You go here when you want a meal prepared for you.", "食事をしたいときに入るお店です。"),
        SignCardContent(Sign(SignId("snack-shop"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "분식", null), null, "bun-sik", "Korean snack food", "韓国の軽食", "Simple Korean dishes such as tteokbokki and gimbap.", "トッポッキやキンパなど、気軽に食べられる韓国料理。", "Rice cakes in spicy sauce are a common choice.", "甘辛いトッポッキが定番です。"),
        SignCardContent(Sign(SignId("gimbap"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "김밥", null), null, "gim-bap", "Gimbap", "キンパ（韓国の海苔巻き）", "Rice and fillings rolled in seaweed, usually sliced into pieces.", "ご飯と具を海苔で巻き、食べやすく切った料理。", "Look for a seaweed roll rather than a bowl.", "どんぶりではなく、海苔で巻いたご飯です。"),
        SignCardContent(Sign(SignId("rice-soup"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "국밥", null), null, "guk-bap", "Rice soup", "クッパ（ご飯入りスープ）", "A filling meal of soup served with rice.", "温かいスープとご飯を一緒に食べる韓国料理。", "The name combines soup with rice.", "「クッ」はスープ、「パプ」はご飯です。"),
        SignCardContent(Sign(SignId("barbecue"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "고깃집", null), null, "go-git-jip", "Meat restaurant", "焼肉店", "A restaurant specializing in meat, often grilled at the table.", "肉料理が中心のお店。テーブルで肉を焼くこともあります。", "You may see a grill in the middle of the table.", "テーブルに焼き網があれば、このお店かもしれません。"),
        SignCardContent(Sign(SignId("bakery"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "빵집", null), null, "ppang-jip", "Bakery", "パン屋", "A shop that makes or sells bread.", "パンを焼いて売っているお店。", "A loaf or a fresh bun would be sold here.", "焼きたてのパンや菓子パンが並びます。"),
        SignCardContent(Sign(SignId("chicken"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "치킨", null), null, "chi-kin", "Korean fried chicken", "韓国式フライドチキン", "Chicken dishes, commonly fried and served with sauces.", "韓国で「チキン」といえば、揚げた鶏肉を指すことが多いです。", "Crispy wings and drumsticks are typical.", "サクサクの手羽先や甘辛い味付けが定番です。"),
        SignCardContent(Sign(SignId("pizza"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "피자", null), null, "pi-ja", "Pizza", "ピザ", "A baked dough base topped with sauce, cheese and other ingredients.", "生地にソースやチーズなどをのせて焼いた料理。", "Usually round and cut into triangular slices.", "丸く焼いて、三角形に切り分けることが多いです。"),
        SignCardContent(Sign(SignId("noodles"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "국수", null), null, "guk-su", "Noodles", "麺料理", "A noodle dish served in broth or mixed with sauce.", "スープに入れたり、たれで和えたりして食べる麺。", "Think of long strands you eat with chopsticks.", "箸ですくう細長い麺を思い浮かべてください。"),
        SignCardContent(Sign(SignId("dumplings"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "만두", null), null, "man-du", "Dumplings", "マンドゥ（韓国の餃子）", "Small dough parcels containing a savory filling.", "小麦粉の皮で具を包んだ料理。", "They may be steamed, boiled or pan-fried.", "蒸したり、ゆでたり、焼いたりします。"),
        SignCardContent(Sign(SignId("pork-cutlet"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "돈가스", null), null, "don-ga-seu", "Pork cutlet", "韓国式とんかつ", "A breaded pork cutlet, usually fried and served with sauce.", "豚肉に衣をつけて揚げ、ソースをかけて食べる料理。", "Crispy breadcrumbs cover a flat piece of meat.", "平たい肉をサクサクの衣で包みます。"),
        SignCardContent(Sign(SignId("cold-noodles"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "냉면", null), null, "naeng-myeon", "Cold noodles", "冷麺", "A Korean noodle dish served cold, with chilled broth or spicy sauce.", "冷たいスープや辛いたれで食べる韓国の麺料理。", "A refreshing noodle meal on a hot day.", "暑い日に食べたくなる、ひんやりした麺です。"),
        SignCardContent(Sign(SignId("raw-fish"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "횟집", null), null, "hoe-jip", "Raw fish restaurant", "刺身料理店", "A restaurant specializing in sliced raw fish.", "魚の刺身を中心に出すお店。", "The main dish is seafood served without cooking.", "加熱していない魚介が主役です。"),
        SignCardContent(Sign(SignId("korean-food"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "한식", null), null, "han-sik", "Korean cuisine", "韓国料理", "Food prepared in Korean culinary traditions.", "韓国の家庭料理や伝統料理を出すお店。", "Rice, soup and side dishes are common parts of the meal.", "ご飯、スープ、おかずが一緒に出ることもあります。"),
        SignCardContent(Sign(SignId("chinese-food"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "중식", null), null, "jung-sik", "Chinese-style cuisine", "韓国式中華料理", "Chinese-style food, including Korean-Chinese restaurant dishes.", "韓国で親しまれている中華系の料理。", "Jajangmyeon and jjamppong are common menu choices in Korea.", "ジャージャー麺やチャンポンが定番です。"),
        SignCardContent(Sign(SignId("japanese-food"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "일식", null), null, "il-sik", "Japanese cuisine", "和食・日本料理", "Food prepared in Japanese culinary traditions.", "日本料理を出すお店。", "Sushi and Japanese-style dishes may appear on the menu.", "寿司などのメニューが見つかるかもしれません。"),
        SignCardContent(Sign(SignId("dessert"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "디저트", null), null, "di-jeo-teu", "Dessert", "デザート", "Sweet food usually enjoyed after a meal or with a drink.", "食後やお茶の時間に楽しむ甘いもの。", "Think cakes, pastries and other sweet treats.", "ケーキや焼き菓子を思い浮かべてください。"),
        SignCardContent(Sign(SignId("ice-cream"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "아이스크림", null), null, "a-i-seu-keu-rim", "Ice cream", "アイスクリーム", "A frozen sweet treat often served in a cup or cone.", "カップやコーンで食べる冷たいお菓子。", "It melts if you leave it in the sun.", "日なたに置くと溶けてしまいます。"),
        SignCardContent(Sign(SignId("rice-cakes"), 2, SignCategory.FOOD_AND_CAFES, Difficulty.EASY, "떡집", null), null, "tteok-jip", "Rice cake shop", "韓国餅のお店", "A shop selling Korean rice cakes.", "もち米などで作る韓国のお餅を売るお店。", "Chewy rice-based sweets are the specialty.", "もちもちした韓国のお菓子が並びます。"),
        SignCardContent(Sign(SignId("convenience"), 2, SignCategory.SHOPPING, Difficulty.EASY, "편의점", null), null, "pyeon-ui-jeom", "Convenience store", "コンビニ", "A small shop for snacks, drinks and daily essentials.", "飲み物や軽食、日用品を手軽に買えるお店。", "A quick stop for bottled water or instant noodles.", "水やカップ麺をさっと買いたいときに便利です。"),
        SignCardContent(Sign(SignId("mart"), 2, SignCategory.SHOPPING, Difficulty.EASY, "마트", null), null, "ma-teu", "Supermarket", "スーパー", "A store selling groceries and household goods.", "食品や日用品をまとめて買えるお店。", "You can fill a basket with food and cleaning supplies.", "食材や洗剤を買うならここです。"),
        SignCardContent(Sign(SignId("market"), 2, SignCategory.SHOPPING, Difficulty.EASY, "시장", null), null, "si-jang", "Market", "市場", "An area with stalls or shops selling a variety of goods.", "いろいろな店や屋台が集まる買い物スポット。", "Several sellers may offer produce, food and household items.", "野菜、食べ物、日用品などが並びます。"),
        SignCardContent(Sign(SignId("stationery"), 2, SignCategory.SHOPPING, Difficulty.EASY, "문구점", null), null, "mun-gu-jeom", "Stationery shop", "文房具店", "A shop for pens, notebooks and school supplies.", "ペンやノートなどを売るお店。", "Go here when you need a pencil or an eraser.", "鉛筆や消しゴムが必要なときに寄ります。"),
        SignCardContent(Sign(SignId("clothes"), 2, SignCategory.SHOPPING, Difficulty.EASY, "옷가게", null), null, "ot-ga-ge", "Clothing shop", "洋服店", "A shop selling clothes.", "服を売っているお店。", "You might try on a shirt or a jacket here.", "シャツや上着を試着できます。"),
        SignCardContent(Sign(SignId("shoes"), 2, SignCategory.SHOPPING, Difficulty.EASY, "신발", null), null, "sin-bal", "Shoes", "靴", "Footwear for sale, such as trainers or dress shoes.", "スニーカーや革靴など、足に履くもの。", "These are worn on your feet outside.", "足に履いて外を歩くものです。"),
        SignCardContent(Sign(SignId("cosmetics"), 2, SignCategory.SHOPPING, Difficulty.EASY, "화장품", null), null, "hwa-jang-pum", "Cosmetics", "化粧品", "Beauty and skincare products.", "メイク用品やスキンケア用品。", "Think of lipstick, face cream and makeup.", "口紅やフェイスクリームなどです。"),
        SignCardContent(Sign(SignId("flowers"), 2, SignCategory.SHOPPING, Difficulty.EASY, "꽃집", null), null, "kkot-jip", "Flower shop", "花屋", "A shop selling flowers and bouquets.", "花や花束を買えるお店。", "A place to buy a bouquet for someone special.", "誰かに贈る花束を探せます。"),
        SignCardContent(Sign(SignId("glasses-shop"), 2, SignCategory.SHOPPING, Difficulty.EASY, "안경", null), null, "an-gyeong", "Eyeglasses", "眼鏡", "Glasses used to help you see clearly.", "視力を補うためにかけるもの。", "Frames and lenses sit on your nose.", "鼻にかけるフレームとレンズが目印です。"),
        SignCardContent(Sign(SignId("butcher"), 2, SignCategory.SHOPPING, Difficulty.EASY, "정육점", null), null, "jeong-yuk-jeom", "Butcher shop", "精肉店", "A shop selling cuts of meat to cook at home.", "調理用の生肉を売るお店。", "Buy raw meat here rather than a cooked meal.", "食事をする店ではなく、肉を買う店です。"),
        SignCardContent(Sign(SignId("fruit"), 2, SignCategory.SHOPPING, Difficulty.EASY, "과일", null), null, "gwa-il", "Fruit", "果物", "Edible produce such as apples, oranges and grapes.", "りんごやみかん、ぶどうなどの食べ物。", "These grow on plants and are often eaten sweet and fresh.", "木などに実り、甘くて生で食べることが多いです。"),
        SignCardContent(Sign(SignId("fish-shop"), 2, SignCategory.SHOPPING, Difficulty.EASY, "생선", null), null, "saeng-seon", "Fish", "魚", "Fish sold as food, often to cook at home.", "食材として売られている魚。", "Look for seafood with fins rather than shellfish.", "貝ではなく、ひれのある魚を探しましょう。"),
        SignCardContent(Sign(SignId("souvenir"), 2, SignCategory.SHOPPING, Difficulty.EASY, "기념품", null), null, "gi-nyeom-pum", "Souvenirs", "お土産", "Items bought to remember a trip or a place.", "旅行の思い出に買う品物。", "A small gift to take home from your travels.", "旅の記念に持ち帰る小さなプレゼントです。"),
        SignCardContent(Sign(SignId("checkout"), 2, SignCategory.SHOPPING, Difficulty.EASY, "계산대", null), null, "gye-san-dae", "Checkout", "レジ", "The counter where you pay for your purchases.", "買った商品のお金を払う場所。", "Take your shopping here before leaving.", "店を出る前にここで会計します。"),
        SignCardContent(Sign(SignId("entrance"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "입구", null), null, "ip-gu", "Entrance", "入口", "The way into a building or area.", "建物やエリアの中へ入る場所。", "Use this when you are arriving, not leaving.", "これから入るときに使います。"),
        SignCardContent(Sign(SignId("subway"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "지하철", null), null, "ji-ha-cheol", "Subway", "地下鉄", "An urban rail system, often running underground.", "都市部を走る鉄道。地下を通る路線もあります。", "Use a transport card and follow the line map.", "交通カードを使い、路線図を確認しましょう。"),
        SignCardContent(Sign(SignId("bus-stop"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "버스 정류장", null), null, "beo-seu jeong-ryu-jang", "Bus stop", "バス停", "A designated place where buses pick up and drop off passengers.", "バスが停まって乗り降りする場所。", "Wait beside the road for your route number.", "路線番号を確認して、ここで待ちます。"),
        SignCardContent(Sign(SignId("taxi"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "택시", null), null, "taek-si", "Taxi", "タクシー", "A hired car service for individual trips.", "行き先を伝えて乗る車。", "You tell the driver your destination.", "運転手に目的地を伝えます。"),
        SignCardContent(Sign(SignId("parking"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "주차장", null), null, "ju-cha-jang", "Parking lot", "駐車場", "An area where vehicles may park, subject to posted rules.", "車を停められる場所。", "Leave your car here while you visit nearby places.", "近くを訪れる間、車を置く場所です。"),
        SignCardContent(Sign(SignId("tickets"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "매표소", null), null, "mae-pyo-so", "Ticket office", "チケット売り場", "A counter where you buy tickets.", "乗車券や入場券を買う窓口。", "Visit before boarding or entering a ticketed attraction.", "乗る前や入場する前に立ち寄ります。"),
        SignCardContent(Sign(SignId("transfer"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "환승", null), null, "hwan-seung", "Transfer", "乗り換え", "Changing from one route or vehicle to another during a trip.", "移動中に別の路線や車両へ移ること。", "You are switching lines rather than ending the journey.", "旅を終えるのではなく、別の路線に移ります。"),
        SignCardContent(Sign(SignId("platform"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "승강장", null), null, "seung-gang-jang", "Platform", "乗り場・ホーム", "The area where passengers wait to board a train or other vehicle.", "電車などに乗るために待つ場所。", "Stand behind the safety line while waiting.", "安全ラインの内側で待ちましょう。"),
        SignCardContent(Sign(SignId("elevator"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "엘리베이터", null), null, "el-li-be-i-teo", "Elevator", "エレベーター", "A lift that carries people between floors.", "階を移動するための箱型の設備。", "You enter a cabin and press a floor button.", "中に入って行きたい階のボタンを押します。"),
        SignCardContent(Sign(SignId("stairs"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "계단", null), null, "gye-dan", "Stairs", "階段", "Steps connecting different levels of a building or path.", "上の階と下の階をつなぐ段差。", "You go up or down using your feet, one step at a time.", "一段ずつ歩いて上り下りします。"),
        SignCardContent(Sign(SignId("escalator"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "에스컬레이터", null), null, "e-seu-keol-le-i-teo", "Escalator", "エスカレーター", "A moving staircase between levels.", "動く階段。", "Hold the handrail while the steps carry you.", "手すりにつかまって利用します。"),
        SignCardContent(Sign(SignId("crosswalk"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "횡단보도", null), null, "hoeng-dan-bo-do", "Pedestrian crossing", "横断歩道", "A marked place for people to cross a road.", "歩行者が道路を渡るための場所。", "Check traffic and signals before crossing.", "信号と車の動きを確認して渡りましょう。"),
        SignCardContent(Sign(SignId("bicycle"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "보관소", null), null, "bo-gwan-so", "Storage area", "置き場", "A designated place to leave items. On this sign, 자전거 보관소 is a bicycle storage area.", "物を一時的に置いておく場所。「自転車置き場」のように前の語で用途が決まります。", "The word before it tells you what can be kept there.", "前に付く言葉を見ると、何を置く場所かわかります。"),
        SignCardContent(Sign(SignId("airport"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "공항", null), null, "gong-hang", "Airport", "空港", "A place where aircraft arrive and depart.", "飛行機が発着する場所。", "Check in here before a flight.", "飛行機に乗る前にチェックインします。"),
        SignCardContent(Sign(SignId("terminal"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "터미널", null), null, "teo-mi-neol", "Terminal", "ターミナル", "A transport hub where routes begin or end, often for buses.", "バスなどの路線が発着する大きな施設。", "Many departures may share this building.", "いろいろな行き先の便が集まります。"),
        SignCardContent(Sign(SignId("rail-station"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "기차역", null), null, "gi-cha-yeok", "Train station", "鉄道駅", "A place where passengers board and leave trains.", "電車や列車に乗り降りする場所。", "Check your train number and platform here.", "列車番号と乗り場を確認しましょう。"),
        SignCardContent(Sign(SignId("boarding"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "타는 곳", null), null, "ta-neun got", "Boarding area", "乗り場", "The place where you get onto a vehicle.", "乗り物に乗る場所。", "Head here before the journey starts.", "出発前にここへ向かいます。"),
        SignCardContent(Sign(SignId("alighting"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "내리는 곳", null), null, "nae-ri-neun got", "Alighting area", "降り場", "The place where passengers get off a vehicle.", "乗り物から降りる場所。", "This is for leaving the vehicle at your stop.", "目的地で降りる人はこちらです。"),
        SignCardContent(Sign(SignId("ticket-gate"), 2, SignCategory.GETTING_AROUND, Difficulty.EASY, "개찰구", null), null, "gae-chal-gu", "Ticket gate", "改札口", "A gate where tickets or transport cards are checked.", "切符や交通カードを確認するゲート。", "Tap or scan your ticket to pass through.", "カードをタッチするか、切符を通します。"),
        SignCardContent(Sign(SignId("laundromat"), 2, SignCategory.SERVICES, Difficulty.EASY, "빨래방", null), null, "ppal-lae-bang", "Laundromat", "コインランドリー", "A place with washing machines customers can use.", "自分で洗濯機を使って服を洗う場所。", "You usually load the machine yourself.", "洗濯物を自分で機械に入れます。"),
        SignCardContent(Sign(SignId("hair-salon"), 2, SignCategory.SERVICES, Difficulty.EASY, "미용실", null), null, "mi-yong-sil", "Hair salon", "美容室", "A business offering haircuts and hair styling.", "髪を切ったりセットしたりするお店。", "Ask for a trim, a perm or a new hairstyle.", "カットやパーマをお願いできます。"),
        SignCardContent(Sign(SignId("barber"), 2, SignCategory.SERVICES, Difficulty.EASY, "이발소", null), null, "i-bal-so", "Barber shop", "理容室", "A shop focused on hair cutting and barbering services.", "髪を切ることを中心にしたお店。", "A traditional barber pole may mark this business.", "昔ながらの赤・青・白のサインポールが目印です。"),
        SignCardContent(Sign(SignId("bank"), 2, SignCategory.SERVICES, Difficulty.EASY, "은행", null), null, "eun-haeng", "Bank", "銀行", "A financial institution offering banking services.", "口座や送金などの手続きをする場所。", "Visit for help with an account or a money transfer.", "口座や振り込みの相談ができます。"),
        SignCardContent(Sign(SignId("post-office"), 2, SignCategory.SERVICES, Difficulty.EASY, "우체국", null), null, "u-che-guk", "Post office", "郵便局", "A place to send letters and parcels.", "手紙や荷物を送る場所。", "Buy stamps or post a letter here.", "切手を買ったり、手紙を出したりできます。"),
        SignCardContent(Sign(SignId("parcel"), 2, SignCategory.SERVICES, Difficulty.EASY, "택배", null), null, "taek-bae", "Parcel delivery", "宅配便", "A service that transports packages to an address.", "荷物を届け先まで運ぶサービス。", "Think of a box delivered to your door.", "家に届く段ボール箱を思い浮かべてください。"),
        SignCardContent(Sign(SignId("repair"), 2, SignCategory.SERVICES, Difficulty.EASY, "수선", null), null, "su-seon", "Alterations and repairs", "お直し・修理", "A service that mends or adjusts items such as clothing.", "服などを直したり、サイズを調整したりするサービス。", "You might ask to shorten trousers or fix a seam.", "ズボンの裾上げやほつれ直しを頼めます。"),
        SignCardContent(Sign(SignId("real-estate"), 2, SignCategory.SERVICES, Difficulty.EASY, "부동산", null), null, "bu-dong-san", "Real estate agency", "不動産店", "A business helping people rent, buy or sell property.", "部屋や家の賃貸・売買を相談できるお店。", "Ask here when looking for a room or an apartment.", "部屋を探すときに訪ねます。"),
        SignCardContent(Sign(SignId("photo-studio"), 2, SignCategory.SERVICES, Difficulty.EASY, "사진관", null), null, "sa-jin-gwan", "Photo studio", "写真館", "A business where a photographer takes portraits and other photos.", "人物写真などを撮ってもらうお店。", "You may get an ID portrait taken here.", "証明写真を撮るときにも使います。"),
        SignCardContent(Sign(SignId("printing"), 2, SignCategory.SERVICES, Difficulty.EASY, "인쇄", null), null, "in-swae", "Printing", "印刷", "A service producing printed copies of documents or designs.", "書類やデザインを紙に刷るサービス。", "Bring a file to turn it into pages on paper.", "データを持ち込んで紙に出力します。"),
        SignCardContent(Sign(SignId("phone"), 2, SignCategory.SERVICES, Difficulty.EASY, "휴대폰", null), null, "hyu-dae-pon", "Mobile phones", "携帯電話", "Portable phones and related products or services.", "持ち歩いて通話やメッセージに使う機器。", "Think of the device you carry for calls and messages.", "いつも持ち歩くスマホのことです。"),
        SignCardContent(Sign(SignId("hotel"), 2, SignCategory.SERVICES, Difficulty.EASY, "호텔", null), null, "ho-tel", "Hotel", "ホテル", "A business offering overnight accommodation to guests.", "旅行者が泊まる宿泊施設。", "You check in and receive a room key.", "チェックインすると部屋の鍵を受け取ります。"),
        SignCardContent(Sign(SignId("luggage"), 2, SignCategory.SERVICES, Difficulty.EASY, "짐 보관", null), null, "jim bo-gwan", "Luggage storage", "荷物預かり", "A service or area for leaving bags temporarily.", "かばんやスーツケースを一時的に預けるサービス。", "Leave a suitcase here while exploring nearby.", "観光中に大きな荷物を預けられます。"),
        SignCardContent(Sign(SignId("exchange"), 2, SignCategory.SERVICES, Difficulty.EASY, "환전", null), null, "hwan-jeon", "Currency exchange", "両替", "Exchanging one currency for another.", "外国のお金を韓国ウォンなどに替えること。", "You may exchange foreign cash for Korean won.", "手持ちの現金を別の通貨に替えます。"),
        SignCardContent(Sign(SignId("hospital"), 2, SignCategory.FACILITIES, Difficulty.EASY, "병원", null), null, "byeong-won", "Hospital or clinic", "病院・医院", "A facility where medical professionals examine and treat patients.", "医師に診察や治療をしてもらう場所。", "Visit a doctor here when you need medical care.", "体調が悪いときに受診します。"),
        SignCardContent(Sign(SignId("dentist"), 2, SignCategory.FACILITIES, Difficulty.EASY, "치과", null), null, "chi-gwa", "Dental clinic", "歯科医院", "A clinic specializing in teeth and oral health.", "歯や口の中を診てもらう場所。", "A toothache is a reason to visit.", "歯が痛いときに行きます。"),
        SignCardContent(Sign(SignId("restroom"), 2, SignCategory.FACILITIES, Difficulty.EASY, "화장실", null), null, "hwa-jang-sil", "Restroom", "トイレ", "A room containing toilets and handwashing facilities.", "用を足したり手を洗ったりする場所。", "Follow this when you need the toilet.", "トイレを探すときはこの表示です。"),
        SignCardContent(Sign(SignId("information"), 2, SignCategory.FACILITIES, Difficulty.EASY, "안내소", null), null, "an-nae-so", "Information desk", "案内所", "A place to ask for directions and visitor information.", "道や施設について聞ける場所。", "Staff may help you find the place you need.", "係の人に目的地を尋ねられます。"),
        SignCardContent(Sign(SignId("police"), 2, SignCategory.FACILITIES, Difficulty.EASY, "경찰서", null), null, "gyeong-chal-seo", "Police station", "警察署", "A station where police officers work and assist the public.", "警察官がいて、相談や届け出ができる場所。", "You can report a crime or ask police for help here.", "困ったときの相談や被害の届け出に使えます。"),
        SignCardContent(Sign(SignId("library"), 2, SignCategory.FACILITIES, Difficulty.EASY, "도서관", null), null, "do-seo-gwan", "Library", "図書館", "A place to read and borrow books rather than buy them.", "本を読んだり借りたりできる場所。", "Bring a borrowed book back by its due date.", "借りた本は返却日までに返します。"),
        SignCardContent(Sign(SignId("park"), 2, SignCategory.FACILITIES, Difficulty.EASY, "공원", null), null, "gong-won", "Park", "公園", "An outdoor public area for walking and recreation.", "散歩や休憩ができる屋外の公共スペース。", "You may find trees, paths and benches.", "木やベンチ、遊歩道がある場所です。"),
        SignCardContent(Sign(SignId("museum"), 2, SignCategory.FACILITIES, Difficulty.EASY, "박물관", null), null, "bak-mul-gwan", "Museum", "博物館", "A place displaying collections about history, culture or other subjects.", "歴史や文化などの資料を展示する場所。", "Visit to see exhibits and learn about their stories.", "展示品を見ながら、その背景を学べます。"),
        SignCardContent(Sign(SignId("art-museum"), 2, SignCategory.FACILITIES, Difficulty.EASY, "미술관", null), null, "mi-sul-gwan", "Art museum", "美術館", "A place exhibiting works of art.", "絵や彫刻などの作品を展示する場所。", "Paintings and sculptures may be on display.", "絵画や彫刻を鑑賞できます。"),
        SignCardContent(Sign(SignId("cinema"), 2, SignCategory.FACILITIES, Difficulty.EASY, "영화관", null), null, "yeong-hwa-gwan", "Cinema", "映画館", "A venue where films are shown to an audience.", "大きなスクリーンで映画を見る場所。", "Choose a screening time and take your seat.", "上映時間を選んで席に座ります。"),
        SignCardContent(Sign(SignId("tourist-info"), 2, SignCategory.FACILITIES, Difficulty.EASY, "관광안내소", null), null, "gwan-gwang an-nae-so", "Tourist information center", "観光案内所", "A visitor service offering travel information about the area.", "観光情報を教えてくれる場所。", "Ask about local attractions or a sightseeing map.", "近くの見どころや地図を聞けます。"),
        SignCardContent(Sign(SignId("emergency-room"), 2, SignCategory.FACILITIES, Difficulty.EASY, "응급실", null), null, "eung-geup-sil", "Emergency department", "救急外来", "A hospital department providing urgent medical assessment and treatment.", "急なけがや病気の診察を受ける病院の窓口。", "This department deals with medical emergencies.", "緊急の医療対応が必要なときの場所です。"),
        SignCardContent(Sign(SignId("nursing-room"), 2, SignCategory.FACILITIES, Difficulty.EASY, "수유실", null), null, "su-yu-sil", "Nursing room", "授乳室", "A room intended for feeding and caring for babies.", "赤ちゃんの授乳やお世話ができる部屋。", "Parents may use this space while caring for an infant.", "赤ちゃん連れの人が利用できます。"),
        SignCardContent(Sign(SignId("lost-property"), 2, SignCategory.FACILITIES, Difficulty.EASY, "분실물", null), null, "bun-sil-mul", "Lost property", "落とし物", "Items that have been lost, or information about recovering them.", "なくした物や、その問い合わせに関する案内。", "Look for this if you left something behind.", "忘れ物をしたときに探す表示です。"),
        SignCardContent(Sign(SignId("open"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "영업 중", null), null, "yeong-eop jung", "Open for business", "営業中", "The business is currently serving customers.", "お店が今、営業しているという表示。", "You can usually enter and use its service now.", "通常は店に入って利用できます。"),
        SignCardContent(Sign(SignId("break"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "준비 중", null), null, "jun-bi jung", "Preparing or on a break", "準備中・休憩中", "Service is temporarily paused while the business gets ready.", "開店準備や休憩のため、一時的に接客していない状態。", "Check when service will resume.", "再開する時間を確認しましょう。"),
        SignCardContent(Sign(SignId("regular-closed"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "정기 휴무", null), null, "jeong-gi hyu-mu", "Regular closing day", "定休日", "The business closes on a recurring schedule.", "毎週など、決まった日に休むこと。", "Look for a weekday listed nearby.", "近くに休みの曜日が書かれていることもあります。"),
        SignCardContent(Sign(SignId("temporary-closed"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "임시 휴무", null), null, "im-si hyu-mu", "Temporarily closed", "臨時休業", "The business is closed for a temporary reason.", "一時的な理由でお店が休んでいること。", "A separate notice may give a reopening date.", "再開予定が別のお知らせに書かれているかもしれません。"),
        SignCardContent(Sign(SignId("no-entry"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "출입 금지", null), null, "chul-ip geum-ji", "Do not enter", "立入禁止", "People are not permitted to enter the marked area.", "指定された場所に入ってはいけないという表示。", "Stay on this side of the boundary.", "この先へは進まないでください。"),
        SignCardContent(Sign(SignId("no-parking"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "주차 금지", null), null, "ju-cha geum-ji", "No parking", "駐車禁止", "Parking vehicles is not permitted here.", "ここに車を停めてはいけないという表示。", "Find another place to leave your car.", "別の駐車場所を探しましょう。"),
        SignCardContent(Sign(SignId("no-smoking"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "금연", null), null, "geum-yeon", "No smoking", "禁煙", "Smoking is not permitted in this area.", "ここでたばこを吸ってはいけないという表示。", "Put away cigarettes and follow the posted rules.", "たばこをしまい、掲示されたルールに従いましょう。"),
        SignCardContent(Sign(SignId("emergency-exit"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "비상구", null), null, "bi-sang-gu", "Emergency exit", "非常口", "An exit intended for use during an emergency.", "緊急時に避難するための出口。", "Know this route before an evacuation is needed.", "もしものときに備えて場所を確認しておきましょう。"),
        SignCardContent(Sign(SignId("slippery"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "미끄럼 주의", null), null, "mi-kkeu-reom ju-ui", "Caution: slippery", "足元注意（滑りやすい）", "The surface may be slippery.", "床や地面が滑りやすいという注意。", "Take care with your footing, especially when wet.", "雨の日は特に足元に気をつけてください。"),
        SignCardContent(Sign(SignId("construction"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "공사 중", null), null, "gong-sa jung", "Construction in progress", "工事中", "Building or repair work is taking place.", "建設や修理の作業をしているという表示。", "Follow barriers and any alternative route provided.", "立入禁止の表示や迂回路に従いましょう。"),
        SignCardContent(Sign(SignId("sold-out"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "매진", null), null, "mae-jin", "Sold out", "完売・満席", "All tickets or available units of the advertised offering have been sold.", "チケットや用意した分がすべて売れた状態。", "There may be no seats left for this performance.", "この回の席はもうないかもしれません。"),
        SignCardContent(Sign(SignId("out-of-stock"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "품절", null), null, "pum-jeol", "Out of stock", "品切れ", "The advertised product is currently unavailable in stock.", "商品が一時的に店にない状態。", "You may need to wait for the shop to restock.", "入荷を待つ必要があるかもしれません。"),
        SignCardContent(Sign(SignId("takeaway"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "포장", null), null, "po-jang", "Takeaway", "持ち帰り", "Food can be packed for you to take away.", "料理を包んでもらって店の外で食べること。", "You do not have to eat your order at a table here.", "店内で食べずに持って帰れます。"),
        SignCardContent(Sign(SignId("reservation"), 2, SignCategory.OPENING_AND_NOTICES, Difficulty.EASY, "예약 전용", null), null, "ye-yak jeon-yong", "Reservation only", "予約制", "The service or space is available only with a booking.", "事前に予約した人だけが利用できるという表示。", "Arrange your visit ahead of time.", "行く前に予約しておきましょう。")
    )
    private val byId = cardContents.associateBy { it.sign.id }
    override fun cards() = cardContents
    override fun cardFor(signId: SignId) = byId[signId]
    override fun availableSigns(category: SignCategory?) = cardContents.map { it.sign }.filter { category == null || it.category == category }
}


class DemoLearningRepository : LearningRepository {
    private val progresses = linkedMapOf<SignId, CardProgress>()
    private val sessions = linkedMapOf<SessionId, LearningSession>()
    private val events = linkedMapOf<EventId, ReviewEvent>()

    @Synchronized
    override fun <T> inTransaction(block: LearningTransaction.() -> T): T {
        val progressSnapshot = progresses.toMap()
        val sessionSnapshot = sessions.toMap()
        val eventSnapshot = events.toMap()

        return try {
            Transaction().block()
        } catch (error: Throwable) {
            progresses.replaceWith(progressSnapshot)
            sessions.replaceWith(sessionSnapshot)
            events.replaceWith(eventSnapshot)
            throw error
        }
    }

    private fun <K, V> MutableMap<K, V>.replaceWith(snapshot: Map<K, V>) {
        clear()
        putAll(snapshot)
    }

    private inner class Transaction : LearningTransaction {
        override fun progressFor(signId: SignId): CardProgress = progresses[signId] ?: CardProgress()

        override fun saveProgress(signId: SignId, progress: CardProgress) {
            progresses[signId] = progress
        }

        override fun activeSession(): LearningSession? =
            sessions.values.singleOrNull { (it.status == com.barabara.core.model.SessionStatus.ACTIVE || it.pendingMeaning != null) }

        override fun session(sessionId: SessionId): LearningSession? = sessions[sessionId]

        override fun saveSession(session: LearningSession) {
            sessions[session.id] = session
        }

        override fun event(eventId: EventId): ReviewEvent? = events[eventId]

        override fun voidEvent(eventId: EventId) { events[eventId] = checkNotNull(events[eventId]).copy(voided = true) }
        override fun appendEvent(event: ReviewEvent) {
            events[event.id] = event
        }

        override fun allProgress(): Map<SignId, CardProgress> = progresses.toMap()
    }
}
