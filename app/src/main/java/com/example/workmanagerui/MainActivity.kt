package com.example.workmanagerui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.work.Constraints
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.workmanagerui.ui.theme.WorkmanageruiTheme

// 1) Worker : تنفيذ المهمة في الخلفية

class SyncWorker(
    context: android.content.Context,
    params : WorkerParameters
)  : Worker(context ,params){
    override fun doWork(): Result {
        // هذه الدالة تُنفَّذ في الخلفية دون التأثير على واجهة المستخدم
            Log.d(
                "SyncWorker",
                "Syncing data with the server..."
            )
        // محاكاة لعملية طويلة (مثل: مزامنة أو رفع بيانات)
        Thread.sleep(3000)

        // رسالة تفيد بانتهاء المهمة
        Log.d(
            "SyncWorker",
            "Finished syncing with the server"
        )
        // إرجاع نتيجة النجاح
        return Result.success()

    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkManagerApp()
        }
    }
}

@Composable
fun WorkManagerApp(){
   // الحصول على السياق الحالي
    val context = androidx.compose.ui.platform.LocalContext.current
    //الحصول على كائن WorkManager
    val workManager = WorkManager.getInstance(context)

    //متغير لحفظ حالة المهمة وعرضها في الواجهة
    var stateText by remember{ mutableStateOf("لا توجد أي مهمة حالياً") }
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
    Text(
        text = " EX work manager",
                style = MaterialTheme.typography.headlineMedium
    )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                // تحديد الشروط اللازمة لتنفيذ المهمة
                val costriants = Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
                //إنشاء طلب مهمة تُنفَّذ مرة واحدة
                val request = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setConstraints(constraints = costriants)
                    .build()
                //إضافة المهمة إلى WorkManager للتنفيذ
                workManager.enqueue(request)

                //مراقبة حالة المهمة وتحديث الواجهة
                workManager.getWorkInfoByIdLiveData(request.id)
                    .observeForever { info ->
                        stateText = info.state.name
                    }
            }
        ){
            Text("تشغيل المهمة")
        }
        Spacer(modifier = Modifier.height(20.dp))
         //عرض حالة المهم
        Text(
            text= "الحالة الحالية للمهمة: $stateText",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}





















