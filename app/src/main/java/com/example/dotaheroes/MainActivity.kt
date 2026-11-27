package com.example.dotaheroes

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

enum class Rarity(val title: String, val weight: Double, val color: Color) {
    COMMON("Обычный",70.0,Color(0xFF9AA4B2)),
    RARE("Редкий",40.0,Color(0xFF39A8FF)),
    MYTHIC("Мифический",10.0,Color(0xFFB36BFF)),
    LEGENDARY("Легендарный",1.0,Color(0xFFFF9E32)),
    ARCANA("Ультраредкий • Аркана",0.5,Color(0xFFFF4E72))
}
data class Hero(val name:String, val rarity:Rarity, val emoji:String)

private val heroes = listOf(
    // Named rarity pools
    Hero("Shadow Fiend",Rarity.LEGENDARY,"😈"), Hero("Invoker",Rarity.LEGENDARY,"🧙"),
    Hero("Storm Spirit",Rarity.LEGENDARY,"🌩️"), Hero("Earthshaker",Rarity.LEGENDARY,"🪨"),
    Hero("Ember Spirit",Rarity.LEGENDARY,"🔥"), Hero("Queen of Pain",Rarity.LEGENDARY,"👿"), Hero("Kez",Rarity.LEGENDARY,"🦅"),
    Hero("Beastmaster",Rarity.MYTHIC,"🐗"), Hero("Largo",Rarity.MYTHIC,"🐸"), Hero("Zeus",Rarity.MYTHIC,"⚡"),
    Hero("Primal Beast",Rarity.MYTHIC,"🦖"), Hero("Chaos Knight",Rarity.MYTHIC,"🐴"), Hero("Elder Titan",Rarity.MYTHIC,"🗿"), Hero("Muerta",Rarity.MYTHIC,"💀"),
    Hero("Lion",Rarity.RARE,"🦁"), Hero("Night Stalker",Rarity.RARE,"🦇"), Hero("Earth Spirit",Rarity.RARE,"🌿"),
    Hero("Lina",Rarity.RARE,"🔥"), Hero("Viper",Rarity.RARE,"🐉"), Hero("Sniper",Rarity.RARE,"🎯"),
    Hero("Razor",Rarity.RARE,"⚡"), Hero("Void Spirit",Rarity.RARE,"🌀"),
    // Arcana variants are collectible as separate ultra-rare entries
    Hero("Lina • Fiery Soul of the Slayer",Rarity.ARCANA,"🔥"),
    Hero("Legion Commander • Blades of Voth Domosh",Rarity.ARCANA,"⚔️"),
    Hero("Terrorblade • Fractal Horns of Inner Abysm",Rarity.ARCANA,"👹"),
    Hero("Techies • Swine of the Sunken Galley",Rarity.ARCANA,"💣"),
    Hero("Shadow Fiend • Demon Eater",Rarity.ARCANA,"😈"),
    Hero("Phantom Assassin • Manifold Paradox",Rarity.ARCANA,"🗡️"),
    Hero("Crystal Maiden • Frost Avalanche",Rarity.ARCANA,"❄️"),
    Hero("Zeus • Tempest Helm of the Thundergod",Rarity.ARCANA,"⚡"),
    Hero("Monkey King • Great Sage's Reckoning",Rarity.ARCANA,"🐵"),
    Hero("Juggernaut • Bladeform Legacy",Rarity.ARCANA,"🎭"),
    Hero("Io • Benevolent Companion",Rarity.ARCANA,"✨"),
    Hero("Pudge • Feast of Abscession",Rarity.ARCANA,"🪝"),
    Hero("Rubick • The Magus Cypher",Rarity.ARCANA,"🪄"),
    Hero("Earthshaker • Planetfall",Rarity.ARCANA,"🪨"),
    Hero("Ogre Magi • Flockheart's Gamble",Rarity.ARCANA,"🦉"),
    Hero("Wraith King • The One True King",Rarity.ARCANA,"👑"),
    Hero("Queen of Pain • The Eminence of Ristul",Rarity.ARCANA,"😈"),
    Hero("Windranger • Compass of the Rising Gale",Rarity.ARCANA,"🏹"),
    Hero("Spectre • Phantom Advent",Rarity.ARCANA,"👻"),
    Hero("Drow Ranger • Dread Retribution",Rarity.ARCANA,"🏹"),
    Hero("Faceless Void • Claszian Apostasy",Rarity.ARCANA,"🌀"),
    Hero("Razor • Voidstorm Asylum",Rarity.ARCANA,"⚡"),
    Hero("Skywrath Mage • The Devotions of Dragonus",Rarity.ARCANA,"🪽"),
    Hero("Vengeful Spirit • The Resurrection of Shen",Rarity.ARCANA,"🪽"),
    Hero("Tidehunter • Maw of the Megalodon",Rarity.ARCANA,"🦈"),
    // Remaining heroes in the ordinary pool
    "Abaddon","Alchemist","Ancient Apparition","Anti-Mage","Arc Warden","Axe","Bane","Batrider",
    "Bloodseeker","Bounty Hunter","Brewmaster","Bristleback","Broodmother","Centaur Warrunner",
    "Clinkz","Clockwerk","Dark Seer","Dark Willow","Dawnbreaker","Dazzle","Death Prophet",
    "Disruptor","Doom","Dragon Knight","Enchantress","Enigma","Grimstroke","Gyrocopter",
    "Hoodwink","Huskar","Jakiro","Keeper of the Light","Kunkka","Leshrac","Lich","Lifestealer",
    "Luna","Lycan","Magnus","Marci","Mars","Medusa","Meepo","Mirana","Morphling","Naga Siren",
    "Nature's Prophet","Necrophos","Oracle","Outworld Destroyer","Pangolier","Phantom Lancer",
    "Phoenix"," silencer","Puck","Pugna","Riki","Ringmaster","Sand King","Shadow Demon",
    "Shadow Shaman","Shredder","Slardar","Slark","Snapfire","Spectre","Spirit Breaker",
    "Sven","Templar Assassin","Tidehunter","Timbersaw","Tinker","Tiny","Treant Protector",
    "Troll Warlord","Tusk","Underlord","Undying","Ursa","Warlock","Weaver","Windranger",
    "Winter Wyvern","Witch Doctor","Wraith King"
).map { if (it is Hero) it else Hero(it.toString().trim(),Rarity.COMMON,"⭐") }
    .filter { it.name.isNotBlank() }

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameScreen(
            onMusic = { enabled ->
                if (enabled) {
                    if (player == null) player = MediaPlayer.create(this, R.raw.chiptune).apply { isLooping = true }
                    player?.start()
                } else { player?.pause() }
            }
        ) }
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
    var lastDrop by remember { mutableStateOf<Hero?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var music by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val raw = context.dataStore.data.first()[SAVE_KEY]
        if (raw != null) try {
            val j=JSONObject(raw); taps=j.optInt("taps"); coins=j.optLong("coins"); level=j.optInt("level",1)
            val inv=j.optJSONObject("inventory") ?: JSONObject()
            inventory=inv.keys().asSequence().associateWith { inv.optInt(it) }
            val a=j.optJSONArray("roster") ?: JSONArray()
            roster=(0 until a.length()).map { a.getString(it) }
        } catch (_:Exception) {}
        loaded=true
    }
    LaunchedEffect(taps,coins,level,inventory,roster) {
        if (loaded) {
            val j=JSONObject().put("taps",taps).put("coins",coins).put("level",level)
            val inv=JSONObject(); inventory.forEach { (k,v)->inv.put(k,v) }; j.put("inventory",inv)
            val arr=JSONArray(); roster.forEach { arr.put(it) }; j.put("roster",arr)
            context.dataStore.edit { it[SAVE_KEY]=j.toString() }
        }
    }
    val slotCount = (1 + (level-1)/15).coerceAtMost(5)
    val power = 1 + roster.sumOf { name -> heroes.firstOrNull { it.name==name }?.let {
        when(it.rarity) { Rarity.LEGENDARY -> 1; Rarity.ARCANA -> 4; else -> 0 }
    } ?: 0 }
    val active = roster.take(slotCount)
    val ownedCount = inventory.values.sum()
    val bg=Color(0xFF111322)
    fun click() {
        taps += 1
        coins += power
        level = 1 + taps / 1000
        if (taps % 100 == 0) {
            // Weighted roll over all rarity tiers, normalized to 100%; then choose a hero in tier.
            val total=Rarity.entries.sumOf { it.weight }
            val r=Random.nextDouble()*total
            var acc=0.0
            val rarity=Rarity.entries.first { acc+=it.weight; r < acc }
            val pool=heroes.filter { it.rarity==rarity }
            val drop=pool.random()
            inventory=inventory.toMutableMap().also { it[drop.name]=(it[drop.name]?:0)+1 }
            lastDrop=drop
            if (active.size < slotCount && drop.name !in roster) roster=roster+drop.name
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFFFFB74D),background=bg,surface=Color(0xFF20243A))) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF242044),bg))).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Column { Text("DOTA HEROES",fontSize=22.sp,fontWeight=FontWeight.Black,color=Color.White); Text("CLICKER",fontSize=12.sp,color=Color(0xFFFFC56E),letterSpacing=4.sp) }
                Row(verticalAlignment=Alignment.CenterVertically) { Text("♫",color=Color.White); Switch(music,{music=it;onMusic(it)}) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Stat("КЛИКИ",taps.toString()); Stat("МОНЕТЫ",coins.toString()); Stat("УРОВЕНЬ",level.toString())
            }
            Spacer(Modifier.height(14.dp))
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF292744)),shape=RoundedCornerShape(24.dp),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("ТВОЯ КОМАНДА",color=Color(0xFFC9C2E8),fontSize=12.sp,letterSpacing=2.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        (0 until slotCount).forEach { i ->
                            val name=active.getOrNull(i)
                            Box(Modifier.weight(1f).height(72.dp).background(Color(0xFF393653),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                                if (name==null) Text("🔒",fontSize=22.sp) else {
                                    val h=heroes.firstOrNull { it.name==name }
                                    Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                        Text(h?.emoji ?: "⭐",fontSize=24.sp); Text(name.substringBefore(" • "),fontSize=8.sp,color=Color.White,maxLines=1)
                                    }
                                }
                            }
                        }
                    }
                    Text("Сила команды: +$power за нажатие",color=Color(0xFFFFD27A),fontSize=12.sp,modifier=Modifier.padding(top=10.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().weight(1f),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("НАЖМИ, ЧТОБЫ СОБИРАТЬ ГЕРОЕВ",color=Color(0xFFBDB7D6),fontSize=11.sp,textAlign=TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.size(230.dp).background(Brush.radialGradient(listOf(Color(0xFFFFC66D),Color(0xFFB94D43),Color(0xFF542B60))),RoundedCornerShape(120.dp)).clickable { click() },contentAlignment=Alignment.Center) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text("⚔️",fontSize=72.sp); Text("CLICK!",fontSize=30.sp,fontWeight=FontWeight.Black,color=Color.White)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("${taps%100}/100 до следующего героя",color=Color.White)
                    LinearProgressIndicator(progress={ (taps%100)/100f },modifier=Modifier.fillMaxWidth(.8f).padding(top=8.dp),color=Color(0xFFFFC56E),trackColor=Color(0xFF393653))
                    Text("Следующий уровень: ${taps%1000}/1000 кликов",color=Color(0xFFBDB7D6),fontSize=12.sp,modifier=Modifier.padding(top=8.dp))
                    lastDrop?.let { DropCard(it) }
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf("ИГРА","КОЛЛЕКЦИЯ","ГЕРОИ").forEachIndexed { i,s ->
                    Button(onClick={tab=i},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=if(tab==i) Color(0xFF8A4FAD) else Color(0xFF303047)),contentPadding=PaddingValues(4.dp)) { Text(s,fontSize=10.sp) }
                }
            }
            if(tab!=0) {
                Spacer(Modifier.height(10.dp))
                if(tab==1) Text("Собрано: $ownedCount • ${inventory.size} уникальных",color=Color.White)
                else Text("Слоты открываются на уровнях 1, 16, 31, 46 и 61. Герои: ${roster.joinToString()}",color=Color.White,fontSize=11.sp)
                LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.height(170.dp),verticalArrangement=Arrangement.spacedBy(6.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    val list=if(tab==1) heroes.filter { (inventory[it.name]?:0)>0 } else heroes
                    items(list) { h ->
                        Row(Modifier.fillMaxWidth().background(Color(0xFF28263E),RoundedCornerShape(10.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text(h.emoji,fontSize=23.sp); Spacer(Modifier.width(6.dp))
                            Column(Modifier.weight(1f)) { Text(h.name,fontSize=10.sp,color=Color.White); Text("${h.rarity.title} • x${inventory[h.name]?:0}",fontSize=8.sp,color=h.rarity.color) }
                        }
                    }
                }
            }
        }
    }
}
@Composable fun Stat(label:String,value:String) {
    Column(Modifier.background(Color(0xFF292744),RoundedCornerShape(12.dp)).padding(horizontal=12.dp,vertical=10.dp)) {
        Text(label,fontSize=9.sp,color=Color(0xFFBDB7D6)); Text(value,fontSize=17.sp,fontWeight=FontWeight.Bold,color=Color.White)
    }
}
@Composable fun DropCard(hero:Hero) {
    Card(Modifier.padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=hero.rarity.color.copy(alpha=.18f))) {
        Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
            Text(hero.emoji,fontSize=32.sp); Spacer(Modifier.width(10.dp))
            Column { Text("НОВЫЙ ГЕРОЙ!",color=Color.White,fontWeight=FontWeight.Bold,fontSize=11.sp); Text(hero.name,color=hero.rarity.color,fontWeight=FontWeight.Bold); Text(hero.rarity.title,color=Color.White,fontSize=10.sp) }
        }
    }
}
