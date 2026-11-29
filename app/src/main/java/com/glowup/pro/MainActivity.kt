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
    CircularProgressIndicator(progress={(seconds / 120f).coerceIn(0f, 1f)},modifier=Modifier.size((190*pulse).dp),strokeWidth=10.dp,color=Purple,trackColor=Color.White.copy(alpha=.08f))
    Column(horizontalAlignment=Alignment.CenterHorizontally){
     Text("%02d:%02d".format(seconds/60,seconds%60),fontSize=38.sp,fontWeight=FontWeight.ExtraBold)
     Text(if(running)"RUNNING" else if(seconds==0)"COMPLETE" else "READY",color=Muted,fontSize=10.sp)
    }
   }
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedButton(onClick={onSeconds((seconds-15).coerceAtLeast(0))},modifier=Modifier.weight(1f)){Text("-15s")}
    OutlinedButton(onClick={onSeconds(seconds+15)},modifier=Modifier.weight(1f)){Text("+15s")}
   }
   GlowButton(
        text = if (running) "Pause timer" else "Start timer",
        onClick = { onRunning(!running) }
    )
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
