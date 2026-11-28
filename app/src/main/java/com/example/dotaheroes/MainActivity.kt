package com.example.dotaheroes

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

private val Context.dataStore by preferencesDataStore("clicker_save")
private val SAVE_KEY = stringPreferencesKey("state")

enum class Rarity(val title: String, val weight: Double, val color: Color, val upgradeCost: Long, val upgradeGain: Int) {
    COMMON("Обычный",70.0,Color(0xFF9AA4B2),5000,1),
    RARE("Редкий",40.0,Color(0xFF39A8FF),5000,1),
    MYTHIC("Эпический",10.0,Color(0xFFB36BFF),5000,1),
    LEGENDARY("Легендарный",1.0,Color(0xFFFF9E32),20000,5),
    ARCANA("Ультраредкий • Аркана",0.5,Color(0xFFFF4E72),20000,10)
}
data class Hero(val name:String, val rarity:Rarity, val model:Int)
data class Zone(val name:String, val cost:Long, val hp:Int, val monster:String, val tint:Color, val reward:Long)

private val zones = listOf(
    Zone("Тренировочная поляна",0,100,"Манекен-голем",Color(0xFF71836B),50),
    Zone("Забытый лес",5000,300,"Лесной голем",Color(0xFF6D9A56),300),
    Zone("Пепельные пустоши",10000,700,"Пепельный зверь",Color(0xFFB86A42),700),
    Zone("Разлом теней",25000,1000,"Теневой демон",Color(0xFF8056B7),1200),
    Zone("Трон древних",50000,2000,"Древний страж",Color(0xFFD1A64B),2500)
)

private val heroes = listOf(
    Hero("Shadow Fiend",Rarity.LEGENDARY,1), Hero("Invoker",Rarity.LEGENDARY,2),
    Hero("Storm Spirit",Rarity.LEGENDARY,3), Hero("Earthshaker",Rarity.LEGENDARY,4),
    Hero("Ember Spirit",Rarity.LEGENDARY,5), Hero("Queen of Pain",Rarity.LEGENDARY,6), Hero("Kez",Rarity.LEGENDARY,7),
    Hero("Tinker",Rarity.LEGENDARY,8),
    Hero("Beastmaster",Rarity.MYTHIC,9), Hero("Largo",Rarity.MYTHIC,10), Hero("Zeus",Rarity.MYTHIC,11),
    Hero("Primal Beast",Rarity.MYTHIC,12), Hero("Chaos Knight",Rarity.MYTHIC,13), Hero("Elder Titan",Rarity.MYTHIC,14), Hero("Muerta",Rarity.MYTHIC,15),
    Hero("Lion",Rarity.RARE,16), Hero("Night Stalker",Rarity.RARE,17), Hero("Earth Spirit",Rarity.RARE,18),
    Hero("Lina",Rarity.RARE,19), Hero("Viper",Rarity.RARE,20), Hero("Sniper",Rarity.RARE,21),
    Hero("Razor",Rarity.RARE,22), Hero("Void Spirit",Rarity.RARE,23),
    Hero("Lina • Fiery Soul of the Slayer",Rarity.ARCANA,19),
    Hero("Legion Commander • Blades of Voth Domosh",Rarity.ARCANA,24),
    Hero("Terrorblade • Fractal Horns of Inner Abysm",Rarity.ARCANA,25),
    Hero("Techies • Swine of the Sunken Galley",Rarity.ARCANA,26),
    Hero("Shadow Fiend • Demon Eater",Rarity.ARCANA,1),
    Hero("Phantom Assassin • Manifold Paradox",Rarity.ARCANA,27),
    Hero("Crystal Maiden • Frost Avalanche",Rarity.ARCANA,28),
    Hero("Zeus • Tempest Helm of the Thundergod",Rarity.ARCANA,11),
    Hero("Monkey King • Great Sage's Reckoning",Rarity.ARCANA,29),
    Hero("Juggernaut • Bladeform Legacy",Rarity.ARCANA,30),
    Hero("Io • Benevolent Companion",Rarity.ARCANA,31),
    Hero("Pudge • Feast of Abscession",Rarity.ARCANA,32),
    Hero("Rubick • The Magus Cypher",Rarity.ARCANA,33),
    Hero("Earthshaker • Planetfall",Rarity.ARCANA,4),
    Hero("Ogre Magi • Flockheart's Gamble",Rarity.ARCANA,34),
    Hero("Wraith King • The One True King",Rarity.ARCANA,35),
    Hero("Queen of Pain • The Eminence of Ristul",Rarity.ARCANA,6),
    Hero("Windranger • Compass of the Rising Gale",Rarity.ARCANA,36),
    Hero("Spectre • Phantom Advent",Rarity.ARCANA,37),
    Hero("Drow Ranger • Dread Retribution",Rarity.ARCANA,38),
    Hero("Faceless Void • Claszian Apostasy",Rarity.ARCANA,39),
    Hero("Razor • Voidstorm Asylum",Rarity.ARCANA,22),
    Hero("Skywrath Mage • The Devotions of Dragonus",Rarity.ARCANA,40),
    Hero("Vengeful Spirit • The Resurrection of Shen",Rarity.ARCANA,41),
    Hero("Tidehunter • Maw of the Megalodon",Rarity.ARCANA,42)
) + listOf(
    "Abaddon","Alchemist","Ancient Apparition","Anti-Mage","Arc Warden","Axe","Bane","Batrider",
    "Bloodseeker","Bounty Hunter","Brewmaster","Bristleback","Broodmother","Centaur Warrunner",
    "Clinkz","Clockwerk","Dark Seer","Dark Willow","Dawnbreaker","Dazzle","Death Prophet",
    "Disruptor","Doom","Dragon Knight","Enchantress","Enigma","Grimstroke","Gyrocopter",
    "Hoodwink","Huskar","Jakiro","Keeper of the Light","Kunkka","Leshrac","Lich","Lifestealer",
    "Luna","Lycan","Magnus","Marci","Mars","Medusa","Meepo","Mirana","Morphling","Naga Siren",
    "Nature's Prophet","Necrophos","Oracle","Outworld Destroyer","Pangolier","Phantom Lancer",
    "Phoenix","Silencer","Puck","Pugna","Riki","Ringmaster","Sand King","Shadow Demon",
    "Shadow Shaman","Shredder","Slardar","Slark","Snapfire","Spectre","Spirit Breaker",
    "Sven","Templar Assassin","Tidehunter","Timbersaw","Tiny","Treant Protector",
    "Troll Warlord","Tusk","Underlord","Undying","Ursa","Warlock","Weaver","Windranger",
    "Winter Wyvern","Witch Doctor","Wraith King"
).mapIndexed { i, name -> Hero(name,Rarity.COMMON,100+i) }

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameScreen(onMusic = { enabled ->
            if (enabled) {
                if (player == null) player = MediaPlayer.create(this, R.raw.chiptune).apply { isLooping = true }
                player?.start()
            } else player?.pause()
        }) }
    }
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}

@Composable
fun GameScreen(onMusic:(Boolean)->Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var taps by remember { mutableIntStateOf(0) }
    var coins by remember { mutableLongStateOf(0L) }
    var level by remember { mutableIntStateOf(1) }
    var roster by remember { mutableStateOf(listOf<String>()) }
    var inventory by remember { mutableStateOf(mapOf<String,Int>()) }
    var upgrades by remember { mutableStateOf(mapOf<String,Int>()) }
    var unlockedZones by remember { mutableStateOf(setOf(0)) }
    var selectedZone by remember { mutableIntStateOf(0) }
    var monsterHp by remember { mutableIntStateOf(zones[0].hp) }
    var selectedHero by remember { mutableStateOf("") }
    var lastDrop by remember { mutableStateOf<Hero?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var music by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var purchasedSlots by remember { mutableIntStateOf(1) }
    var ultraFlash by remember { mutableIntStateOf(0) }
    val glow = rememberInfiniteTransition(label="ambient").animateFloat(0.94f,1.06f,
        infiniteRepeatable(tween(1100,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="monsterPulse")

    LaunchedEffect(Unit) {
        val raw = context.dataStore.data.first()[SAVE_KEY]
        if (raw != null) try {
            val j=JSONObject(raw)
            taps=j.optInt("taps"); coins=j.optLong("coins"); level=j.optInt("level",1)
            val inv=j.optJSONObject("inventory") ?: JSONObject()
            inventory=inv.keys().asSequence().associateWith { inv.optInt(it) }
            val up=j.optJSONObject("upgrades") ?: JSONObject()
            upgrades=up.keys().asSequence().associateWith { up.optInt(it) }
            val a=j.optJSONArray("roster") ?: JSONArray()
            roster=(0 until a.length()).map { a.getString(it) }
            val za=j.optJSONArray("zones") ?: JSONArray()
            if(za.length()>0) unlockedZones=(0 until za.length()).map { za.optInt(it) }.toSet()+0
            selectedZone=j.optInt("selectedZone",0).coerceIn(0,4)
            monsterHp=j.optInt("monsterHp",zones[selectedZone].hp).coerceAtLeast(1)
            purchasedSlots=j.optInt("purchasedSlots",1).coerceIn(1,5)
        } catch (_:Exception) {}
        loaded=true
    }
    LaunchedEffect(taps,coins,level,inventory,roster,upgrades,unlockedZones,selectedZone,monsterHp,purchasedSlots) {
        if (loaded) {
            val j=JSONObject().put("taps",taps).put("coins",coins).put("level",level)
                .put("selectedZone",selectedZone).put("monsterHp",monsterHp).put("purchasedSlots",purchasedSlots)
            fun obj(m:Map<String,Int>)=JSONObject().also { o->m.forEach{(k,v)->o.put(k,v)} }
            j.put("inventory",obj(inventory)).put("upgrades",obj(upgrades))
            j.put("roster",JSONArray().also { a->roster.forEach{a.put(it)} })
            j.put("zones",JSONArray().also { a->unlockedZones.sorted().forEach{a.put(it)} })
            context.dataStore.edit { it[SAVE_KEY]=j.toString() }
        }
    }

    val activeRoster = roster.filter { it.isNotBlank() }.take(purchasedSlots)
    val power = 1 + activeRoster.sumOf { n ->
        val h=heroes.firstOrNull { it.name==n }
        (upgrades[n] ?: 0) * (h?.rarity?.upgradeGain ?: 1)
    }
    val ownedCount = inventory.values.sum()
    val currentZone = zones[selectedZone]
    val rarityForSelected = heroes.firstOrNull { it.name==selectedHero }?.rarity
    val bg=Color(0xFF10131B)

    fun doClick() {
        taps += 1
        coins += power.toLong()
        monsterHp -= power
        if(monsterHp<=0) {
            coins += currentZone.reward
            monsterHp=currentZone.hp
        }
        level=1+taps/1000
        if(taps%100==0) {
            val total=Rarity.entries.sumOf { it.weight }
            val r=Random.nextDouble()*total
            var acc=0.0
            val rarity=Rarity.entries.first { acc+=it.weight; r<acc }
            val drop=heroes.filter { it.rarity==rarity }.random()
            inventory=inventory.toMutableMap().also { it[drop.name]=(it[drop.name]?:0)+1 }
            lastDrop=drop
            if(rarity==Rarity.ARCANA) ultraFlash++
            if(roster.size<5 && drop.name !in roster) roster=roster+drop.name
        }
    }
    fun buyZone(index:Int) {
        val z=zones[index]
        if(index !in unlockedZones && coins>=z.cost) {
            coins-=z.cost
            unlockedZones=unlockedZones+index
        }
        if(index in unlockedZones) { selectedZone=index; monsterHp=z.hp }
    }
    // Slot ownership is separate from the heroes in the party; five slots are progressively purchased.
    val party = roster.filter { it.isNotBlank() }.take(purchasedSlots)
    val clickPower = 1 + party.sumOf { n ->
        val h=heroes.firstOrNull { it.name==n }
        (upgrades[n] ?: 0) * (h?.rarity?.upgradeGain ?: 1)
    }
    fun purchaseNextSlot() {
        val requiredLevel=1+purchasedSlots*15
        if(purchasedSlots<5 && level>=requiredLevel && coins>=5000) {
            coins-=5000; purchasedSlots++
        }
    }

    MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFE0A64C),background=bg,surface=Color(0xFF252A35))) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF282B32),bg,Color(0xFF17131D))).verticalScroll(rememberScrollState()).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Column { Text("DOTA • REALMS",fontSize=22.sp,fontWeight=FontWeight.Black,color=Color(0xFFE8C58B)); Text("HEROES CLICKER",fontSize=10.sp,color=Color(0xFFB5A17E),letterSpacing=3.sp) }
                Row(verticalAlignment=Alignment.CenterVertically) { Text("♫",color=Color.White); Switch(music,{music=it;onMusic(it)}) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Stat("КЛИКИ",taps.toString()); Stat("МОНЕТЫ","🟡 $coins"); Stat("УРОВЕНЬ",level.toString())
            }
            Spacer(Modifier.height(12.dp))
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF282D36)),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("ПОЛЕ БОЯ • ${currentZone.name.uppercase()}",color=Color(0xFFE0B66D),fontSize=12.sp,fontWeight=FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().height(220.dp).padding(top=8.dp).background(Brush.verticalGradient(listOf(currentZone.tint.copy(alpha=.55f),Color(0xFF171923))),RoundedCornerShape(14.dp)).clickable { doClick() },contentAlignment=Alignment.Center) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            MonsterModel(selectedZone,Modifier.size(150.dp).scale(glow.value))
                            Text(currentZone.monster,color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp)
                            Text("HP: $monsterHp / ${currentZone.hp}",color=Color(0xFFFFD98A),fontSize=13.sp)
                            LinearProgressIndicator(progress={monsterHp.toFloat()/currentZone.hp},modifier=Modifier.fillMaxWidth(.72f).padding(top=5.dp),color=Color(0xFFE0A64C),trackColor=Color(0xFF4A4140))
                        }
                        Text("АТАКА",modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=8.dp),color=Color(0xFFE8C58B),fontWeight=FontWeight.Black,letterSpacing=3.sp)
                    }
                    Text("Нажимай на монстра, чтобы атаковать • Сила удара: $clickPower",color=Color(0xFFC9C2B5),fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
                    Text("За победу: +${currentZone.reward} монет • За удар: +$clickPower",color=Color(0xFFFFD98A),fontSize=11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF282D36)),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("ТВОЯ КОМАНДА",color=Color(0xFFE0B66D),fontSize=12.sp,fontWeight=FontWeight.Bold)
                    Row(horizontalArrangement=Arrangement.spacedBy(7.dp),modifier=Modifier.padding(top=8.dp)) {
                        (0 until purchasedSlots).forEach { i ->
                            val name=party.getOrNull(i)
                            Box(Modifier.weight(1f).height(90.dp).background(Color(0xFF393B42),RoundedCornerShape(10.dp)).clickable { if(name!=null) selectedHero=name },contentAlignment=Alignment.Center) {
                                if(name==null) Text("ПУСТО",fontSize=9.sp,color=Color.LightGray) else {
                                    val h=heroes.firstOrNull{it.name==name}
                                    Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                        HeroModel(h?.model ?: 1, h?.rarity?.color ?: Color.Gray, Modifier.size(52.dp))
                                        Text(name.substringBefore(" • "),fontSize=8.sp,color=Color.White,maxLines=1)
                                    }
                                }
                            }
                        }
                    }
                    Text("Сила удара команды: $clickPower",color=Color(0xFFFFD98A),fontSize=12.sp,modifier=Modifier.padding(top=8.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                listOf("БОЙ","ГЕРОИ","МИР").forEachIndexed { i,s ->
                    Button(onClick={tab=i},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=if(tab==i) Color(0xFF8A5A32) else Color(0xFF343943)),contentPadding=PaddingValues(3.dp)) { Text(s,fontSize=10.sp) }
                }
            }
            when(tab) {
                0 -> {
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Text("СЛОТЫ ГЕРОЕВ",color=Color(0xFFE0B66D),fontWeight=FontWeight.Bold,fontSize=12.sp)
                        Text("$purchasedSlots / 5",color=Color.White,fontSize=11.sp)
                    }
                    if(purchasedSlots<5) {
                        val req=1+purchasedSlots*15
                        Button(onClick={purchaseNextSlot()},enabled=level>=req && coins>=5000,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF66502E))) {
                            Text("Открыть слот • уровень $req • 5 000 монет")
                        }
                    }
                    lastDrop?.let { DropCard(it, ultraFlash) }
                    Text("Следующий герой через ${100-taps%100} кликов",color=Color(0xFFC9C2B5),fontSize=11.sp)
                }
                1 -> {
                    Spacer(Modifier.height(10.dp))
                    Text("КОЛЛЕКЦИЯ ГЕРОЕВ • $ownedCount экземпляров",color=Color(0xFFE0B66D),fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("Нажми на героя, чтобы выбрать его или улучшить",color=Color(0xFFC9C2B5),fontSize=10.sp)
                    LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.height(390.dp).padding(top=8.dp),verticalArrangement=Arrangement.spacedBy(7.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        items(heroes.filter { (inventory[it.name]?:0)>0 }) { h ->
                            Column(Modifier.fillMaxWidth().background(Color(0xFF292E38),RoundedCornerShape(12.dp)).clickable { selectedHero=h.name }.padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                HeroModel(h.model,h.rarity.color,Modifier.size(62.dp))
                                Text(h.name,fontSize=9.sp,color=Color.White,textAlign=TextAlign.Center,maxLines=2,minLines=2)
                                Text("${h.rarity.title} • x${inventory[h.name]?:0}",fontSize=8.sp,color=h.rarity.color)
                                Text("Улучшения: ${upgrades[h.name]?:0}/5",fontSize=8.sp,color=Color(0xFFFFD98A))
                            }
                        }
                    }
                    if(selectedHero.isNotBlank() && (inventory[selectedHero]?:0)>0) {
                        val h=heroes.firstOrNull{it.name==selectedHero}
                        if(h!=null) {
                            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF34343A)),modifier=Modifier.fillMaxWidth().padding(top=8.dp)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("ВЫБРАН: ${h.name}",color=Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp)
                                    Text("Улучшение клика: +${h.rarity.upgradeGain} • ${h.rarity.upgradeCost} монет",color=Color(0xFFFFD98A),fontSize=10.sp)
                                    Button(onClick={
                                        val current=upgrades[selectedHero]?:0
                                        if(current<5 && coins>=h.rarity.upgradeCost) {
                                            coins-=h.rarity.upgradeCost
                                            upgrades=upgrades.toMutableMap().also{it[selectedHero]=current+1}
                                        }
                                    },enabled=(upgrades[selectedHero]?:0)<5 && coins>=h.rarity.upgradeCost,modifier=Modifier.fillMaxWidth()) {
                                        Text(if((upgrades[selectedHero]?:0)>=5) "МАКСИМУМ УЛУЧШЕНИЙ" else "УЛУЧШИТЬ • ${h.rarity.upgradeCost} МОНЕТ")
                                    }
                                    Button(onClick={
                                        val equipped=roster.filter{it.isNotBlank()}
                                        if(selectedHero !in equipped) {
                                            roster=if(equipped.size<purchasedSlots) equipped+selectedHero
                                                else listOf(selectedHero)+equipped.drop(1)
                                        }
                                    },enabled=selectedHero !in roster && (roster.filter{it.isNotBlank()}.isNotEmpty() || roster.filter{it.isNotBlank()}.size<purchasedSlots),modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF66502E))) {
                                        Text(if(roster.filter{it.isNotBlank()}.size<purchasedSlots) "ДОБАВИТЬ В КОМАНДУ" else "ЗАМЕНИТЬ ПЕРВОГО ГЕРОЯ В КОМАНДЕ")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Spacer(Modifier.height(10.dp))
                    Text("МИРЫ И ЛОКАЦИИ",color=Color(0xFFE0B66D),fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("Каждая локация открывает нового монстра с большим запасом здоровья",color=Color(0xFFC9C2B5),fontSize=10.sp)
                    zones.forEachIndexed { i,z ->
                        Row(Modifier.fillMaxWidth().padding(top=7.dp).background(Color(0xFF292E38),RoundedCornerShape(12.dp)).clickable { buyZone(i) }.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                            MonsterModel(i, z.tint, Modifier.size(54.dp))
                            Column(Modifier.weight(1f).padding(start=8.dp)) {
                                Text(z.name,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                Text("${z.monster} • ${z.hp} HP",color=z.tint,fontSize=9.sp)
                                Text(if(i in unlockedZones) if(i==0) "СТАРТОВАЯ ЛОКАЦИЯ" else "ОТКРЫТА" else "Цена: ${z.cost} монет",color=Color(0xFFFFD98A),fontSize=9.sp)
                            }
                            if(i==selectedZone) Text("ВЫБРАНА",fontSize=8.sp,color=Color(0xFFFFD98A))
                            else if(i !in unlockedZones) Text("🔒",fontSize=18.sp)
                            else Text("ВЫБРАТЬ",fontSize=8.sp,color=Color.White)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
fun HeroModel(seed:Int, tint:Color, modifier:Modifier=Modifier) {
    val bob=rememberInfiniteTransition(label="hero").animateFloat(-4f,4f,infiniteRepeatable(tween(850),RepeatMode.Reverse),label="bob")
    Canvas(modifier.offset(y=bob.value.dp)) {
        val w=size.width; val h=size.height
        val cx=w/2
        drawOval(tint.copy(alpha=.22f),topLeft=Offset(w*.12f,h*.12f),size=Size(w*.76f,h*.76f))
        drawRoundRect(tint,topLeft=Offset(w*.30f,h*.43f),size=Size(w*.40f,h*.42f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(w*.13f))
        drawCircle(Color(0xFFE2B98B),w*.17f,Offset(cx,h*.29f))
        drawCircle(Color(0xFF171923),w*.025f,Offset(cx-w*.055f,h*.28f))
        drawCircle(Color(0xFF171923),w*.025f,Offset(cx+w*.055f,h*.28f))
        val cape=Path().apply { moveTo(w*.31f,h*.48f); lineTo(w*.08f,h*.88f); lineTo(w*.46f,h*.78f); close() }
        drawPath(cape,tint.copy(alpha=.72f))
        drawLine(Color(0xFFFFD98A),Offset(w*.28f,h*.53f),Offset(w*.08f,h*.26f),strokeWidth=w*.045f)
        drawLine(Color(0xFFFFD98A),Offset(w*.72f,h*.53f),Offset(w*.92f,h*.26f),strokeWidth=w*.045f)
        if(seed%3==0) drawCircle(Color(0xFFFFE08A),w*.07f,Offset(cx,h*.08f))
        if(seed%3==1) {
            val horn=Path().apply { moveTo(w*.38f,h*.20f); lineTo(w*.24f,h*.02f); lineTo(w*.34f,h*.25f); close() }
            drawPath(horn,Color(0xFFE8D3A0))
            drawPath(horn,Color(0xFFE8D3A0),style=Stroke(w*.012f))
        }
        if(seed%3==2) drawArc(Color(0xFFB9D7FF),200f,140f,false,Offset(w*.18f,h*.04f),Size(w*.64f,h*.55f),style=Stroke(w*.035f))
    }
}

@Composable
fun MonsterModel(kind:Int, modifier:Modifier=Modifier) {
    val tint=zones[kind.coerceIn(0,4)].tint
    val breathe=rememberInfiniteTransition(label="monster").animateFloat(.96f,1.04f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="breath")
    Canvas(modifier.scale(breathe.value)) {
        val w=size.width; val h=size.height; val cx=w/2
        val dark=Color(0xFF20232B)
        drawOval(Color.Black.copy(alpha=.25f),Offset(w*.15f,h*.82f),Size(w*.7f,h*.1f))
        // Broad creature body, head, horns and glowing eyes: original stylized fantasy monster artwork.
        drawRoundRect(tint,Offset(w*.20f,h*.36f),Size(w*.60f,h*.49f),androidx.compose.ui.geometry.CornerRadius(w*.18f))
        drawCircle(tint,w*.27f,Offset(cx,h*.34f))
        val horns=Path().apply {
            moveTo(w*.32f,h*.25f); lineTo(w*.12f,h*.02f); lineTo(w*.25f,h*.35f)
            moveTo(w*.68f,h*.25f); lineTo(w*.88f,h*.02f); lineTo(w*.75f,h*.35f)
        }
        drawPath(horns,Color(0xFFE5D4B5),style=Stroke(w*.075f))
        drawCircle(Color(0xFFFFD36B),w*.045f,Offset(w*.40f,h*.34f))
        drawCircle(Color(0xFFFFD36B),w*.045f,Offset(w*.60f,h*.34f))
        drawLine(dark,Offset(w*.40f,h*.49f),Offset(w*.60f,h*.49f),w*.035f)
        drawLine(tint.copy(alpha=.8f),Offset(w*.23f,h*.62f),Offset(w*.06f,h*.82f),w*.10f)
        drawLine(tint.copy(alpha=.8f),Offset(w*.77f,h*.62f),Offset(w*.94f,h*.82f),w*.10f)
        if(kind>=2) {
            drawCircle(Color(0xFFCEB6FF).copy(alpha=.7f),w*.12f,Offset(cx,h*.12f),style=Stroke(w*.025f))
        }
    }
}

@Composable fun Stat(label:String,value:String) {
    Column(Modifier.background(Color(0xFF292D36),RoundedCornerShape(10.dp)).padding(horizontal=10.dp,vertical=9.dp)) {
        Text(label,fontSize=8.sp,color=Color(0xFFB5A17E)); Text(value,fontSize=15.sp,fontWeight=FontWeight.Bold,color=Color.White)
    }
}
@Composable fun DropCard(hero:Hero, flash:Int) {
    val infinite=rememberInfiniteTransition(label="arcanaDrop")
    val scale=infinite.animateFloat(.96f,1.04f,infiniteRepeatable(tween(400),RepeatMode.Reverse),label="dropScale")
    val rare=hero.rarity==Rarity.ARCANA
    Card(Modifier.fillMaxWidth().padding(top=10.dp).scale(if(rare) scale.value else 1f),colors=CardDefaults.cardColors(containerColor=hero.rarity.color.copy(alpha=if(rare).28f else .16f)),shape=RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
            if(rare) Text("✦",fontSize=30.sp,color=Color(0xFFFFD86B))
            HeroModel(hero.model,hero.rarity.color,Modifier.size(58.dp))
            Column(Modifier.padding(start=8.dp)) {
                Text(if(rare) "УЛЬТРА-РЕДКОЕ ВЫПАДЕНИЕ!" else "НОВЫЙ ГЕРОЙ!",color=Color.White,fontWeight=FontWeight.Black,fontSize=10.sp)
                Text(hero.name,color=hero.rarity.color,fontWeight=FontWeight.Bold,fontSize=12.sp)
                Text(hero.rarity.title,color=Color.White,fontSize=9.sp)
            }
        }
    }
}
