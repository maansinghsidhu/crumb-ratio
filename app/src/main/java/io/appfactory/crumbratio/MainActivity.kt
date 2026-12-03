package io.appfactory.crumbratio

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.appfactory.crumbratio.platform.AppLocaleManager
import io.appfactory.crumbratio.ui.CrumbRatioApp
import io.appfactory.crumbratio.ui.CrumbRatioViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CrumbRatioViewModel by viewModels {
        val app = application as CrumbRatioApplication
        CrumbRatioViewModel.Factory(
            container = app.container,
            owner = this,
            defaultArgs = intent?.extras,
        )
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            viewModel.handleDeepLinkTab(intent?.getStringExtra(EXTRA_START_TAB))
        }
        setContent {
            CrumbRatioApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.dispatch(io.appfactory.crumbratio.ui.CrumbAction.RefreshEntitlements)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.handleDeepLinkTab(intent.getStringExtra(EXTRA_START_TAB))
    }

    companion object {
        const val EXTRA_START_TAB = "extra_start_tab"
    }
}
