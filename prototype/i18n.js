/* Presentation-only localization. Learning IDs, scores and Korean OCR text stay unchanged. */
(function(root){
 'use strict';
 const KEY='spot-k.language.v1';
 const japanese=typeof module!=='undefined'&&module.exports?require('./ja-content.js'):root.GanpanJapaneseCards;
 const catalog=typeof module!=='undefined'&&module.exports?require('./catalog.js').cards:root.GanpanCatalog.cards;
 const tierNames={Iron:'アイアン',Bronze:'ブロンズ',Silver:'シルバー',Gold:'ゴールド',Platinum:'プラチナ',Diamond:'ダイヤモンド',Master:'マスター',Challenger:'チャレンジャー'};
 const lines=`
Ready to learn|韓国の看板、
a new sign?|ひとつ覚えてみよう。
Learned|学んだ看板
Day streak|連続学習
In collection|集めた看板
DAILY SIGN|今日の看板
YOUR SIGNS|集めた看板
Scan|スキャン
Continue|続きから
Saved|保存した単語
Search signs|看板を探す
Korean or meaning|韓国語や意味で検索
No matching signs|当てはまる看板がありません
Start a lesson first|学習を始めると、続きから再開できます
No saved words yet|保存した単語はまだありません
Save a sign to review it here.|覚えたい看板を保存して、ここで復習しましょう。
Practice saved signs|保存した単語を復習
Home|ホーム
Learn|学ぶ
Collection|コレクション
DEMO LEAGUE|デモリーグ
DEMO|デモ
Sign hunters|看板ハンター
MY RANK|自分の順位
YOU|自分
You|自分
Top rank reached|トップに到達！
Full rankings|全員の順位を見る
Show less|閉じる
Sample players, not real user rankings. Your collected signs update your place here.|表示中の相手はサンプルです。実際のユーザー順位ではありません。看板を集めると自分の順位が変わります。
Sample players, not real user rankings.|相手はサンプルです。実際のユーザー順位ではありません。
signs|枚
sign|枚
days|日
day|日
Seen|見た看板
To review|要復習
Profile|マイページ
My|マイページ
Quiz|クイズ
Settings|設定
Edit profile|プロフィール編集
Favorites|お気に入り
Learning history|学習履歴
Practice|復習
Meaning|意味
Discover|見つける
Saved meaning|単語の意味
Saved pocket|復習ポケット
Collection category|カテゴリー
Scan sign|看板を登録
Scan a sign|看板を登録
Collected sign|集めた看板
Session complete|学習完了
Session complete!|学習完了！
Recover|データの確認
All signs|すべて
Food & cafés|グルメ・カフェ
Shopping|買い物
Getting around|移動
Services|サービス
Facilities|施設
Opening & notices|営業・お知らせ
Cafés & bakeries|カフェ・パン屋
Restaurant|飲食店
Health|医療・薬局
Shops & marts|お店・スーパー
Beauty|美容
Play & fun|遊び
More signs|その他の看板
Iron|アイアン
Bronze|ブロンズ
Silver|シルバー
Gold|ゴールド
Platinum|プラチナ
Diamond|ダイヤモンド
Master|マスター
Challenger|チャレンジャー
Hello, Explorer|こんにちは、旅人さん
Your next sign is ready.|今日の看板を見てみよう。
Signs learned|学んだ看板
Study streak|連続学習
Continue learning|学習を続ける
DAILY SIGN · ILLUSTRATION|今日の看板
Delicious gimbap|おいしいキンパ
Scan a sign|看板を登録
ADD TO COLLECTION|コレクションに追加
My collection|マイコレクション
TIER|ティア
Quick review|さっと復習
View all|すべて見る
Explore signs|看板を探す
Start learning|学習を始める
Resume session|続きから
Resume lesson|学習を再開
Start lesson|学習を始める
Look closer.|看板を見つけて、
Learn as you go.|韓国語を覚えよう。
Saved words|復習する単語
Choose a category|カテゴリーを選ぶ
YOUR JOURNEY|学習の記録
Your profile|マイプロフィール
Edit|編集
DAY STREAK|連続学習日数
SIGNS SEEN|学んだ看板
My pocket|復習ポケット
Words you save will appear here.|保存した単語がここに表示されます。
Practice saved signs|保存した単語を復習
About streaks|連続学習について
A saved swipe or correct quiz answer counts as a learning day. Days follow your device’s local calendar.|知らない単語の保存、またはクイズの正解でその日の学習が記録されます。日付は端末の時刻を基準にします。
Choose photo|写真を選ぶ
Take photo|写真を撮る
Remove photo|写真を削除
Nickname|ニックネーム
Your nickname|ニックネームを入力
Your photo stays in this browser.|写真はこのブラウザーにだけ保存されます。
Save profile|保存する
Cancel|キャンセル
Preparing photo…|写真を準備しています…
No favorites yet|お気に入りはまだありません
Tap ☆ on a sign to keep it here.|気になる看板の☆を押すと、ここに保存できます。
Favorited|お気に入りに追加済み
Add to favorites|お気に入りに追加
Remove from favorites|お気に入りから削除
Pause session|学習を一時停止
Session progress|学習の進み具合
Learning progress|学習の進み具合
PRACTICE|復習
One more try|もう一度
Couldn’t load this sign.|写真を読み込めませんでした。
Try again|もう一度試す
Skip practice|復習を終える
Skip sign|この看板を飛ばす
Korean sign|韓国語の看板
Swipe left if you do not know the sign. Swipe right if you know it. You can also use the choices below or the left and right arrow keys.|知らない看板は左、知っている看板は右へスワイプ。下のボタンや左右の矢印キーでも選べます。
REVIEW|あとで復習
GOT IT!|わかった！
✕ Review|✕ あとで復習
✓ Got it!|✓ わかった！
Undo last swipe|直前の操作を戻す
Undo last answer|直前の回答を戻す
Go to Learn|学ぶ画面へ
Finish session|学習を終える
Next sign|次の看板へ
Sign meaning|看板の意味
FEATURED WORD|今日の単語
SAVED WORD|保存した単語
Seoul scene|ソウルの街角
Korean street sign|韓国の街角の看板
Illustrated Korean gimbap storefront|キンパ店のイメージ画像
Spotted sign|見つけた看板
Real photo being prepared. Your saved word is safe.|写真を準備中です。保存した単語は消えません。
SIGN MEANING|韓国語の意味
Street tip|街歩きのヒント
Word parts|単語の組み立て
Seaweed|海苔
Rice|ご飯
Cooked rice|ご飯
Laundry|洗濯
Convenience|便利
Store|店
Books|本
Place|場所
Food|食事
Bread|パン
Shop|店
Rice cakes|韓国餅
Flowers|花
Parking|駐車
Room|部屋
Facility|施設
Art|美術
Gallery|展示施設
Movies|映画
Theater|劇場
Back to Favorites|お気に入りに戻る
Back to Home|ホームに戻る
Back to Saved words|復習ポケットに戻る
Review saved words|保存した単語を復習
View progress|学習の記録を見る
Next pack|次のセットへ
Ready for another round?|もう一度やってみる？
More signs are ready to review.|復習できる看板があります。
Let’s try another time.|また挑戦しよう。
No signs could be loaded.|看板の写真を読み込めませんでした。
No answers were recorded for this session. Keep the assets folder next to the HTML file, or try another category.|今回は回答が記録されていません。画像フォルダーをHTMLと同じ場所に置くか、別のカテゴリーをお試しください。
Back to Learn|学ぶ画面に戻る
YOUR WORDS|保存した単語
No saved words yet|保存した単語はまだありません
Swipe left on an unfamiliar sign.|知らない看板を左にスワイプすると保存できます。
Photos for these saved words are being prepared.|保存した単語の写真を準備中です。
YOUR SIGN COLLECTION|看板コレクション
See it. Save it.|見つけて、集めよう。
Your own little map of Korean signs.|韓国の街で見つけた看板を記録しよう。
CURRENT TIER|現在のティア
All tiers unlocked ✨|すべてのティアを達成 ✨
Tier goals|ティアの目標
Every sign you capture moves you forward.|看板を集めるとティアが上がります。
Starting tier|最初のティア
Categories|カテゴリー
Opening your collection…|コレクションを開いています…
Collection progress|コレクションの進み具合
Scan Sign|看板を登録
DETAIL COLLECTION|カテゴリー別コレクション
Progress|進み具合
No signs here yet|このカテゴリーはまだ空です
Find one on the street and add it.|街で看板を見つけたら、写真を追加しましょう。
Loading photos…|写真を読み込んでいます…
ADD TO YOUR COLLECTION|コレクションに追加
Spot a sign?|看板を見つけた？
Take a photo, then tell us the Korean letters.|写真を撮って、看板の韓国語を入力してください。
Your sign photo|看板の写真
Keep the sign easy to read|文字が読めるように撮りましょう
Korean text on the sign|看板に書かれた韓国語
Sign photo to save|登録する看板の写真
Prototype: enter the text you see. Automatic photo reading comes with the app build.|この試作版では文字を手入力してください。写真からの自動読み取りはアプリ版で対応予定です。
Category|カテゴリー
Suggested from the text · you can change it|入力した文字からの候補・変更できます
Preparing…|準備中…
Add to Collection|コレクションに追加
Captured sign showing|写真に写った看板：
Added|追加日：
Back to|戻る：
Slower pronunciation|ゆっくり発音する
Listen at a gentle pace for easier understanding.|韓国語を少しゆっくり再生します。
Listen after revealing a meaning. Playback uses a free Korean voice from your device. Turn on slower pronunciation for a gentler pace. No account or API key needed.|意味を確認した後に発音を聞けます。端末の韓国語音声を使うため、会員登録は不要です。
Explanation language|説明の言語
English|英語
Japanese|日本語
YOUR LEARNING, YOUR DEVICE|学習データはこの端末に
Your progress stays in this browser. It won’t move to another browser or device. Clearing browser data removes it.|学習記録はこのブラウザーに保存されます。別の端末には引き継がれず、ブラウザーデータを消すと記録も消えます。
Reset learning data|学習データをリセット
About K-Spot|K-Spotについて
KOREAN SIGN STUDY · DESIGN PROTOTYPE 1.0|韓国語の看板学習 · 試作版 1.0
YOUR KOREAN, GROWING|広がる韓国語の知識
everyday signs reviewed|復習した街の看板
No signs explored yet|学習した看板はまだありません
Start with one sign.|まずは看板を1枚見てみよう。
You’re up to date.|今のところ復習はありません。
Review signs|看板を復習
Your everyday Korean|学んだ韓国語
Signs explored, not a test score.|テストの点数ではなく、見つけた看板の数です。
Let’s take a moment.|データを確認しましょう。
We couldn’t open your progress.|学習記録を開けませんでした。
Your saved data hasn’t been erased. Check that browser storage is available, then try again.|記録は削除されていません。ブラウザーの保存機能を確認して、もう一度お試しください。
Open settings|設定を開く
Couldn’t save your changes. Check your browser’s storage settings and try again.|変更を保存できませんでした。ブラウザーの保存設定を確認して、もう一度お試しください。
Could not open your collection.|コレクションを開けませんでした。
This browser cannot save a collection.|このブラウザーではコレクションを保存できません。
Could not open the collection.|コレクションを開けませんでした。
Could not update the collection.|コレクションを更新できませんでした。
Couldn’t save this answer. Please try again.|回答を保存できませんでした。もう一度お試しください。
No signs are ready here. Try another category.|このカテゴリーにはまだ学べる看板がありません。別のカテゴリーをお試しください。
Korean audio is unavailable in this browser. Try Chrome, Edge or Safari with a Korean voice installed.|このブラウザーでは韓国語音声を再生できません。韓国語音声を追加したChrome、Edge、Safariでお試しください。
No Korean voice is available yet. Enable Korean text-to-speech in your device settings, then try again.|韓国語の音声が見つかりません。端末の設定で韓国語の読み上げを有効にしてください。
Audio could not play. Please try again or check your device’s Korean voice settings.|音声を再生できませんでした。もう一度試すか、端末の韓国語音声設定を確認してください。
Audio could not play. Please try again.|音声を再生できませんでした。もう一度お試しください。
Korean audio is unavailable in this browser.|このブラウザーでは韓国語音声を再生できません。
Add a Korean voice in your device settings to hear this sign.|看板の発音を聞くには、端末の設定で韓国語音声を追加してください。
Choose an image under 15 MB.|15MB以下の画像を選んでください。
Could not read this photo.|写真を読み込めませんでした。
Could not prepare this photo.|写真を準備できませんでした。
Could not read this photo. Try a JPG or PNG.|写真を読み込めませんでした。JPGかPNGをお試しください。
Could not open that photo.|写真を開けませんでした。
Add a photo and the Korean text before saving.|保存する前に、写真と看板の韓国語を入力してください。
Sign added to your collection!|看板をコレクションに追加しました！
Could not save this sign. Please try again.|看板を保存できませんでした。もう一度お試しください。
Profile saved.|プロフィールを保存しました。
Use a nickname up to 20 characters and choose a supported photo.|ニックネームは20文字以内にし、対応する写真を選んでください。
Added to favorites.|お気に入りに追加しました。
Removed from favorites.|お気に入りから削除しました。
Saved word. Meaning revealed.|単語を保存しました。意味を確認しましょう。
Known word. Moving on.|知っている単語として記録しました。次へ進みます。
Last answer undone. Swipe again.|直前の回答を取り消しました。もう一度スワイプしてください。
That answer can no longer be undone.|この回答は取り消せません。
Learning data reset.|学習データをリセットしました。
Couldn’t reset your data. Nothing was changed. Try again.|データを削除できませんでした。記録はそのままです。もう一度お試しください。
Choose a JPG, PNG, WebP or HEIC photo under 15 MB.|15MB以下のJPG、PNG、WebP、HEIC画像を選んでください。
This photo could not open here. Try a JPG or PNG photo.|この写真は開けませんでした。JPGかPNGをお試しください。
Could not prepare this photo. Please try another one.|写真を準備できませんでした。別の写真をお試しください。
Recover or reset your saved progress before changing settings.|設定を変える前に、学習記録を復旧するかリセットしてください。
Progress was updated in another tab.|別のタブで学習記録が更新されました。
Public domain|パブリックドメイン
Ready to practice?|クイズに挑戦する？
Match an English clue to a Korean sign.|日本語の説明に合う韓国語の看板を選ぼう。
Read a real sign and choose its meaning.|写真の韓国語を見て、意味を選ぼう。
Quiz mode|クイズの種類
Match signs|看板マッチ
Photo quiz|写真クイズ
Start quiz|クイズを始める
RETRY RESULTS|再挑戦の結果
QUIZ RESULTS|クイズの結果
Keep practicing|もう少し練習しよう
All clear!|全問クリア！
correct|正解
Every question complete|すべて回答しました
Retry missed questions|間違えた問題に再挑戦
Play again|もう一度遊ぶ
Which Korean sign fits?|説明に合う看板はどれ？
What does the outlined word mean?|赤枠の韓国語はどんな意味？
ENGLISH DESCRIPTION|看板の説明
Tap the red box to enlarge.|赤枠をタップすると拡大できます。
STREET ESSENTIAL|街で見つけた韓国語
Listen to Korean pronunciation|韓国語の発音を聞く
Place selected Korean answer|選んだ韓国語を置く
Drop the Korean sign here|ここに韓国語を置く
Korean signs|韓国語の看板
English answers|意味の選択肢
Hint|ヒント
One more hint|もう一つヒント
Hints shown|ヒントを表示済み
I don’t know|わからない
Two choices removed.|選択肢を2つ減らしました。
One choice removed.|選択肢を1つ減らしました。
Awesome!|正解！
Saved for retry|あとで再挑戦
Your answer:|あなたの回答：
Answer:|正解：
See results|結果を見る
The photo could not load.|写真を読み込めませんでした。
Try loading photo again|写真をもう一度読み込む
Today’s activity could not be saved.|今日の学習記録を保存できませんでした。
Retry saving activity|保存を再試行
Korean audio is unavailable on this device.|この端末では韓国語音声を再生できません。
Install a Korean voice in your device settings to listen.|端末の設定で韓国語音声を追加してください。
Real photo · Credits|実際の写真 · 出典
Generated image · Details|生成した画像 · 詳細
Outlined word|赤枠の単語
Full sign photo|看板の写真全体
Zoom out|縮小
Zoom in|拡大
Close photo|写真を閉じる
Show full photo|写真全体を見る
Enlarge outlined word|赤枠の単語を拡大
Use + and − to zoom. Scroll to explore the image.|＋と－で拡大・縮小できます。画像をスクロールして見てください。
Pause this session?|学習を一時停止しますか？
Your answers and saved words are already stored. You can continue where you left off.|回答と保存した単語は記録済みです。続きから再開できます。
Keep learning|学習を続ける
Leave session|学習をやめる
A fresh start?|学習記録をリセットしますか？
This removes all your learning progress and settings from this browser. It can’t be undone.|このブラウザーの学習記録と設定を削除します。元には戻せません。
Reset data|データを削除
Start a new session?|新しい学習を始めますか？
Your saved answers will stay, but the current session will end.|保存済みの回答は残りますが、今の学習は終了します。
Keep current session|今の学習を続ける
Start new|新しく始める
A little more Korea.|韓国の街を、もっと身近に。
Keep exploring|探し続ける
Skip to learning|学習画面へ
KOREAN, OUT IN THE WORLD|街で出会う韓国語
See the sign.|看板を見れば、
Know the|街がもっと
place.|わかる。
Learn Korean from the signs around you.|街角の看板から韓国語を学ぼう。
THE EVERYDAY|身近な街
SMALL SIGNS|小さな看板から
BIG DISCOVERIES|大きな発見
Study a little. See more.|少し学んで、もっと楽しもう。
SEOUL & EVERYWHERE|ソウルから、その先へ
PRACTICAL KOREAN FOR EVERYDAY PLACES|街で使える韓国語
SIGN SCENES|看板の写真
Made for the moments between destinations.|旅の途中に、韓国語をひとつ。
Generated for the K-Spot prototype; this is a simulated street photograph.|K-Spotの試作版用に作成した画像です。実在する場所の記録写真ではありません。
Generated for this local Korean sign study prototype with the built-in image generation tool.|韓国語学習の試作版用に生成した画像です。実在する場所を撮影したものではありません。
Generated street-scene illustration; the interface adds a red target outline.|生成した街角の画像に、学ぶ単語の赤枠を重ねています。
OpenAI image generation|OpenAIによる画像生成
Project-generated prototype asset|試作版用の生成画像
One scene cropped from a generated contact sheet; the interface adds a red target outline.|生成画像の一場面を切り出し、学ぶ単語に赤枠を付けています。
Original photo unchanged. Interface crops the view and adds a red target outline.|元の写真は加工せず、画面上で表示範囲と赤枠を重ねています。
Please enable JavaScript to try the interactive learning experience.|体験版を使うにはJavaScriptを有効にしてください。
`;
 const ui=Object.fromEntries(lines.trim().split('\n').map(line=>{const n=line.indexOf('|');return [line.slice(0,n),line.slice(n+1)];}));
 const cardText=new Map();
 for(const card of catalog){const ja=japanese[card.id];if(ja)for(const field of ['meaning','context','hint'])cardText.set(card[field],ja[field]);}
 const photoData=typeof module!=='undefined'&&module.exports?require('./photo-sources.js').photos:root.GanpanPhotos.photos;
 const generatedTitles=new Map(Object.entries(photoData).filter(([,photo])=>photo.kind==='generated').map(([id,photo])=>[photo.title,`韓国の街角（再現画像）：${japanese[id]?.meaning||id}`]));
 let language='en',savedLanguage;
 try{savedLanguage=root.localStorage?.getItem(KEY);}catch{}
 if(savedLanguage==='ja'||savedLanguage==='en')language=savedLanguage;
 else if(/^ja(?:-|$)/i.test(root.navigator?.language||''))language='ja';
 const originals=new WeakMap();
 const attributeOriginals=new WeakMap();
 function current(){return language;}
 function setLanguage(value){if(!['en','ja'].includes(value))throw new RangeError('Unsupported language');language=value;try{root.localStorage?.setItem(KEY,value);}catch{}return language;}
 function translateCore(value){
  if(cardText.has(value))return cardText.get(value);
  if(Object.hasOwn(ui,value))return ui[value];
  let m;
  if((m=/^Hello, (.+)$/.exec(value)))return `${m[1]}さん、こんにちは`;
  if((m=/^(\d+) words? to review$/.exec(value)))return `復習する単語が${m[1]}語`;
  if((m=/^View all \((\d+)\)$/.exec(value)))return `すべて見る（${m[1]}）`;
  if((m=/^([☕🍜✚▣✿♫➜✦📍●])\s+(.+)$/u.exec(value)))return `${m[1]} ${translateCore(m[2])}`;
  if((m=/^Korean street scene: ([a-z-]+)$/.exec(value)))return `韓国の街角（再現画像）：${japanese[m[1]]?.meaning||m[1]}`;
  if((m=/^(\d+) photo-backed signs · (\d+) vocabulary entries\. The red outline marks the word to learn\.$/.exec(value)))return `写真付きの看板${m[1]}枚・学習単語${m[2]}語。赤枠が覚える単語です。`;
  if((m=/^(\d+) saved signs$/.exec(value)))return `保存した看板：${m[1]}件`;
  if((m=/^(\d+) signs?$/.exec(value)))return `${m[1]}枚の看板`;
  if((m=/^(\d+) players$/.exec(value)))return `${m[1]}人の参加者`;
  if((m=/^(\d+) signs? to climb$/.exec(value)))return `次の順位まであと${m[1]}枚`;
  if((m=/^(Iron|Bronze|Silver|Gold|Platinum|Diamond|Master|Challenger) tier$/.exec(value)))return `${tierNames[m[1]]}ティア`;
  if((m=/^(\d+) collected$/.exec(value)))return `${m[1]}枚収集`;
  if((m=/^(\d+) days?$/.exec(value)))return `${m[1]}日`;
  if((m=/^([A-Z]+) TIER$/.exec(value)))return `${tierNames[m[1][0]+m[1].slice(1).toLowerCase()]||m[1]}ティア`;
  if((m=/^(\d+) SIGN SCENES$/.exec(value)))return `看板の写真 ${m[1]}枚`;
  if((m=/^(\d+) (?:sign|signs) reviewed today$/.exec(value)))return `今日復習した看板：${m[1]}枚`;
  if((m=/^(\d+) (?:sign|signs) couldn’t be loaded\.$/.exec(value)))return `読み込めなかった看板：${m[1]}枚`;
  if((m=/^✦ Tier (.+)$/.exec(value)))return `✦ ${tierNames[m[1]]||m[1]}ティア`;
  if((m=/^(.+) tier unlocked!$/.exec(value)))return `${tierNames[m[1]]||m[1]}ティアに昇格！`;
  if((m=/^Korean sign; outlined target: (.+)$/.exec(value)))return `韓国語の看板。赤枠の単語：${m[1]}`;
  if((m=/^(\d+)-day streak$/.exec(value)))return `${m[1]}日連続で学習中`;
  if((m=/^(\d+) min$/.exec(value)))return `${m[1]}分`;
  if((m=/^(\d+) to (Iron|Bronze|Silver|Gold|Platinum|Diamond|Master|Challenger)$/.exec(value)))return `${tierNames[m[2]]}まであと${m[1]}枚`;
  if((m=/^(\d+)–(\d+) signs$/.exec(value)))return `${m[1]}～${m[2]}枚`;
  if((m=/^(\d+)\+ signs$/.exec(value)))return `${m[1]}枚以上`;
  if((m=/^Collect (\d+) signs$/.exec(value)))return `${m[1]}枚集める`;
  if((m=/^(\d+) questions used hints$/.exec(value)))return `${m[1]}問でヒントを使用`;
  if((m=/^(\d+) to try again$/.exec(value)))return `再挑戦する問題：${m[1]}問`;
  if((m=/^(\d+) correct in a row$/.exec(value)))return `${m[1]}問連続正解`;
  if((m=/^Original score: (.+)$/.exec(value)))return `最初の結果：${m[1]}`;
  if((m=/^Awesome!\s*(.*)$/.exec(value)))return `正解！${m[1]?` ${m[1]}`:''}`;
  if((m=/^−(\d+) heart$/.exec(value)))return `ハート−${m[1]}`;
  if((m=/^·\s*(.+)$/.exec(value)))return `· ${translateCore(m[1])}`;
  if((m=/^WORD (\d+) OF (\d+)$/.exec(value)))return `${m[2]}語中${m[1]}語目`;
  if((m=/^Place “(.+)” here$/.exec(value)))return `「${m[1]}」をここに置く`;
  if((m=/^Back to (.+)$/.exec(value)))return `${translateCore(m[1])}に戻る`;
  if((m=/^Tier (.+)$/.exec(value)))return `${tierNames[m[1]]||m[1]}ティア`;
  if((m=/^BEST (\d+)$/.exec(value)))return `最高${m[1]}日`;
  if((m=/^(\d+) hearts remaining$/.exec(value)))return `残りハート${m[1]}`;
  if((m=/^(\d+) day streak$/.exec(value)))return `${m[1]}日連続`;
  if((m=/^Next review: (.+)$/.exec(value)))return `次の復習：${m[1]}`;
  if((m=/^(\d+) signs? ready to review$/.exec(value)))return `復習できる看板：${m[1]}枚`;
  if((m=/^(.+) tier emblem$/.exec(value)))return `${tierNames[m[1]]||m[1]}のエンブレム`;
  if((m=/^Hear (.+)$/.exec(value)))return `${m[1]}の発音を聞く`;
  if((m=/^View (.+)$/.exec(value)))return `${m[1]}を見る`;
  if(value.includes(' · ')){const parts=value.split(' · '),translated=parts.map(translateCore);if(translated.some((part,i)=>part!==parts[i]))return translated.join(' · ');}
  if(value.includes('Generated for the K-Spot prototype;')||value.includes('Generated for this local Korean sign study prototype')||value.includes('Original photo unchanged. Interface crops the view')){
   let result=value;
   for(const [title,translated] of generatedTitles)if(result.includes(title)){result=result.replace(title,translated);break;}
   for(const phrase of ['OpenAI image generation','Project-generated prototype asset','Generated for the K-Spot prototype; this is a simulated street photograph.','Generated for this local Korean sign study prototype with the built-in image generation tool.','One scene cropped from a generated contact sheet; the interface adds a red target outline.','Generated street-scene illustration; the interface adds a red target outline.','Original photo unchanged. Interface crops the view and adds a red target outline.','Public domain'])result=result.replaceAll(phrase,ui[phrase]);
   return result.replace('試作版用の生成画像. ','試作版用の生成画像。');
  }
  return value;
 }
 function translateText(value,to=language){if(to!=='ja')return String(value);const s=String(value),trim=s.trim();if(!trim)return s;const translated=translateCore(trim);return translated===trim?s:s.replace(trim,translated);}
 function card(id,to=language){return to==='ja'?japanese[id]||null:null;}
 function localize(container){
  if(!container||typeof document==='undefined')return;
  document.documentElement.lang=language;
  const walker=document.createTreeWalker(container,NodeFilter.SHOW_TEXT);
  while(walker.nextNode()){
   const node=walker.currentNode,parent=node.parentElement;if(!parent||parent.closest('[lang="ko"],script,style,textarea,[data-i18n-ignore]'))continue;
   const cached=originals.get(node);if(!cached||node.nodeValue!==cached.output)originals.set(node,{source:node.nodeValue,output:node.nodeValue});
   const entry=originals.get(node),output=translateText(entry.source);if(node.nodeValue!==output)node.nodeValue=output;entry.output=output;
  }
  const elements=[container,...container.querySelectorAll('*')];
  for(const el of elements){if(el.closest?.('[lang="ko"],[data-i18n-ignore]'))continue;let entry=attributeOriginals.get(el);if(!entry){entry={};attributeOriginals.set(el,entry);}for(const name of ['aria-label','title','placeholder','alt']){const value=el.getAttribute?.(name);if(value===null)continue;if(!entry[name]||value!==entry[name].output)entry[name]={source:value,output:value};const output=translateText(entry[name].source);if(value!==output)el.setAttribute(name,output);entry[name].output=output;}}
 }
 const api={current,setLanguage,translateText,card,localize,ui,tierNames};
 if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.GanpanI18n=api;
})(typeof window!=='undefined'?window:globalThis);
