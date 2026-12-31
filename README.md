# EcoEgg

EcoEggは、MinecraftのSpigotプラグインで、MOBを卵に変換する機能を提供します。特別な魔道書を使用してMOBをスポーンエッグに変換し、後で孵化させることができます。

## 機能

### 主要機能
- **MOB卵化**: 魔道書を使ってMOBをスポーンエッグに変換
- **設定可能なドロップテーブル**: MOB毎に個別のドロップ率と数量を設定
- **ルートボーナスシステム**: レベル1-3のルートボーナス効果
- **WorldGuard連携**: 地域保護プラグインとの統合（オプション）
- **包括的なコマンドシステム**: 管理とプレイヤー向けの豊富なコマンド

### 対応MOB
ALLAY, ARMADILLO, AXOLOTL, BAT, BEE, BLAZE, BOGGED, BREEZE, CAMEL, CAMEL_HUSK, CAT, CAVE_SPIDER, CHICKEN, COD, COPPER_GOLEM, COW, CREAKING, CREEPER, DOLPHIN, DONKEY, DROWNED, ELDER_GUARDIAN, ENDERMAN, ENDERMITE, EVOKER, FOX, FROG, GHAST, GLOW_SQUID, GOAT, GUARDIAN, HAPPY_GHAST, HOGLIN, HORSE, HUSK, IRON_GOLEM, LLAMA, MAGMA_CUBE, MOOSHROOM, MULE, NAUTILUS, OCELOT, PANDA, PARCHED, PARROT, PHANTOM, PIG, PIGLIN, PIGLIN_BRUTE, PILLAGER, POLAR_BEAR, PUFFERFISH, RABBIT, RAVAGER, SALMON, SHEEP, SHULKER, SILVERFISH, SKELETON, SKELETON_HORSE, SLIME, SNIFFER, SNOW_GOLEM, SPIDER, SQUID, STRAY, STRIDER, SULFUR_CUBE, TADPOLE, TRADER_LLAMA, TROPICAL_FISH, TURTLE, VEX, VILLAGER, VINDICATOR, WANDERING_TRADER, WITCH, WITHER_SKELETON, WOLF, ZOGLIN, ZOMBIE, ZOMBIE_HORSE, ZOMBIE_NAUTILUS, ZOMBIE_VILLAGER, ZOMBIFIED_PIGLIN

## インストール

### 必要条件
- **Minecraft**: 26.3以上
- **Spigot/Paper**: 26.3以上（Paperを推奨。Spigotでは、銅ゴーレムの錆など一部の状態を引き継げません）
- **Java**: 25以上
- **EcoFramework**: 必須依存関係（0.30）
- **WorldGuard**: オプション（地域保護機能を使用する場合。7.0.22で確認）

### インストール手順
1. [EcoFramework](https://github.com/ecolight15/EcoFramework)をダウンロードし、`plugins`フォルダに配置
2. EcoEggプラグイン(.jar)を`plugins`フォルダに配置
3. サーバーを再起動
4. 必要に応じて設定ファイルを編集

### 1.13からの更新手順
1. サーバーを停止し、`plugins/EcoEgg`フォルダとワールドをバックアップ
2. `plugins/EcoEgg`フォルダを共有しているサーバーは、すべて同時に更新
3. EcoEggとEcoFrameworkのプラグイン(.jar)を差し替え
4. `config.yml`の`pages`に、新しく対応したMOBを追記（自動では追加されません）
5. サーバーを起動

- 1.13以前で作成した卵は、そのまま孵化できます
- 1.14で保存した卵は、1.13では孵化できない場合があります。元のバージョンに戻す場合は、バックアップから復元してください
- `spigot.yml`を作り直すと、最大HPの上限（`settings.attribute.maxHealth.max`）が下がる場合があります。以前の値を引き継いでください

## 設定

### config.yml

```yaml
# ドロップテーブル設定例
droptable:
  ender_dragon:
    amount: 3        # ドロップ数
    rate: 1          # ドロップ率（1/rate）
    lootbonus:
      level1: 1.4    # ルートボーナスレベル1
      level2: 1.7    # ルートボーナスレベル2
      level3: 2.0    # ルートボーナスレベル3
  witch:
    amount: 1
    rate: 100
    lootbonus:
      level1: 2.0
      level2: 3.0
      level3: 4.0

# 魔道書設定
title: '魔道書「えこたまご」'      # 本のタイトル
name: '魔道書「えこたまご」'       # アイテム表示名
author: '神官えこ'                # 著者名
pages:                            # ページ内容
  - 'この書物は生物を卵化する効果があります。対象に向かって右クリックで発動。使用後この書物は消滅します。次ページは対象生物一覧。'
  - 'BAT, BEE, BLAZE, CAVE_SPIDER, ...'

# WorldGuard連携
WorldGuard:
  Enabled: false    # true で有効化

# 除外エンティティ
IgnoreEntity:
  - 'WARDEN'        # 変換対象外のMOB
```

## 使用方法

### 基本的な使い方
1. `/ece book` コマンドで魔道書を入手
2. 変換したいMOBに向かって魔道書を右クリック
3. MOBがスポーンエッグに変換されます
4. スポーンエッグを設置して右クリックでMOBを再生成

### 卵化するときの注意
- **持ち物**: 馬の仲間・オオカミ・ブタ・キツネ・アレイなどの装備や荷物は、卵化したときに地面へ落ちます。ゾンビやスケルトンなどの装備は、卵に保存されます
- **引き継がれる状態**: 名前・体力・年齢・飼い主・種類・村人の職業と取引などは、孵化したときに復元されます
- **引き継がれない状態**: 座った状態、スライムの大きさなどは、孵化したときに初期化されます

### 卵化できないMOB
以下の場合は、魔道書を消費せずに中止します。
- 倒れているMOB
- 治療中のゾンビ村人、取引したことのあるゾンビ村人
- 点火しているスルファーキューブ
- クリーキングの心臓につながっているクリーキング

`IgnoreEntity`に設定したMOBと、他のプレイヤーが飼っている動物は卵化できず、魔道書を1冊消費します（OPを除く。クリエイティブモードでは消費しません）。

### 村人を孵化するときの注意
一度も取引していない村人は、その職業の職業ブロックを右クリックして孵化させてください。別のブロックでは、職業と取引が失われるため孵化を中止します。卵は消費しません。ただし、ソウルサンドの上では中止されず、職業と取引は引き継がれません。

### 管理者向け
- `/ece reload` - 設定ファイルを再読み込み
- `/ece info <プレイヤー名>` - プレイヤーの情報表示
- `/ece set <オプション> <値>` - 設定値を変更

## コマンド

| コマンド | 説明 | 権限 |
|---------|------|------|
| `/ece` | メインコマンド | `ecoegg` |
| `/ece reload` | 設定再読み込み | `ecoegg.reload` |
| `/ece info` | 情報表示 | `ecoegg.info` |
| `/ece infoegg` | 卵情報表示 | `ecoegg.infoegg` |
| `/ece get` | アイテム取得 | `ecoegg.get` |
| `/ece set` | 設定変更 | `ecoegg.set` |
| `/ece book` | 魔道書取得 | `ecoegg.book` |
| `/ece bookupdate` | 魔道書更新 | `ecoegg.bookupdate` |
| `/ece egg` | 卵管理 | `ecoegg.egg` |

## 権限

- `ecoegg` - 基本権限
- `ecoegg.reload` - 設定再読み込み権限
- `ecoegg.info` - 情報表示権限
- `ecoegg.infoegg` - 卵情報表示権限
- `ecoegg.get` - アイテム取得権限
- `ecoegg.set` - 設定変更権限
- `ecoegg.book` - 魔道書取得権限
- `ecoegg.bookupdate` - 魔道書更新権限
- `ecoegg.egg` - 卵管理権限

## WorldGuard連携

WorldGuardプラグインがインストールされている場合、地域保護機能を利用できます：

1. `config.yml`で`WorldGuard.Enabled: true`に設定
2. 地域に`use-ecoegg`フラグを設定してMOB変換の可否を制御

```
/rg flag <地域名> use-ecoegg allow|deny
```

## トラブルシューティング

### よくある問題

**Q: 魔道書でMOBが変換されない**
A: 以下を確認してください：
- プレイヤーに適切な権限があるか
- WorldGuard地域でMOB変換が許可されているか
- 対象MOBが除外リストに含まれていないか
- 「卵化できないMOB」に当てはまっていないか

**Q: 卵を使ってもMOBが孵化しない**
A: 以下を確認してください：
- WorldGuardの`mob-spawning`や`deny-spawn`などで、MOBの出現が禁止されていないか（卵は消費しません）
- `plugins/EcoEgg`フォルダに、卵のファイルが残っているか

**Q: 設定が反映されない**
A: `/ece reload`コマンドで設定を再読み込みしてください

## 開発情報

- **バージョン**: 1.14
- **作者**: ecolight
- **ライセンス**: GNU Lesser General Public License v3.0
- **依存関係**: EcoFramework 0.30
- **対応API**: Spigot API 26.3
- **ビルド**: JDK 25とMavenを使用（`mvn package`）
- **動作検証**: [tools/egg-probe](tools/egg-probe/README.md)を参照

## ライセンス

このプロジェクトは[GNU Lesser General Public License v3.0](LICENSE)の下で配布されています。

## 貢献

バグ報告や機能提案は、GitHubのIssuesで受け付けています。プルリクエストも歓迎します。

## リンク

- [EcoFramework](https://github.com/ecolight15/EcoFramework) - 必須依存関係
- [WorldGuard](https://dev.bukkit.org/projects/worldguard) - オプション依存関係