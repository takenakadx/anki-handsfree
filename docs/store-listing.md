# Google Play ストア掲載情報（下書き）

## アプリ名（30 文字以内）

- 日本語: 聞き流し暗記カード
- English: Hands-free Flashcards

## 簡単な説明（80 文字以内）

- 日本語: AnkiDroid のカードを読み上げ、大きなボタンや音量キーで評価。散歩中も復習できます。
- English: Hear AnkiDroid cards read aloud; grade with big buttons or volume keys.

## 詳しい説明

### 日本語

AnkiDroid のデッキを、画面をほとんど見ずに復習できるアプリです。
問題と答えを読み上げ、画面いっぱいの大きなボタンか音量ボタンで評価できます。散歩中・通勤中・家事の合間の復習に。

■ 主な機能
・問題と答えを自動で読み上げ（問題と答えで別の言語を設定可能）
・画面全体が大きなタップ領域。見なくても押しやすい配置
・音量ボタンで操作（＋: 答えを見る → 正解 / −: もう一度 / − 長押し: 戻す）
・間違えて評価しても、直前のカードに戻って評価し直せる
・押したときの振動と評価の読み上げで、操作を耳と手で確認
・音声コマンド（任意）:「答え」「正解」「もう一度」など
・学習結果はそのまま AnkiDroid に保存。FSRS などのスケジュールや AnkiWeb 同期もそのまま使えます

■ ご利用には
AnkiDroid（無料）のインストールが必要です。

■ プライバシー
個人情報の収集・送信は行いません。広告もありません。

※ 本アプリは AnkiDroid に対応した非公式アプリであり、Anki（Ankitects Pty Ltd）および AnkiDroid の開発元とは関係ありません。Anki は Ankitects Pty Ltd の登録商標です。

### English

Review your AnkiDroid decks almost without looking at the screen.
The app reads each card aloud and lets you grade it with big full-screen buttons or the volume keys — perfect for walks, commutes and chores.

Features
- Reads questions and answers aloud (separate languages for front and back)
- Full-screen tap zones that are easy to hit without looking
- Volume-key control (+: show answer → Good / −: Again / hold −: undo)
- Undo: go back to the previous card and grade it again
- Haptic and spoken feedback for every action
- Optional voice commands ("answer", "good", "again", ...)
- Results are saved directly to AnkiDroid, so your schedule (including FSRS) and AnkiWeb sync keep working

Requirements
AnkiDroid (free) must be installed.

Privacy
No personal data is collected or sent. No ads.

This is an unofficial app that works with AnkiDroid. It is not affiliated with Anki (Ankitects Pty Ltd) or the AnkiDroid project. Anki is a registered trademark of Ankitects Pty Ltd.

## 画像

| 種類 | ファイル | サイズ |
| --- | --- | --- |
| アプリアイコン | [store/icon-512.png](store/icon-512.png) | 512×512 / 32bit PNG |
| フィーチャーグラフィック（日本語） | [store/feature-graphic-ja.png](store/feature-graphic-ja.png) | 1024×500 |
| フィーチャーグラフィック（英語） | [store/feature-graphic-en.png](store/feature-graphic-en.png) | 1024×500 |
| スクリーンショット（日本語） | [store/screenshots/ja/](store/screenshots/ja/) | 1080×1920 × 4 枚 |
| スクリーンショット（英語） | [store/screenshots/en/](store/screenshots/en/) | 1080×1920 × 4 枚（アプリ画面は日本語のまま） |

元データ: [store/src/](store/src/)（アイコン SVG、フィーチャーグラフィックの HTML、スクリーンショットの説明文スクリプト）

スクリーンショットの作り直し:
1. 画面のコードを変えて push すると、GitHub Actions が `store/screenshots/raw/` を撮り直してコミットする
2. `NODE_PATH=$(npm root -g) node docs/store/src/frame-screenshots.js` で説明文付きの画像を作る

## カテゴリ

教育

## データセーフティ（申告の目安）

- データの収集: なし
- データの共有: なし
- 補足: 音声コマンド（任意・初期設定 OFF）では端末の音声認識サービスを利用するが、本アプリは音声・認識結果を保存・送信しない
