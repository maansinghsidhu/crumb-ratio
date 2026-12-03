package io.appfactory.crumbratio.platform

import android.app.Activity

/**
 * Zero-GMS, 100% FOSS no-op in-app review helper.
 */
class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) = Unit
}
