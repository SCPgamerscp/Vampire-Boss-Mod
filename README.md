# Vampire Boss Mod — 紅薔薇の夜姫 ロゼッタ

[日本語](./README.md) | [English](./README_EN.md)

Minecraft Forge **1.20.1** 向けのゴシック・ロリータ系吸血鬼ボス追加 Mod です。  
GeckoLib 4 による3Dモデル・アニメーション、専用の大型ストラクチャーダンジョン **「紅月大聖堂」**、オリジナル戦闘用モブ **「紅月の眷属コウモリ」**、約5分間のオリジナルボスBGM、そして強力な討伐ドロップ装備を追加します。

---

## 動作環境・前提 Mod

| 項目 | バージョン |
|---|---|
| Minecraft | `1.20.1` |
| Minecraft Forge | `47.3.0` 以上（`[47,)`） |
| **GeckoLib 4**（必須） | `4.4` 以上（`[4.4,)`） |
| Java（ビルド時） | JDK 17 |

---

## 主な追加要素

### 1. ボス: 紅薔薇の夜姫 ロゼッタ (`vampireboss:vampire_boss`)

- **基本ステータス**: 最大HP `2500` / 防御力 `24` / 防具強度 `12` / 攻撃力 `27.0` / ノックバック耐性 `0.85` / 単発被ダメージ上限 `200.0`
- **固有ギミック**:
  - **常時自動回復**: 毎秒回復し、周囲の「出血」状態の敵が多いほど回復量が強化されます。
  - **日光弱点**: 太陽光の下では炎上します。
  - **永続的な真夜中 & 紅月（ブラッドムーン）**: 戦闘中は空が紅月に染まり真夜中が維持され、撃破すると朝に戻ります。
  - **フェーズ固定進行**: HP減少で移行したフェーズは回復しても巻き戻りません（NBT保存対応）。
  - **技名アナウンス & オリジナルBGM**: 技発動時にチャット・アクションバーへ技名が表示され、周囲96ブロック以内で専用BGMが再生されます。
- **主な攻撃技**:
  1. **紅爪十字斬** — 近接クロス斬撃
  2. **紅薔薇の全天弾幕** — 360度全方位の3D弾幕
  3. **紅蓮急降下** — 上空からの高速急降下攻撃
  4. **領域展開「紅月大聖堂」** — 領域を展開し、4秒ごとに **紅月の眷属コウモリ** を20体召喚
  5. **紅槍の雨（スカーレット・レイン）** — 上空から降り注ぐ血槍の雨
  6. **紅月魔砲（ブラッドムーン・キャノン）** — 高威力の紅月ビーム照射
  7. **深紅の幻影斬** — 幻影を伴う高速斬撃
  8. **紅薔薇の大竜巻（スカーレット・テンペスト）** & **発狂弾幕「紅月嵐の狂宴」** — 竜巻と多段階3D発狂弾幕

### 2. オリジナルモブ: 紅月の眷属コウモリ (`vampireboss:crimson_bat`)

- 領域展開「紅月大聖堂」で召喚される攻撃用のオリジナル吸血コウモリです。
- **ステータス**: HP `24` / 防御力 `4` / 攻撃力 `7.5`（命中時に出血付与 & 吸血回復）
- **特性**: ロゼッタ本人の攻撃・弾幕・出血を完全に無効化（被弾演出なし・弾貫通）し、召喚から **3分間（3600 tick）** 経過すると自然消滅します。

### 3. 専用ダンジョン: 紅月大聖堂 (`vampireboss:blood_cathedral`)

- オーバーワールドの以下のバイオームに自然生成されます:
  - ダークフォレスト / タイガ / 原始の松のタイガ / 原始のトウヒのタイガ / 平原 / 森林 / シラカバの森 / 沼地
- 祭壇のチェストにはロゼッタを召喚するための **紅薔薇の聖杯** が確定で入っており、左右には宝物チェスト（**枯血の薔薇** や **回復阻害の加護のポーション / 聖なる加護のポーション Lv.1〜2** なども出現）が配置されています。

### 4. アイテム・装備

| アイテム名 | ID | 概要 |
|---|---|---|
| **紅薔薇の聖杯** | `vampireboss:crimson_chalice` | 右クリックでロゼッタを召喚。紅月大聖堂の祭壇チェスト入手、またはクラフト可能（金インゴット×4・赤色の染料×1・ネザースター×1・黒曜石×1） |
| **紅薔薇の細剣** | `vampireboss:crimson_rose_rapier` | ロゼッタの討伐報酬として手に入る専用の細剣 |
| **夜姫のコウモリ翼** | `vampireboss:night_princess_wings` | チェストプレート枠に装備できる GeckoLib 3D翼防具（防御力20・エリトラ滑空・落下ダメージ無効・夜間/暗所で暗視＆速度上昇＆滑空加速）。装備中に素手で右クリックすると地上からの跳躍離陸や空中での羽ばたき加速が可能 |
| **血薔薇のブローチ** | `vampireboss:blood_rose_brooch` | 最大耐久値 `10000`。所持中に致死ダメージを受けると耐久値1消費でクールダウンなし蘇生。常時パッシブ（出血無効・攻撃力上昇・吸血15%）＋右クリックで周囲8mに魔法ダメージ＆出血II＋自己回復の「血薔薇の護陣」（クールダウン10秒） |
| **枯血の薔薇** | `vampireboss:withered_blood_rose` | **回復阻害の加護のポーション** の醸造素材。不定形クラフト可能（ポピー×1・発酵したクモの目×1・石炭または木炭×1）。紅月大聖堂の宝物チェストからも入手可能 |
| **ロゼッタのスポーンエッグ** | `vampireboss:vampire_boss_spawn_egg` | クリエイティブ・検証用の召喚エッグ |

### 5. ポーション・ステータス効果

#### 回復阻害の加護 (`vampireboss:anti_heal_blessing`)
- 効果中に自分が攻撃元となるダメージ（近接・遠距離・武器スキル・出血の継続ダメージを含む全般）を与えると、対象に **30秒間** の **回復阻害** (`vampireboss:anti_heal`) デバフを付与します（高レベル効果は低レベルで上書きされません）。
- バニラ標準ポーションとして登録されているため、通常ポーション・スプラッシュポーション・残留ポーション・効果付きの矢に対応しています。
- 回復が阻害された対象にはパーティクル演出が発生し、ロゼッタの常時自動回復や吸血対策として有効です。Lv.4以上でも、1レベルごとに残り回復量が半分になります（醸造できる段階は従来どおり）。

| ポーションID | レベル（回復阻害率） | 効果時間 | 醸造レシピ |
|---|---|---|---|
| `vampireboss:anti_heal_blessing` | Lv.1（**80%** 阻害） | 3:00 | 奇妙なポーション ＋ 枯血の薔薇 |
| `vampireboss:long_anti_heal_blessing` | Lv.1（**80%** 阻害） | 8:00 | Lv.1 ＋ レッドストーン |
| `vampireboss:strong_anti_heal_blessing` | Lv.2（**90%** 阻害） | 2:00 | Lv.1（延長含む） ＋ グロウストーンダスト |
| `vampireboss:long_strong_anti_heal_blessing` | Lv.2（**90%** 阻害） | 5:00 | Lv.2 ＋ レッドストーン |
| `vampireboss:ultimate_anti_heal_blessing` | Lv.3（**95%** 阻害） | 1:30 | Lv.2（延長含む） ＋ 枯血の薔薇 |
| `vampireboss:long_ultimate_anti_heal_blessing` | Lv.3（**95%** 阻害） | 4:00 | Lv.3 ＋ レッドストーン |

#### 聖なる加護 (`vampireboss:holy_blessing`)
- 効果中は受ける **全てのダメージ** を 75% 軽減し、レベルが 1 上がるごとに残りダメージをさらに 75% 軽減します（`0.25^レベル`）。
- バニラ標準ポーションとして登録されており、通常・スプラッシュ・残留・効果付きの矢に対応。ダメージ軽減時には聖光のパーティクル演出が発生します。

| ポーションID | レベル（ダメージ軽減率） | 効果時間 | 醸造レシピ |
|---|---|---|---|
| `vampireboss:holy_blessing` | Lv.1（**75%** 軽減） | 3:00 | 奇妙なポーション ＋ 金のリンゴ |
| `vampireboss:long_holy_blessing` | Lv.1（**75%** 軽減） | 8:00 | Lv.1 ＋ レッドストーン |
| `vampireboss:strong_holy_blessing` | Lv.2（**93.75%** 軽減） | 2:00 | Lv.1（延長含む） ＋ グロウストーンダスト |
| `vampireboss:long_strong_holy_blessing` | Lv.2（**93.75%** 軽減） | 5:00 | Lv.2 ＋ レッドストーン |
| `vampireboss:ultimate_holy_blessing` | Lv.3（**98.44%** 軽減） | 1:30 | Lv.2（延長含む） ＋ 金のリンゴ |
| `vampireboss:long_ultimate_holy_blessing` | Lv.3（**98.44%** 軽減） | 4:00 | Lv.3 ＋ レッドストーン |

---

## 導入方法

1. Minecraft `1.20.1` に **Forge 47.3.0 以上** をインストールします。
2. 前提 Mod である **GeckoLib 4（4.4 以上）** を `mods` フォルダに入れます。
3. ビルド済みの `vampireboss-1.0.0.jar` を `mods` フォルダに入れて起動します。

---

## ビルド方法（開発者向け）

JDK 17 がインストールされた環境で、プロジェクトルートにて以下を実行します。

```bash
./gradlew build
```

ビルドに成功すると `build/libs/vampireboss-1.0.0.jar` が生成されます。

---

## 便利なコマンド（テスト・確認用）

```mcfunction
# 紅月大聖堂を探す
/locate structure vampireboss:blood_cathedral

# ロゼッタを直接召喚する
/summon vampireboss:vampire_boss

# 紅薔薇の聖杯を入手する
/give @s vampireboss:crimson_chalice

# 枯血の薔薇を入手する
/give @s vampireboss:withered_blood_rose 16

# 回復阻害の加護のポーション（Lv.1 / Lv.2 / Lv.3）を入手する
/give @s minecraft:potion{Potion:"vampireboss:anti_heal_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:strong_anti_heal_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:ultimate_anti_heal_blessing"}

# 聖なる加護のポーション（Lv.1 / Lv.2 / Lv.3）を入手する
/give @s minecraft:potion{Potion:"vampireboss:holy_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:strong_holy_blessing"}
/give @s minecraft:potion{Potion:"vampireboss:ultimate_holy_blessing"}
```

---

## ライセンス

MIT License
