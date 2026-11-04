# LiteTab

[English](README.md) | **日本語**

LiteTab は、タブリストのヘッダー／フッター表示と、グループごとのプレフィックス／サフィックスおよび優先度ソートだけに機能を絞った軽量な Paper プラグインです。多機能なタブリストプラグインの代替として使えます。

## 機能

- MiniMessage で自由に装飾できるタブリストのヘッダーとフッター
- 複数フレームを順番に切り替える簡単なアニメーション（更新のたびに 1 フレーム進みます）
- グループごとのプレフィックス、サフィックス、プレイヤー名の色
- スコアボードチームによる優先度ソート。数値が小さいほどタブリストの上に表示されます
- プレイヤー、サーバー、ワールド、Ping、TPS、グループの組み込みプレースホルダー
- PlaceholderAPI との任意連携。設定した文字列内で PlaceholderAPI のプレースホルダーを使えます
- MiniMessage とレガシーカラーコード（`&` と `§`、`&#RRGGBB` を含む）の両方に対応
- サーバーを再起動せずに設定を反映できる `/litetab reload`

## 軽量である理由

- NMS、パケット操作、リフレクションを使わず、Paper API だけで動作します
- Paper 以外に必須の実行時依存はありません。PlaceholderAPI は任意です
- 繰り返し実行する同期タスクは 1 つだけで、オンラインプレイヤーがいない間は何もしません
- プレイヤーごとに最後に送ったヘッダー、フッター、チームの値をキャッシュし、変更があったときだけ API を呼びます
- 設定の読み込み時に一度だけ解析し、レガシーコードも事前に変換します
- ヘッダーとフッターは `sendPlayerListHeaderAndFooter` で送るため、専用のスコアボード目標やダミー行を必要としません

## 動作環境

- サーバー: Paper 1.21.4 以降
- Java: 21 以降
- 任意: PlaceholderAPI 2.11.6 以降

## インストール

1. `litetab-1.0.0.jar` をサーバーの `plugins/` ディレクトリに入れます。
2. サーバーを起動または再起動します。
3. 必要に応じて `plugins/LiteTab/config.yml` を編集し、`/litetab reload` を実行します。

## コマンド

| コマンド | 説明 | 権限 |
|---|---|---|
| `/litetab reload` | `config.yml` を読み直し、全プレイヤーに再適用します | `litetab.reload` |

## 権限

| 権限 | 説明 | 既定値 |
|---|---|---|
| `litetab.reload` | `/litetab reload` を許可します | OP |
| `litetab.group.<name>` | プレイヤーを設定済みグループ `<name>` に割り当てます | 未宣言 |

`litetab.group.*` は `plugin.yml` に意図的に宣言していません。必要なノードを LuckPerms などの権限プラグインで個別に付与してください。

```text
lp group admin permission set litetab.group.admin true
```

グループは、そのノードがプレイヤーに**明示的に付与されている**場合だけ選択されます（`isPermissionSet` と `hasPermission` の両方が真である必要があります）。そのため、サーバーの OP だからといってすべてのグループに自動で一致することはありません。どのグループにも一致しないプレイヤーは `default` グループとして扱われます。

## 設定 (`plugins/LiteTab/config.yml`)

```yaml
# Refresh interval in ticks (20 = 1 second). Header/footer animation advances one frame per refresh.
update-interval-ticks: 20

header-footer:
  enabled: true
  # Each frame is a list of lines. With several frames, they cycle as an animation.
  header:
    - - "<gradient:#5ee7df:#b490ca><bold>LiteTab Server</bold></gradient>"
      - "<gray>Online: <white>%online%</white>/<white>%max%</white>"
    - - "<gradient:#b490ca:#5ee7df><bold>LiteTab Server</bold></gradient>"
      - "<gray>Online: <white>%online%</white>/<white>%max%</white>"
  footer:
    - - "<gray>Ping: <white>%ping%ms</white>  TPS: <white>%tps%</white>"

prefixes:
  enabled: true
  # A player belongs to the group with the lowest priority among the groups whose
  # permission litetab.group.<name> is explicitly granted. Fallback: default.
  # Lower priority = higher in the tab list.
  groups:
    admin:
      priority: 10
      prefix: "<red><bold>ADMIN</bold></red> "
      suffix: ""
      name-color: red
    default:
      priority: 1000
      prefix: "<gray>"
      suffix: ""
      name-color: gray
```

### ヘッダーとフッター

`header-footer.header` と `header-footer.footer` はフレームのリストです。1 つのフレームは行のリストで、送信時に改行で連結されます。フレームが複数ある場合は更新のたびに 1 フレーム進むため、`update-interval-ticks` がアニメーションの速度にもなります。

`header-footer.enabled: false` にすると、プレフィックスには影響せず、ヘッダーとフッターだけを無効にできます。

### プレフィックスとソート

グループは `prefixes.groups.<name>` に定義します。

- `priority`: 数値が小さいほどタブリストの上に表示されます。チーム名では優先度を 4 桁にゼロ埋めするため、0〜9999 の範囲を推奨します。
- `prefix` と `suffix`: タブリストおよびプレイヤー名の上に表示される、MiniMessage またはレガシーコードのテキストです。
- `name-color`: `red`、`gold`、`aqua`、`gray` などの `NamedTextColor` 名を指定します。ここでは 16 進カラーは使えません。無効な値は読み込み時に警告を出して `white` になります。

`default` という名前のグループが設定されていない場合は、優先度 `1000` の空の組み込みデフォルトグループが使われます。

### 色とテキスト

設定した文字列では MiniMessage のタグ（`<gradient:...>` など）とレガシーコードの両方を使えます。

- `&0`〜`&9`、`&a`〜`&f`: 色
- `&k`〜`&o`: 装飾
- `&r`: リセット
- `&#RRGGBB`: 16 進カラー
- `&` の代わりに `§` も使用できます

## プレースホルダー

組み込みプレースホルダーは、テキストを解析する前に置き換えられます。

| プレースホルダー | 値 |
|---|---|
| `%player%` | プレイヤー名 |
| `%displayname%` | 表示名（プレーンテキスト） |
| `%online%` | オンラインプレイヤー数 |
| `%max%` | 最大プレイヤー数 |
| `%ping%` | プレイヤーの Ping（ミリ秒） |
| `%world%` | プレイヤーがいるワールド名 |
| `%tps%` | サーバー TPS[0]。小数 1 桁、最大 20.0 |
| `%group%` | 解決されたグループ名 |

PlaceholderAPI がインストールされ有効な場合は、組み込みプレースホルダーの置き換え後に `PlaceholderAPI.setPlaceholders(player, text)` を実行します。PlaceholderAPI が返したレガシーコードも変換されます。

## 制限事項

- プレフィックス／サフィックスのソートには**メインスコアボード**を使います。別のプラグインがプレイヤーごとに専用スコアボードを割り当てている場合（サイドバープラグインなど）、そのプレイヤーにはチームのプレフィックスや独自ソートが表示されないことがあります。ヘッダーとフッターは各プレイヤーへ直接送信するため、通常はそのまま動作します。
- チーム名は `lt` + 4 桁の優先度 + `_` + プレイヤー名で構成されます。0〜9999 の範囲外でも動作しますが、意図した順序にならない場合があります。
- `name-color` に指定できるのは `NamedTextColor` の名前だけです。独自の色が必要な場合は `prefix` 内で MiniMessage の 16 進カラーを使ってください。

## ソースからビルド

```bash
mvn -B clean verify
```

プラグインの jar は `target/litetab-1.0.0.jar` に出力されます。単体テストは Minecraft サーバーなしで実行できます。Java 21 が必要です。

## ライセンス

MIT。詳細は [LICENSE](LICENSE) を参照してください。
