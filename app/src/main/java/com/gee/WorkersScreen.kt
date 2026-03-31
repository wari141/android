package com.gee
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HairstyleItem(
    val id: String = "",
    val styleName: String = "",
    val totalCost: Double = 0.0
)

data class WorkerJob(
    val workerEmail: String = "",
    val workerName: String = "",
    val styleName: String = "",
    val earning: Double = 0.0,
    val date: String = "",
    val time: String = ""
)
@Composable
fun WorkersScreen() {
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val workerEmail = currentUser?.email ?: ""
    val workerUid = currentUser?.uid ?: ""
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var workerName by remember { mutableStateOf("") }

    var hairstyles by remember { mutableStateOf(listOf<HairstyleData>()) }
    var workers by remember { mutableStateOf(listOf<WorkerItem>()) }

    var selectedStyle by remember { mutableStateOf("") }
    var selectedStyleId by remember { mutableStateOf("") }

    var workerCommission by remember { mutableDoubleStateOf(0.0) }
    var finisherAmount by remember { mutableDoubleStateOf(0.0) }

    var selectedFinisherName by remember { mutableStateOf("") }
    var selectedFinisherUid by remember { mutableStateOf("") }
    var selectedFinisherEmail by remember { mutableStateOf("") }

    var styleExpanded by remember { mutableStateOf(false) }
    var finisherExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).get()
                .addOnSuccessListener { userDoc ->
                    val firstName = userDoc.getString("firstname") ?: ""
                    val surname = userDoc.getString("surname") ?: ""
                    workerName = "$firstName $surname".trim()
                }
        }

        db.collection("hairstyles")
            .get()
            .addOnSuccessListener { result ->
                val list = mutableListOf<HairstyleData>()
                for (doc in result) {
                    list.add(
                        HairstyleData(
                            id = doc.id,
                            styleName = doc.getString("styleName") ?: "",
                            totalCost = doc.getDouble("totalCost") ?: 0.0,
                            labour = doc.getDouble("labour") ?: 0.0,
                            commission = doc.getDouble("commission") ?: 0.0,
                            finisher = doc.getDouble("finisher") ?: 0.0,
                            grossProfit = doc.getDouble("grossProfit") ?: 0.0
                        )
                    )
                }
                hairstyles = list
            }

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                val list = mutableListOf<WorkerItem>()
                for (doc in result) {
                    val role = doc.getString("role") ?: ""
                    if (role.lowercase() == "worker" && doc.id != workerUid) {
                        val name = (doc.getString("firstname") ?: "") + " " +
                                (doc.getString("surname") ?: "")
                        val email = doc.getString("email") ?: ""
                        list.add(
                            WorkerItem(
                                uid = doc.id,
                                name = name.trim(),
                                email = email
                            )
                        )
                    }
                }
                workers = list
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Select Hairstyle", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(10.dp))

        Box {
            OutlinedTextField(
                value = selectedStyle,
                onValueChange = {},
                label = { Text("Select Hairstyle") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { styleExpanded = true }
            )

            DropdownMenu(
                expanded = styleExpanded,
                onDismissRequest = { styleExpanded = false }
            ) {
                hairstyles.forEach { hair ->
                    DropdownMenuItem(
                        text = { Text(hair.styleName) },
                        onClick = {
                            selectedStyle = hair.styleName
                            selectedStyleId = hair.id
                            workerCommission = hair.commission
                            finisherAmount = hair.finisher
                            styleExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box {
            OutlinedTextField(
                value = selectedFinisherName,
                onValueChange = {},
                label = { Text("Select Finisher (Optional)") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { finisherExpanded = true }
            )

            DropdownMenu(
                expanded = finisherExpanded,
                onDismissRequest = { finisherExpanded = false }
            ) {
                workers.forEach { worker ->
                    DropdownMenuItem(
                        text = { Text("${worker.name} (${worker.email})") },
                        onClick = {
                            selectedFinisherName = worker.name
                            selectedFinisherUid = worker.uid
                            selectedFinisherEmail = worker.email
                            finisherExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (selectedStyle.isNotEmpty()) {
            Text("Your Commission: $workerCommission")
            Text("Finisher Amount: $finisherAmount")

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val calendar = Calendar.getInstance()

                    val exactDay = calendar.get(Calendar.DAY_OF_MONTH)
                    val exactMonth = calendar.get(Calendar.MONTH) + 1
                    val exactYear = calendar.get(Calendar.YEAR)

                    val exactDate = java.text.SimpleDateFormat(
                        "yyyy-MM-dd",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date())

                    val exactTime = java.text.SimpleDateFormat(
                        "hh:mm a",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date())

                    val exactDayName = java.text.SimpleDateFormat(
                        "EEEE",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date())

                    val job = hashMapOf(
                        "workerUid" to workerUid,
                        "workerName" to workerName,
                        "workerEmail" to workerEmail,
                        "finisherUid" to selectedFinisherUid,
                        "finisherName" to selectedFinisherName,
                        "finisherEmail" to selectedFinisherEmail,
                        "hairstyleId" to selectedStyleId,
                        "styleName" to selectedStyle,
                        "workerCommission" to workerCommission,
                        "finisherAmount" to finisherAmount,
                        "timestamp" to Timestamp.now(),
                        "exactDay" to exactDay,
                        "exactMonth" to exactMonth,
                        "exactYear" to exactYear,
                        "exactDate" to exactDate,
                        "exactTime" to exactTime,
                        "exactDayName" to exactDayName
                    )

                    db.collection("worker_jobs")
                        .add(job)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Job saved", Toast.LENGTH_SHORT).show()

                            selectedStyle = ""
                            selectedStyleId = ""
                            workerCommission = 0.0
                            finisherAmount = 0.0
                            selectedFinisherName = ""
                            selectedFinisherUid = ""
                            selectedFinisherEmail = ""
                        }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Job")
            }
        }
    }
}
@Composable
fun WorkerEarningsSection(email: String, workerUid: String) {
    val db = FirebaseFirestore.getInstance()
    var selectedTab by remember { mutableStateOf("Today") }
    val jobsList = remember { mutableStateListOf<WorkerJob>() }
    var totalEarnings by remember { mutableDoubleStateOf(0.0) }

    fun loadTodayJobs() {
        db.collection("worker_jobs")
            .whereEqualTo("workerUid", workerUid)
            .get()
            .addOnSuccessListener { result ->
                jobsList.clear()
                totalEarnings = 0.0

                val calendar = Calendar.getInstance()
                val todayDay = calendar.get(Calendar.DAY_OF_MONTH)
                val todayMonth = calendar.get(Calendar.MONTH) + 1
                val todayYear = calendar.get(Calendar.YEAR)

                for (doc in result) {
                    val day = doc.getLong("exactDay")?.toInt() ?: -1
                    val month = doc.getLong("exactMonth")?.toInt() ?: -1
                    val year = doc.getLong("exactYear")?.toInt() ?: -1

                    if (day == todayDay && month == todayMonth && year == todayYear) {
                        val styleName = doc.getString("styleName") ?: ""
                        val earning = doc.getDouble("earning") ?: 0.0
                        val workerEmail = doc.getString("workerEmail") ?: ""
                        val workerName = doc.getString("workerName") ?: ""
                        val timestamp = doc.getTimestamp("timestamp")

                        val dateText = if (timestamp != null) {
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                .format(timestamp.toDate())
                        } else {
                            ""
                        }

                        val timeText = if (timestamp != null) {
                            SimpleDateFormat("hh:mm a", Locale.getDefault())
                                .format(timestamp.toDate())
                        } else {
                            ""
                        }

                        jobsList.add(
                            WorkerJob(
                                workerEmail = workerEmail,
                                workerName = workerName,
                                styleName = styleName,
                                earning = earning,
                                date = dateText,
                                time = timeText
                            )
                        )
                        totalEarnings += earning
                    }
                }
            }
    }

    fun loadWeekJobs() {
        db.collection("worker_jobs")
            .whereEqualTo("workerUid", workerUid)
            .get()
            .addOnSuccessListener { result ->
                jobsList.clear()
                totalEarnings = 0.0

                val now = Calendar.getInstance().time

                for (doc in result) {
                    val styleName = doc.getString("styleName") ?: ""
                    val earning = doc.getDouble("earning") ?: 0.0
                    val workerEmail = doc.getString("workerEmail") ?: ""
                    val workerName = doc.getString("workerName") ?: ""
                    val timestamp = doc.getTimestamp("timestamp")

                    if (timestamp != null) {
                        val jobDate = timestamp.toDate()
                        val diffMillis = now.time - jobDate.time
                        val diffDays = diffMillis / (1000 * 60 * 60 * 24)

                        if (diffDays in 0..6) {
                            val dateText = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                .format(jobDate)

                            val timeText = SimpleDateFormat("hh:mm a", Locale.getDefault())
                                .format(jobDate)

                            jobsList.add(
                                WorkerJob(
                                    workerEmail = workerEmail,
                                    workerName = workerName,
                                    styleName = styleName,
                                    earning = earning,
                                    date = dateText,
                                    time = timeText
                                )
                            )
                            totalEarnings += earning
                        }
                    }
                }
            }
    }

    fun loadMonthJobs() {
        db.collection("worker_jobs")
            .whereEqualTo("workerUid", workerUid)
            .get()
            .addOnSuccessListener { result ->
                jobsList.clear()
                totalEarnings = 0.0

                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH) + 1
                val currentYear = calendar.get(Calendar.YEAR)

                for (doc in result) {
                    val month = doc.getLong("exactMonth")?.toInt() ?: -1
                    val year = doc.getLong("exactYear")?.toInt() ?: -1

                    if (month == currentMonth && year == currentYear) {
                        val styleName = doc.getString("styleName") ?: ""
                        val earning = doc.getDouble("earning") ?: 0.0
                        val workerEmail = doc.getString("workerEmail") ?: ""
                        val workerName = doc.getString("workerName") ?: ""
                        val timestamp = doc.getTimestamp("timestamp")

                        val dateText = if (timestamp != null) {
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                .format(timestamp.toDate())
                        } else {
                            ""
                        }

                        val timeText = if (timestamp != null) {
                            SimpleDateFormat("hh:mm a", Locale.getDefault())
                                .format(timestamp.toDate())
                        } else {
                            ""
                        }

                        jobsList.add(
                            WorkerJob(
                                workerEmail = workerEmail,
                                workerName = workerName,
                                styleName = styleName,
                                earning = earning,
                                date = dateText,
                                time = timeText
                            )
                        )
                        totalEarnings += earning
                    }
                }
            }
    }

    fun reloadJobs() {
        when (selectedTab) {
            "Today" -> loadTodayJobs()
            "This Week" -> loadWeekJobs()
            "This Month" -> loadMonthJobs()
        }
    }

    LaunchedEffect(selectedTab) {
        reloadJobs()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        TabRow(
            selectedTabIndex = when (selectedTab) {
                "Today" -> 0
                "This Week" -> 1
                else -> 2
            }
        ) {
            Tab(
                selected = selectedTab == "Today",
                onClick = { selectedTab = "Today" },
                text = { Text("Today") }
            )
            Tab(
                selected = selectedTab == "This Week",
                onClick = { selectedTab = "This Week" },
                text = { Text("This Week") }
            )
            Tab(
                selected = selectedTab == "This Month",
                onClick = { selectedTab = "This Month" },
                text = { Text("This Month") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Total Earnings: $totalEarnings",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(jobsList) { job ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Worker Email:", modifier = Modifier.weight(1f))
                            Text(job.workerEmail, modifier = Modifier.weight(1.5f))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Worker Name:", modifier = Modifier.weight(1f))
                            Text(job.workerName, modifier = Modifier.weight(1.5f))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Date:", modifier = Modifier.weight(1f))
                            Text(job.date, modifier = Modifier.weight(1.5f))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Time:", modifier = Modifier.weight(1f))
                            Text(job.time, modifier = Modifier.weight(1.5f))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Hair Type:", modifier = Modifier.weight(1f))
                            Text(job.styleName, modifier = Modifier.weight(1.5f))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Earning:", modifier = Modifier.weight(1f))
                            Text(job.earning.toString(), modifier = Modifier.weight(1.5f))
                        }
                    }
                }
            }
        }
    }
}