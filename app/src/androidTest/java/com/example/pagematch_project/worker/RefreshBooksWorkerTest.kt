package com.example.pagematch_project.worker

import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.pagematch_project.db.PageMatchDB
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class RefreshBooksWorkerTest {
    @Test fun missingEndpointFailsWithoutChangingCachedBooks() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val before = PageMatchDB.getInstance(context).bookDao().getBooks()
        val manager = WorkManager.getInstance(context)
        // Actual WorkManager execution, with no network constraint because this exercises input validation.
        val request = OneTimeWorkRequestBuilder<RefreshBooksWorker>().build()
        manager.enqueue(request).result.get(10, TimeUnit.SECONDS)
        val deadline = SystemClock.elapsedRealtime() + 15000
        var info = manager.getWorkInfoById(request.id).get(5, TimeUnit.SECONDS)
        while (info != null && !info.state.isFinished && SystemClock.elapsedRealtime() < deadline) {
            Thread.sleep(100)
            info = manager.getWorkInfoById(request.id).get(5, TimeUnit.SECONDS)
        }
        assertEquals(WorkInfo.State.FAILED, requireNotNull(info).state)
        assertTrue(info.outputData.getString(RefreshBooksWorker.ERROR).orEmpty().contains("HTTPS"))
        assertEquals(before, PageMatchDB.getInstance(context).bookDao().getBooks())
    }
}
