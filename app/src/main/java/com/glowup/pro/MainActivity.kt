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
