// 撮影したスクリーンショット（docs/store/screenshots/raw）に説明文を付けて、
// Google Play 用の画像（1080×1920）を作る。
//   NODE_PATH=$(npm root -g) node docs/store/src/frame-screenshots.js
const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

const root = path.resolve(__dirname, '..');
const raw = path.join(root, 'screenshots', 'raw');

const captions = {
  ja: [
    ['01_question', '読み上げを聞いて、思い出す', '画面のどこをタップしても答えへ'],
    ['02_answer', '大きなボタンと音量キーで評価', '画面を見なくても押せる。間違えたら「戻す」'],
    ['03_home', 'AnkiDroid のデッキで復習', '結果はそのまま AnkiDroid に保存'],
    ['04_settings', '問題と答えで読み上げ言語を設定', '速度・音量、読み上げ中の音楽の扱いも選べる'],
  ],
  en: [
    ['01_question', 'Listen, then recall', 'Tap anywhere to hear the answer'],
    ['02_answer', 'Big buttons or volume keys', 'No need to look. Made a mistake? Undo'],
    ['03_home', 'Review your AnkiDroid decks', 'Results are saved straight to AnkiDroid'],
    ['04_settings', 'Separate voices for front and back', 'Speech rate and volume-key control, too'],
  ],
};

const html = (img, title, sub) => `<!doctype html><html><head><meta charset="utf-8"><style>
html,body{margin:0;width:1080px;height:1920px;overflow:hidden}
body{background:linear-gradient(160deg,#14917F,#0C6A5C);font-family:'Noto Sans CJK JP','Noto Sans JP',sans-serif;color:#fff;
  display:flex;flex-direction:column;align-items:center}
.t{text-align:center;padding:110px 60px 0;height:300px;box-sizing:border-box}
h1{font-size:60px;margin:0 0 22px;line-height:1.25;white-space:nowrap}
p{font-size:36px;margin:0;opacity:.92}
.phone{margin-top:40px;width:800px;height:1422px;border-radius:56px;background:#0b1f1b;padding:18px;box-sizing:content-box;
  box-shadow:0 30px 80px rgba(0,0,0,.35)}
.phone img{width:800px;height:1422px;border-radius:40px;display:block;object-fit:cover;object-position:top}
</style></head><body>
<div class="t"><h1>${title}</h1><p>${sub}</p></div>
<div class="phone"><img src="data:image/png;base64,${fs.readFileSync(img).toString('base64')}"></div>
</body></html>`;

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1080, height: 1920 } });
  // 今は日本語のストアページだけ。英語も作るときは LANGS=ja,en を付けて実行する
  const langs = (process.env.LANGS || 'ja').split(',');
  for (const [lang, items] of Object.entries(captions).filter(([l]) => langs.includes(l))) {
    const out = path.join(root, 'screenshots', lang);
    fs.mkdirSync(out, { recursive: true });
    for (const [name, title, sub] of items) {
      await page.setContent(html(path.join(raw, name + '.png'), title, sub), { waitUntil: 'load' });
      await page.screenshot({ path: path.join(out, name + '.png') });
      console.log(lang, name);
    }
  }
  await browser.close();
})();
