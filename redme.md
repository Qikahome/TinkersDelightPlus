# 甜蜜史莱姆岛（设计文档 & 进度跟踪）

> 原版设定：就和大地史莱姆岛一样，甜蜜史莱姆岛是一座海岛，由甜蜜史莱姆草方块、甜蜜史莱姆泥土组成，中间有个甜蜜黏液湖，湖边和湖下堆积着凝固甜蜜黏液块，陆地上蔓生着甘草、糖心蕨和光之糖果树。甜蜜史莱姆会在湖中生成。

## 方块

- [x] **甜蜜史莱姆泥土**：品红色版本的史莱姆泥土
  - [x] 高温烧炼制成甜蜜黏液结晶糖（与 TCon 一致，官方只烧泥土不烧草方块）
- [x] **甜蜜史莱姆草方块**：品红色版本的史莱姆泥土，上面覆盖品红色版本的草（11 个变种：earth/sky/ichor/ender/blood 官方草顶 × sweet 泥土 + sweet 顶 × vanilla/earth/sky/ichor/ender 官方泥土 + sweet×sweet）
  - [x] 模型体系按 `<foliage>_<dirt>_slime_grass` 命名：官方草顶×sweet 泥 → `block/slime/dirt/sweet/grass`（或 nylium）；sweet 顶×官方泥 → `block/slime/dirt/{dirt}/sweet_grass`；sweet×sweet → `block/slime/dirt/sweet/sweet_grass`
  - [x] 品红草顶纹理 `sweet_grass_top.png`（由原版灰度 top 按颜色映射生成）+ `sweet_grass_overlay.png`（从 sweet_grass.png 抠出），去染色（tint 移除后显示原色）
- [x] **甘草**：品红色的黏液高草
  - [x] 可以做蛋糕（蛋糕配方）
- [x] **糖心蕨**：品红色的黏液蕨（含盆栽）
  - [ ] 可以做工具附件（绑定结、弓弦）
  - [ ] 糖心特性：提高每级 5% 对攻击造成负面效果的怪物的伤害
- [x] **糖心木**（lightcandy）：树皮淡紫色、树心品红色，木制品纹理很像樱花木（原木/去皮原木/木/去皮木/木板/楼梯/台阶/栅栏/栅栏门/门/活板门/压力板/按钮/告示牌/悬挂式告示牌）
- [x] **糖晶叶**：树叶粉色、花黄色的树叶，拥有其他树叶的一切特性（方块/标签/模型/着色/翻译已完成，纹理已替换为 lightcandy 树叶纹理 `block/wood/lightcandy/leaves` 并去除染色）
- [x] **光之糖果**：黄色星星状的糖果，可以吃（吃得很快，如同干海带），回复 4 点饥饿值和 0.4 点饱和度（物品/纹理/模型/树叶掉落已完成）
- [x] **糖心蛋糕**：甜蜜黏液版的蛋糕（品红色），可使用 7 次，每次回复 8 点饥饿值、0.5 点饱和度、1 分钟甜蜜效果
  - [x] 方块模型（bites 0-6 blockstate）+ 物品模型（独立 2D 图标）：贴图从 TCon earth 蛋糕按亮度映射转色（`scripts/recolor_cake.py`）
  - [x] 蛋糕片（sweet_cake_slice）与切蛋糕（右键切一刀掉 1 片，7 片合成蛋糕），详见「黏液蛋糕切片」节
- [x] **糖心瓜**（粉色西瓜）：在原版西瓜（2 饥饿/1.2 饱和）基础上 +1 饥饿、+0.1 饱和（合计 3 饥饿/1.3 饱和）
  - [x] **甜蜜之愈**（`SweetCureEffect` 瞬发 MobEffect `sweet_cure` + `InstantenousFoodItem`）：吃下瞬间抵消一级 debuff（食物进食只 `addEffect` 不触发瞬发，故在 `finishUsingItem` 主动调一次 `applyInstantenousEffect`）
  - [x] 方块 `sweet_melon`（匿名 MelonBlock 子类，覆写 getStem/getAttachedStem 指向本模组藤，原版硬编码指向 MELON_STEM）
  - [x] 藤 `sweet_melon_stem` + `attached_sweet_melon_stem`（原版 StemBlock/AttachedStemBlock，复用原版藤模型）
  - [x] 种子 `sweet_melon_seeds`（ItemNameBlockItem 种藤）
  - [x] 掉落与原版一致：瓜块精准采集掉自身、否则掉 3-7 片 + 时运；藤按年龄掉种子
  - [x] 配方/掉落：9 片合成瓜块、1 片合成种子；`mineable/axe` 标签
  - [x] 贴图：block/sweet_melon_{top,side}、item/sweet_melon_{slice,seeds}
- [x] **甜蜜黏液结晶糖**：品红色的史莱姆水晶（方块/物品/纹理/模型/掉落已完成）
  - [x] 可以吃（回复 7 点饱食度和 0.3 饱和度，获得 20 秒甜蜜 buff）
  - [x] 在强化调配台可取代紫水晶/大地黏晶/碧空黏晶进行无槽位强化／防御强化／升级强化：datagen 生成 6 条 `enchantment_converting` 配方（slotless/defense/upgrades × 书/工具，TinkersDelightPlusRecipeProvider），主料换甜蜜黏液结晶糖，upgrade 加青金石×3、defense 加金锭，predicate 照官方
  - [x] 可合成结晶糖块（4 合成 1，与 TCon 一致）
- [x] **甜蜜黏液结晶糖块**：品红色的史莱姆水晶块（方块/模型/掉落已完成）
  - [x] 可代替均衡（防御）和均衡（升级）中的大地黏晶块、碧空黏晶块进行强化：datagen 生成 `rebalanced_sweet_defense/upgrades`（结晶糖块×2 + 钴/玫瑰金粒×2 + 末地水晶，result 复用 tconstruct:rebalanced）

- [x] **甜蜜黏液根**（Sweet Slime Roots）：品红色版本的黏液根。复用 TCon `SlimeDirtBlock`（可承载黏液植物），六面柱 cubeColumn 模型，贴图由 TCon `slimy_roots` 亮度映射染甜蜜粉（`scripts/recolor_roots.py`）
  - [x] 配方：盆浇甜蜜黏液（1000mb）于 `tconstruct:enderbark_roots`（素体消耗）→ 甜蜜黏液根（与 TCon slimeCasting roots 同构）
  - [x] 标签：`mineable/shovel` + `needs_diamond_tool` + `slimy_soil/sweet`；并并入 `#tconstruct:enderbark/roots`（TCon 末影树 can_grow_through 生效）
  - [x] 与末影树互操作：`MixinExtraRootVariantPlacer` 拦截 `ExtraRootVariantPlacer.placeRoot`——末影树根长到 `sweet_congealed_slime`/`sweet_slime_roots` 时原位替换为甜蜜黏液根（模拟 TCon 黏液根变体，避免被换成普通 enderbark roots）

## 黏液蛋糕切片（用刀切 TCon 黏液蛋糕）

- [x] **用刀切 TCon 黏液蛋糕**（sky/earth/ender/ichor/magma）掉 TinkersDelight 蛋糕片，外加自己的 sweet_cake：
  - [x] 右键切一刀：`SlimeCakeSliceEvents`（FORGE `PlayerInteractEvent.RightClickBlock`，服务端）判 `ItemUtils.isKnife` → BITES+1（最后一刀移除方块）→ 掉 1 片 + 切片音效
  - [x] 左键破坏：`SlimeCakeSlicingModifier`（GLM，datagen 生成 `loot_modifiers/slime_cake_slicing.json`）按剩余 bites 掉 (7-bites) 片，条件 FD `tools/knives` tag
  - [x] 映射表 `SlimeCakeSlices`：TCon 5 蛋糕 → `tinkers_delight:*` 片；`sweet_cake` → 自己的片
  - [x] **自注册蛋糕片**：`blood_cake_slice`（再生 3×50，对齐 TCon BLOOD_CAKE；TinkersDelight 未注册血片）+ `sweet_cake_slice`（8 饥饿/0.5 饱和，60s 甜蜜）
  - [x] TinkersDelight 5 片食物属性修正：经 AT 暴露 `Item.food`，效果时长对齐 TCon 蛋糕（30s / 饱和 0.2-0.4）
  - [x] 配方：切菜板 7 片 ↔ 合成回蛋糕（`cutting/*` + `cake_from_slices/*`，含 blood/sweet）
  - [x] 贴图换色脚本 `scripts/recolor_cake.py`：血片 = 原版蛋糕→血蛋糕映射表（18 条 RGB，查表+距离加权插值）；甜蜜系列 = TCon earth 蛋糕按亮度映射（避开 earth 绿阴影残留）

## 黏液（流体）体系

- [x] **甜蜜黏液**：品红色版本的史莱姆黏液（流体/桶/瓶/粒子/流动已完成）
  - [x] 流体温度 350（对齐 earth slime），熔化/浇注配方数值有效
  - [x] 流体 tag：不挂 `forge:slime`，走本地 tag `tinkers_delight_plus:sweet_slime`（still+flowing），并加入 `tconstruct:slime`（与 TCon sky slime 同构；datagen 由 `TinkersDelightPlusFluidTagProvider` 生成）
  - [x] 桶装版本：普通右键饮用（不看饥饿，恢复 15 点饱食度和 0.8 点饱和度，获得半分钟甜蜜 buff），潜行右键放置流体
  - [x] 瓶装版本：食用时间正常但回复量较小（5 点饱食度和 0.25 点饱和度），获得 15 秒甜蜜 buff
  - [x] 浸入流体效果：回复击中目标的实体 15 秒甜蜜 buff
  - [x] 甜蜜版本黏液系列配方（与 TCon 各黏液类型配方集一致）：
    - 合成/分解：4 球→凝固块、9 球→黏液块、凝固块/黏液块反向分解成球
    - 烧炼：泥土→结晶糖、结晶糖→黏液球
    - 浇注：盆浇凝固块/黏液块、台浇球/玻璃瓶装瓶、泥土+黏液(SLIMEBALL×2)→甜蜜黏液泥土
    - 熔炼：结晶糖系（糖/糖块/各尺寸芽）+ 黏液球/凝固块/黏液块→甜蜜黏液流体
- [x] **甜蜜黏液球**：挖掘凝固甜蜜黏液块和烧炼甜蜜黏液结晶糖获得，不能食用（太甜太黏牙），拥有其他黏液球的所有特性
- [x] **凝固甜蜜黏液块**：由 4 个甜蜜黏液球合成或浇注盆浇注获得，拥有凝固黏液的所有特性
- [x] **甜蜜黏液块**：由 9 个甜蜜黏液球合成或浇注盆浇凝固黏液块获得，特性：与周边普通方块不相黏，与周边蜂蜜和其它黏液块（`#tconstruct:slime_block`，含自身）相黏
  - [x] 黏逻辑经 tag 实现：把自身并入 `tconstruct:slime_block`（由 datagen 的 `TinkersDelightPlusBlockTagProvider` 生成，见下方说明）
  - [x] 模型用 `minecraft:translucent` 渲染（半透明黏液块）
- [x] **流体饮用/泼洒效果**（TCon `fluid_effects` 数据，全局加载，见 `data/tinkers_delight_plus/tinkering/fluid_effects/`）：
  - [x] `sweet_slime`：喝 = 瓶装的 1/5（饥饿 1 / 饱和 0.25 / 甜蜜 3s，50mb），不给泼
  - [x] `tinkers_delight:syrup`：泼 = scaling 分级（1.0 掉棉花糖 → 4.0 放棉花糖块 → 9.0 放装箱棉花糖）；喝 = 等效吃棉花糖
- [x] **td 糖浆全局重注册**（`MixinModFluids` 拦截 td `ModFluids#register`）：只对 `syrup` 走我们的注册链改属性（粘度/密度/温度/燃烧参数见文件「定制区」），其余流体透传不变
  - [x] 方案权衡：td 流体无自定义类，属性寄居 Forge `FluidType` 与 TCon `BurningLiquidBlock`；用拦截注册而非改实例/覆盖注册表，避免引用漂移

## Buff / 材料

- [x] **甜蜜 buff**：清除和免疫饥饿、反胃、缓慢 buff（`SweetEffect` 每 tick 移除目标身上的这三个效果，经流体方块/桶/瓶施加）
  - [x] 图标 `textures/mob_effect/sweet.png`（甜蜜黏液结晶糖纹理 1:1 居中 + 透明边框，18x18）
- [x] **甜心皮**（新材料 sweetskin，参考 TCon slimeskin）：tier2/绑定类/**craftable=false**（无独立物品）；辅料位 锁甲 MAILLE / 修复包 REPAIR_KIT；获取 = 材料级复合「皮革材料 + 250mb 甜蜜黏液 → 甜心皮」（`tools/materials/sweetskin/composite/sweet`）；渲染甜蜜粉 + cloth fallback
  - [x] 甜心特性：与糖心蕨共用 `sweet_hearted`（见糖心蕨节，含护甲减伤段；材料特性各自 1 级生效）
- [x] **厨锅**（cooking_pot）：工具 = 头盔挂件（MultilayerArmorItem，head attach），部件 = 锅身 pot_body（HELMET 镶板），铸模 = pot_body_cast（金/沙/红沙）
  - [x] 方块 cooking_pot（registerNoItem，无 BlockItem）继承 FD CookingPotBlock；BE 继承 FD CookingPotBlockEntity 并实现 tconlib `PlacedToolBlock.IToolBlockEntity`（`getUpdateTag` 补工具栈，三材料 `getModelData`）
  - [x] 放置：CookingPotModifierModule 挂 tconlib ToolPlacingModifierHook，右键放置成厨锅方块
  - [x] 数据：工具持久 NBT 存菜（key `cooking_pot_inventory`，writeMeal/loadMeal/getMealFromTool）；BE `load`/`saveAdditional` 持久化工具栈（`"tool"` key）
  - [x] 配方/布局：组装配方 `tools/building/cooking_pot` + 工匠站布局（锅身/柄/顶一列）；item tags（modifiable/multipart/盔甲头盔/铸模等）
  - [x] 渲染：`material_block` TOOL 模式三材料上色 + 盔甲模型手写（qikas_tconlib:item_model）+ 物品栏份数条（etstlib CustomBar，剩余份数，铁灰）+ tooltip 菜品组件（tconlib ImageTooltipModifierHook → FD CookingPotTooltip）
  - [x] modifier 数据/翻译（Cooking Pot / 厨锅）/颜色（铁灰 `#A9A9A9`，mantle/colors.json）
  - [x] 烹饪逻辑（原料→菜）与放置后放进/取出交互已实现并测试
  - [x] 依赖：新增 etstlib（lib/etstlib-3.0.0-beta.20.jar），tconlib 已加 ImageTooltipModifierHook（重构建后复制）

## 数据生成（datagen）

- [x] **tag 全面 datagen 化**：本模组全部方块/物品 tag 改由代码生成，手写 JSON 已删除（输出到 `src/generated/resources`）
  - `TinkersDelightPlusBlockTagProvider`：原版（dirt/mineable/shovel/木质类/可替换/剑有效/花盆）、TCon（slime_block/slimy_grass·nylium/slimy_soil/slimy_logs/slimy_planks/slimy_leaves/slimy_saplings）、本 mod（lightcandy_logs/slimy_grass·sweet/slimy_soil·sweet）
  - `TinkersDelightPlusItemTagProvider`：`forge:slimeballs` + 光之糖果木物品 tag（从方块 tag copy）
  - `TinkersDelightPlusFluidTagProvider`：甜蜜黏液流体 tag（本地 `sweet_slime` + `tconstruct:slime`）
  - `TinkersDelightPlusEntityTypeTagProvider`：实体 tag（`forge:slimes` + `minecraft:frog_food`）
  - `TinkersDelightPlusLootModifierProvider`：GLM datagen，生成 `data/<ns>/loot_modifiers/slime_cake_slicing.json` + `data/forge/loot_modifiers/global_loot_modifiers.json`
  - 以后新增方块只需改 provider，跑 `gradlew runData` 即可，勿再手写 tag JSON

## 世界生成

- [x] **岛屿结构管线**（自持 TCon 方案，非 datagen）：
  - NBT 模板 `data/tinkers_delight_plus/structures/islands/{sweet,honey,candy}/`（+ 用 td 原版旧名的 candy 云朵）；标记：TCon 标准 `slime_tree/slime_tall_grass/slime_vine` + 自定义 `tinkers_delight_plus:sweet_melon`
  - 移植并自持 `worldgen/islands/`：`IslandPlacement`(SEA/SKY)、`IslandStructure`、`IslandPiece`（去 lombok），`Registry` 注册 `tinkers_delight_plus:island` StructureType/StructurePiece
  - `IslandPiece.makeSettings` 挂 `BlockIgnoreProcessor.AIR`：模板空气格不落地 → SEA 岛周围海水保留（对齐 TCon 旧 NBT 只存非空方块的效果）
  - grasses 里的非 BushBlock（甜瓜/蘑菇）直接放置（自持 piece 覆写逻辑）
- [x] **甜蜜史莱姆岛**（SEA 海面岛）：模板 `sweet/{0x1x0,2x2x4,8x1x11,11x1x11}`；树 `sweet_slime_tree`、草 甘草7/蕨1/瓜1；结构集 `overworld_sweet_island`（30/9/**freq 0.25**，减半）；群系 `#islands/sweet`(=海洋)
- [x] **蜂蜜岛**（并入 sweet 海池，与 sweet 相同规则/位置）：模板 `honey/{0x1x0,2x2x4}`；树 `honey_slime_tree`（**beehive 概率 1.0 强制蜂巢**）；草 甘草7/蕨1/瓜1；池内权重 sweet1:honey1
- [x] **棉花糖云岛**（SKY 天空，注册到我们命名空间）：模板 `candy/{1,2}`（旧 0x0x0/0x1x0/2x2x4 已删）；树 `sweet_slime_tree`、草 甘草7/蕨1/棉花糖蘑菇7/瓜1；结构集 `overworld_cotton_candy_cloud`（35/4/0.5，独立天空池，原 honey 移出）
- [x] **树地物**：
  - `sweet_slime_tree`：落点需 `SLIMY_SOIL`；生长后地面不换土（对齐 TCon `setDirtAt`：非 `minecraft:dirt` 原样保留，字面照抄）
  - `honey_slime_tree`：在甜树上加 `minecraft:beehive` 装饰器（概率 1.0）
- [x] **史莱姆自然刷**（`forge:add_spawns` biome modifier + 地面 tag + TCon `SlimePlacementPredicate`）：
  - 甜蜜：全主世界 weight100，落点需 `#sweet_slime_spawn`（甜蜜土壤系）；岛上另走结构 `spawn_overrides`
  - 蜂蜜：繁花森林+樱花林+草甸+向日葵平原 weight5，落点 `#honey_slime_spawn`（**含草方块**，草丛也能刷）
  - 棉花糖怪：主世界 weight100，落点 `#cotton_candy_spawn`（棉花糖方块/蘑菇/箱 + sweet 土壤）
- [x] **甜蜜史莱姆**（实体/刷怪蛋/渲染/掉落已完成，贴图由 TCon sky_slime 亮度映射换色 `scripts/recolor_slime.py`）
  - [x] 免疫 debuff（负面效果）：覆写 `canBeAffected` 拒绝 HARMFUL 效果（原版 Spider 免毒同款写法，效果在写入前被拒）
  - [x] 金属变种（15%，isMetal NBT）：light candy 贴图 `light_candy_slime.png`，掉落光之糖果
  - [x] 弹跳粒子：碎裂的甜蜜黏液球；掉落：甜蜜黏液球（0-2 + 抢夺，青蛙固定 1 个）
  - [x] 湖中生成：现为岛上 `spawn_overrides` + 落点 tag 生成（含湖岸）；真正"流体里"生成未做（视为完成）
- [x] **蜂蜜史莱姆**：免疫中毒，攻击有 5% 概率使目标中毒并即死（记录于 08-12 22:50）
  - [x] 中毒免疫：覆写 `canBeAffected` 只拒中毒（原版蜘蛛写法）
  - [x] 施毒+即死：放在 `doEnchantDamageEffects`（原版 Slime 只在攻击命中时调用它，创造玩家免伤不触发）——中毒 I 10s/困难 18s，同原版蜜蜂参数
  - [x] 手持空玻璃瓶右键：模拟满蜂蜜蜂巢（`BeehiveBlock.use` + `ForgeHooks.onRightClickBlock` 兼容其他模组）获得蜂蜜瓶，缩小一档，size 1 时直接 `discard()` 消失
  - [x] 掉落物为蜜脾；金属变种（15%）：pig iron 贴图 `pig_iron_slime.png`，掉落生铁碎片
  - [x] 弹跳粒子：碎裂的蜂蜜黏液球（隐藏物品 `honey_slime_ball`，无配方、不进创造页）
- [x] **棉花糖怪** 以岩浆怪的模型为原型（继承 TCon Terracube，方块造型）
  - [x] 弹跳粒子：碎裂的 Tinkers' Delight 棉花糖；掉落：棉花糖（0-2 + 抢夺，青蛙 1 个）
  - [x] 免疫debuff（覆写 `canBeAffected` 拒绝 HARMFUL，同甜蜜史莱姆）
- [x] **光之糖果树**：黏液版本的樱花树，由糖心木和糖晶叶构成（树形配置/自定义地物与黏液落点检查/树苗生长已完成）
  - [x] 打碎树叶掉落光之糖果或光之糖果树苗
  - [x] 站在树下树叶会有糖心黏液粒子向下滴落
  - [x] 掉落粒子 `sweet_slime_leaves`：继承原版 `CherryParticle`（物理 100% 一致），12 帧 3×3 甜蜜花瓣贴图（由 lightcandy 树叶色系制作）；`ExtendedSlimeLeavesBlock.animateTick` 已切换
- [x] **蜂蜜版变种**：作为 SEA 岛并入 sweet 池实现（海面蜂蜜岛 + 强制蜂巢树）；原设想"蜂蜜湖替换甜蜜湖/湖岸蜂蜜块"未按岛屿形态做
- [x] **棉花糖版变种**：以 SKY 云岛 + 蘑菇实现（原"云托空岛"等效）；生成位置/结构沿用原 candy 群系

## 实体附加（配方 / 标签）

- [x] **实体熔炼**（熔炼炉熔化三只新史莱姆，伤害 2、产出 25mb，同 TCon 各史莱姆）：
  - 甜蜜史莱姆 → 甜蜜黏液；蜂蜜史莱姆 → 蜂蜜（`forge:honey`，同蜜蜂）；棉花糖怪 → Tinkers' Delight 糖浆
- [x] **肢解**（severing，5% 基础 + 1%/级抢夺）：甜蜜史莱姆 → 甜蜜黏液球；蜂蜜史莱姆 → 蜜脾；棉花糖怪 → Tinkers' Delight 棉花糖
- [x] **实体标签**：三只加入 `forge:slimes` 与 `minecraft:frog_food`（青蛙会吃，同 TCon sky/ender/terracube）
- [x] **生铁碎片**（`pig_iron_shard`）：金属蜂蜜史莱姆掉落物；熔炉 50t/高炉 25t → 生铁粒（同 TCon 钢碎片）；也可熔炼炉直接熔化 → 熔融生铁 10mb
