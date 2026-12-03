package io.appfactory.crumbratio.platform

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Play-flavor in-app review helper backed by Google Play In-App Review API.
 */
class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                manager.launchReviewFlow(activity, task.result)
            }
        }
    }
}
