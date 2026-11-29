package com.glowup.pro

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private val Purple = Color(0xFF9B5CFF)
private val Deep = Color(0xFF090A12)
private val Panel = Color(0xFF171827)
private val Muted = Color(0xFFAAADC0)
private val Mint = Color(0xFF52E0A0)

private data class Exercise(val name:String, val sets:Int, val reps:String, val rest:Int=60, val tip:String="")
private data class DayPlan(val day:String, val title:String, val focus:String, val items:List<Exercise>, val recovery:Boolean=false)

private val plan = listOf(
 DayPlan("MON","Push A","Chest • shoulders • triceps", listOf(
  Exercise("Dumbbell floor press",3,"8–12",90,"Keep wrists stacked; lower with control."),
  Exercise("Dumbbell shoulder press",2,"8–10",90,"Avoid arching your lower back."),
  Exercise("Incline push-up",2,"6–12",60,"Use a stable raised surface if needed."),
  Exercise("Dumbbell lateral raise",2,"10–15",60,"Use light weights; no swinging."),
  Exercise("Overhead triceps extension",2,"10–12",60,"Keep elbows comfortable.")
 )),
 DayPlan("TUE","Pull A","Back • rear shoulders • biceps", listOf(
  Exercise("One-arm dumbbell row",3,"8–12 each",90,"Support your free hand; pull smoothly."),
  Exercise("Dumbbell Romanian deadlift",2,"8–10",90,"Hinge at hips; keep spine neutral."),
  Exercise("Dumbbell reverse fly",2,"10–15",60,"Use very light weights."),
  Exercise("Dumbbell biceps curl",2,"10–12",60,"Keep elbows near your sides."),
  Exercise("Hammer curl",2,"10–12",60,"Move slowly without swinging.")
 )),
 DayPlan("WED","Recovery + posture","Easy movement • mobility", listOf(
  Exercise("Easy walk",1,"10–20 min",0,"Comfortable pace."),
  Exercise("Doorway chest stretch",2,"20 sec",20,"Gentle stretch only; no pain."),
  Exercise("Cat-cow mobility",2,"6 slow reps",20,"Move within a comfortable range."),
  Exercise("Bird dog",2,"6 each side",30,"Keep hips level and move slowly."),
  Exercise("Wall slide",2,"8 reps",30,"Only as far as feels comfortable.")
 ), true),
 DayPlan("THU","Push B","Chest • shoulders • triceps", listOf(
  Exercise("Push-up or incline push-up",3,"6–12",90,"Choose a variation you can control."),
  Exercise("Dumbbell floor press",2,"10–12",90,"Pause briefly near the floor."),
  Exercise("Seated dumbbell shoulder press",2,"8–10",90,"Use a comfortable range."),
  Exercise("Lateral raise",2,"12–15",60,"Light weight, slow movement."),
  Exercise("Dumbbell triceps kickback",2,"10–12",60,"Keep upper arm still.")
 )),
 DayPlan("FRI","Pull B","Back • biceps • trunk", listOf(
  Exercise("Supported dumbbell row",3,"10–12",90,"Brace on a stable support."),
  Exercise("Dumbbell pullover on floor",2,"10",60,"Use a light weight; stop if shoulder discomfort."),
  Exercise("Reverse fly",2,"12–15",60,"Avoid shrugging."),
  Exercise("Alternating curl",2,"10 each",60,"No body swing."),
  Exercise("Dead bug",2,"6 each side",30,"Keep lower back comfortable.")
 )),
 DayPlan("SAT","Legs","Quads • glutes • hamstrings • calves", listOf(
  Exercise("Goblet squat",3,"8–12",90,"Sit between hips; use a comfortable depth."),
  Exercise("Dumbbell Romanian deadlift",3,"8–10",90,"Hinge at hips; weights close to legs."),
  Exercise("Reverse lunge",2,"8 each leg",90,"Hold support if balance is difficult."),
  Exercise("Glute bridge",2,"12–15",60,"Pause gently at the top."),
  Exercise("Standing calf raise",2,"12–15",45,"Use a wall for balance.")
 )),
 DayPlan("SUN","Rest day","Recovery • sleep • easy walk", listOf(
  Exercise("Optional easy walk",1,"10–20 min",0,"Rest is part of training."),
  Exercise("Gentle full-body mobility",1,"5 min",0,"Keep it easy.")
 ), true)
)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent { GlowUpApp(getSharedPreferences("glowup", Context.MODE_PRIVATE)) }
 }
}

@Composable private fun GlowUpApp(prefs:android.content.SharedPreferences){
 var tab by remember { mutableStateOf(0) }
 var completed by remember { mutableStateOf(prefs.getStringSet("done", emptySet())?.toSet() ?: emptySet()) }
 var weight by remember { mutableStateOf(prefs.getString("weight","56.0") ?: "56.0") }
 var notes by remember { mutableStateOf(prefs.getString("notes","") ?: "") }
 var water by remember { mutableIntStateOf(prefs.getInt("water",0)) }
 var selectedDay by remember { mutableIntStateOf(0) }
 var timerSeconds by remember { mutableIntStateOf(45) }
 var timerRunning by remember { mutableStateOf(false) }
 var timerLabel by remember { mutableStateOf("Rest timer") }
 LaunchedEffect(timerRunning,timerSeconds){
  while(timerRunning && timerSeconds>0){ delay(1000); timerSeconds-- }
  if(timerSeconds==0) timerRunning=false
 }
 fun mark(id:String){ val next=completed.toMutableSet(); if(next.contains(id)) next.remove(id) else next.add(id); completed=next; prefs.edit().putStringSet("done",next).apply() }
 MaterialTheme(colorScheme=darkColorScheme(primary=Purple,background=Deep,surface=Panel,onBackground=Color.White,onSurface=Color.White)){
  Scaffold(containerColor=Deep, bottomBar={
   NavigationBar(containerColor=Panel){
    listOf("Home","Plan","Timer","Care","Progress").forEachIndexed { i,s ->
     NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(when(i){0->Icons.Default.Home;1->Icons.Default.FitnessCenter;2->Icons.Default.Timer;3->Icons.Default.Face;else->Icons.Default.ShowChart},null)},label={Text(s)})
    }
   }
  }) { pad ->
   AnimatedContent(targetState=tab,modifier=Modifier.padding(pad),label="screen") { page ->
    when(page){
     0->HomeScreen(completed.size,water,{water=(water+1).coerceAtMost(12);prefs.edit().putInt("water",water).apply()},{tab=1})
     1->PlanScreen(selectedDay,{selectedDay=it},{id->mark(id)},completed,{day,ex->
       selectedDay=day
       timerLabel=ex.name
       timerSeconds=ex.rest.coerceAtLeast(30)
       timerRunning=false
       tab=2
     })
     2->TimerScreen(timerLabel,timerSeconds,timerRunning,{timerRunning=it},{timerSeconds=it},{timerSeconds=45;timerRunning=false})
     3->CareScreen()
     else->ProgressScreen(weight,{weight=it;prefs.edit().putString("weight",it).apply()},notes,{notes=it;prefs.edit().putString("notes",it).apply()},completed.size)
    }
   }
  }
 }
}

@Composable private fun ScreenColumn(content:@Composable ColumnScope.()->Unit){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),content=content)
}
@Composable private fun Title(kicker:String,title:String,sub:String=""){
 Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
  Text(kicker.uppercase(),color=Purple,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
  Text(title,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
  if(sub.isNotBlank()) Text(sub,color=Muted,fontSize=13.sp)
 }
}
@Composable private fun PanelCard(content:@Composable ColumnScope.()->Unit){
 Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()){
  Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
 }
}
@Composable private fun GlowButton(text:String,onClick:()->Unit,modifier:Modifier=Modifier){
 Button(onClick=onClick,modifier=modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple),shape=RoundedCornerShape(14.dp)){Text(text,fontWeight=FontWeight.Bold)}
}

@Composable private fun HomeScreen(done:Int,water:Int,addWater:()->Unit,openPlan:()->Unit){
 ScreenColumn {
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   Column { Text("GLOWUP",color=Purple,fontWeight=FontWeight.Black,fontSize=12.sp); Text("Your daily reset",fontSize=25.sp,fontWeight=FontWeight.ExtraBold) }
   Icon(Icons.Default.AutoAwesome,null,tint=Purple,modifier=Modifier.size(30.dp))
  }
  Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF25134A))){
   Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("90-DAY CONSISTENCY CHALLENGE",color=Color(0xFFD5B8FF),fontSize=11.sp,fontWeight=FontWeight.Bold)
    Text("Train • Care • Recover",fontSize=24.sp,fontWeight=FontWeight.ExtraBold)
    Text("Build steady habits, one day at a time.",color=Color.White.copy(alpha=.8f))
    LinearProgressIndicator(progress={ (done/25f).coerceIn(0f,1f) },modifier=Modifier.fillMaxWidth(),color=Mint,trackColor=Color.White.copy(alpha=.15f))
    Text("$done exercise check-ins saved",fontSize=12.sp)
   }
  }
  Title("TODAY","A little progress counts","Use comfortable effort; rest when needed.")
  Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
   StatCard("Workout days","5 / week",Icons.Default.FitnessCenter,Modifier.weight(1f))
   StatCard("Water check-ins","$water",Icons.Default.WaterDrop,Modifier.weight(1f))
  }
  PanelCard {
   Text("This week's rhythm",fontWeight=FontWeight.Bold)
   plan.forEachIndexed { idx,d ->
    Row(verticalAlignment=Alignment.CenterVertically){
     Text(d.day,modifier=Modifier.width(42.dp),color=Purple,fontWeight=FontWeight.Bold,fontSize=12.sp)
     Column(Modifier.weight(1f)){Text(d.title,fontWeight=FontWeight.SemiBold);Text(d.focus,color=Muted,fontSize=11.sp)}
     if(d.recovery) Icon(Icons.Default.Spa,null,tint=Mint) else Icon(Icons.Default.FitnessCenter,null,tint=Purple)
    }
   }
   GlowButton("Open full workout plan",openPlan)
  }
  PanelCard {
   Text("Hydration reminder",fontWeight=FontWeight.Bold)
   Text("Tap when you have a glass of water. Your needs vary with heat, activity and health; don't force a fixed target.",color=Muted,fontSize=12.sp)
   GlowButton("Log a glass  +",addWater)
  }
  Text("Training note: because your upper back has looked rounded for years and has not been assessed, arrange a check with a qualified clinician or physiotherapist before trying to force it straight or increasing loads.",color=Muted,fontSize=11.sp)
 }
}
@Composable private fun StatCard(label:String,value:String,icon: androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier=Modifier){
 PanelCard { Icon(icon,null,tint=Purple); Text(value,fontSize=23.sp,fontWeight=FontWeight.ExtraBold);Text(label,color=Muted,fontSize=11.sp) }
}

@Composable private fun PlanScreen(day:Int,onDay:(Int)->Unit,onToggle:(String)->Unit,done:Set<String>,onTimer:(Int,Exercise)->Unit){
 ScreenColumn {
  Title("TRAINING","5-day strength plan","Dumbbells + bodyweight • Wednesday recovery • Saturday legs")
  plan.forEachIndexed { i,d ->
   PanelCard {
    Row(verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){
      Text("${d.day}  •  ${d.title}",fontWeight=FontWeight.Bold,fontSize=17.sp)
      Text(d.focus,color=Muted,fontSize=11.sp)
     }
     Text(if(d.recovery)"RECOVERY" else "WORKOUT",color=if(d.recovery)Mint else Purple,fontSize=10.sp,fontWeight=FontWeight.Bold)
    }
    if(day==i || i==0) {}
    d.items.forEachIndexed { j,e ->
     val id="$i-$j"
     Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
      Checkbox(checked=done.contains(id),onCheckedChange={onToggle(id)},colors=CheckboxDefaults.colors(checkedColor=Mint))
      Column(Modifier.weight(1f)){
       Text(e.name,fontWeight=FontWeight.SemiBold,fontSize=13.sp)
       Text("${e.sets} sets  •  ${e.reps}  •  rest ${if(e.rest==0)"self-paced" else "${e.rest}s"}",color=Muted,fontSize=10.sp)
      }
      IconButton(onClick={onTimer(i,e)}){Icon(Icons.Default.Timer,null,tint=Purple)}
     }
     if(e.tip.isNotBlank()) Text("Tip: ${e.tip}",color=Muted,fontSize=10.sp,modifier=Modifier.padding(start=48.dp))
    }
   }
  }
  Text("Progression: start with a weight you can control for every rep. When all sets feel comfortable with good form, add a small amount of resistance or 1 rep. Keep 2–3 reps in reserve; stop if you feel pain, dizziness or unusual symptoms.",color=Muted,fontSize=11.sp)
 }
}

@Composable private fun TimerScreen(label:String,seconds:Int,running:Boolean,onRunning:(Boolean)->Unit,onSeconds:(Int)->Unit,onReset:()->Unit){
 ScreenColumn {
  Title("SMART TIMER","Workout interval","Use the exercise card timer to load its suggested rest period.")
  val infinite= rememberInfiniteTransition(label="pulse")
  val pulse by infinite.animateFloat(initialValue=1f,targetValue=1.035f,animationSpec=infiniteRepeatable(tween(950),RepeatMode.Reverse),label="pulseScale")
  PanelCard {
   Text(label,fontWeight=FontWeight.Bold,fontSize=20.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
   Box(Modifier.fillMaxWidth().padding(vertical=16.dp),contentAlignment=Alignment.Center){
    CircularProgressIndicator(progress={seconds/120f.coerceAtLeast(1f)},modifier=Modifier.size((190*pulse).dp),strokeWidth=10.dp,color=Purple,trackColor=Color.White.copy(alpha=.08f))
    Column(horizontalAlignment=Alignment.CenterHorizontally){
     Text("%02d:%02d".format(seconds/60,seconds%60),fontSize=38.sp,fontWeight=FontWeight.ExtraBold)
     Text(if(running)"RUNNING" else if(seconds==0)"COMPLETE" else "READY",color=Muted,fontSize=10.sp)
    }
   }
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedButton(onClick={onSeconds((seconds-15).coerceAtLeast(0))},modifier=Modifier.weight(1f)){Text("-15s")}
    OutlinedButton(onClick={onSeconds(seconds+15)},modifier=Modifier.weight(1f)){Text("+15s")}
   }
   GlowButton(if(running)"Pause timer" else "Start timer"){onRunning(!running)}
   OutlinedButton(onClick=onReset,modifier=Modifier.fillMaxWidth()){Text("Reset to 45 seconds")}
  }
  PanelCard {
   Text("Suggested intervals",fontWeight=FontWeight.Bold)
   listOf(30,45,60,90,120).forEach { n ->
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Text(if(n<60)"$n seconds" else "${n/60} min${if(n>60)" ${n%60} sec" else ""}")
     TextButton(onClick={onSeconds(n);onRunning(false)}){Text("Use")}
    }
   }
  }
  Text("Timer is a guide, not a demand. Take longer rests whenever your breathing or technique needs it.",color=Muted,fontSize=11.sp)
 }
}

@Composable private fun CareScreen(){
 var selected by remember { mutableIntStateOf(0) }
 ScreenColumn {
  Title("CARE & POSTURE","Face and posture care","Evidence-informed habits; no facial reshaping promises.")
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   listOf("Skin","Puffiness","Jaw & neck","Posture").forEachIndexed { i,s ->
    FilterChip(selected=selected==i,onClick={selected=i},label={Text(s)})
   }
  }
  AnimatedContent(targetState=selected,label="caretab"){ page ->
   when(page){
    0->CarePanel("Simple skin routine", listOf(
     "Morning: rinse or use a gentle cleanser.",
     "Apply a fragrance-free moisturizer if needed.",
     "Use broad-spectrum SPF 30+ sunscreen outdoors.",
     "Evening: gently cleanse and moisturize.",
     "Avoid harsh scrubs, picking spots and stacking many new products."
    ),"If acne is persistent, painful or scarring, ask a healthcare professional about treatment.")
    1->CarePanel("Reduce temporary puffiness", listOf(
     "Keep a consistent sleep schedule.",
     "Drink normally throughout the day; avoid forcing excessive water.",
     "A cool, clean compress may feel soothing.",
     "Notice whether allergies or irritation make puffiness worse.",
     "Seek medical advice for sudden, painful, one-sided or persistent swelling."
    ),"Puffiness has many causes. Facial massage or products cannot reliably change bone structure.")
    2->CarePanel("Jaw and neck comfort", listOf(
     "Keep teeth relaxed and lips gently together; do not clench.",
     "Take screen breaks and bring the screen closer to eye level.",
     "Try gentle neck range-of-motion only within a pain-free range.",
     "Avoid forceful jaw exercises, hard chewing routines or devices."
    ),"Jawline exercises are not proven to reshape the face. Get help for jaw pain, locking or headaches.")
    else->CarePanel("Gentle posture habits", listOf(
     "Raise screens toward eye level and change positions regularly.",
     "Try gentle doorway chest stretches, wall slides and bird dogs.",
     "Keep movement comfortable; do not force your shoulders or spine into a position.",
     "Build back and trunk strength gradually with good technique.",
     "Take short movement breaks during long sitting periods."
    ),"You described a rounded upper back present for years and no previous assessment. Please arrange an assessment with a clinician or physiotherapist; exercises cannot diagnose or guarantee correction of a structural curve.")
   }
  }
 }
}
@Composable private fun CarePanel(title:String,items:List<String>,note:String){
 PanelCard {
  Text(title,fontWeight=FontWeight.Bold,fontSize=18.sp)
  items.forEach { item -> Row(verticalAlignment=Alignment.Top){Icon(Icons.Default.CheckCircle,null,tint=Mint,modifier=Modifier.size(17.dp).padding(top=2.dp));Spacer(Modifier.width(8.dp));Text(item,fontSize=13.sp)} }
  Divider(color=Color.White.copy(alpha=.1f))
  Text(note,color=Muted,fontSize=11.sp)
 }
}

@Composable private fun ProgressScreen(weight:String,onWeight:(String)->Unit,notes:String,onNotes:(String)->Unit,done:Int){
 ScreenColumn {
  Title("YOUR JOURNEY","Progress tracker","Track strength, habits and how you feel—not appearance scores.")
  PanelCard {
   Text("Weight log (optional)",fontWeight=FontWeight.Bold)
   OutlinedTextField(value=weight,onValueChange=onWeight,label={Text("Weight in kg")},singleLine=true,modifier=Modifier.fillMaxWidth())
   Text("Only log this if it is useful and comfortable. Daily weight changes are normal; progress is not defined by a number.",color=Muted,fontSize=11.sp)
  }
  PanelCard {
   Text("Training consistency",fontWeight=FontWeight.Bold)
   Text("$done exercise check-ins",fontSize=30.sp,fontWeight=FontWeight.ExtraBold,color=Mint)
   Text("Check off exercises in the Plan tab after completing them.",color=Muted,fontSize=12.sp)
  }
  PanelCard {
   Text("Weekly reflection",fontWeight=FontWeight.Bold)
   OutlinedTextField(value=notes,onValueChange=onNotes,label={Text("Energy, sleep, technique, wins…")},modifier=Modifier.fillMaxWidth().heightIn(min=120.dp),maxLines=5)
  }
  Text("Your entries are stored locally on this device. They are not uploaded to a server.",color=Muted,fontSize=11.sp)
 }
}
